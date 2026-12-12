// Drive Bridge licence scan proxy (Cloudflare Worker).
// The app sends the licence photo here instead of to Gemini, so users need no API key of their own.
// The Gemini key stays in this worker's secret GEMINI_KEY and never ships in the app.
//
// Limits, kept in the KV namespace bound as LIMITS:
//   - SCANS_PER_DEVICE_PER_DAY scans for one install (the app's random install id);
//   - SCANS_PER_DAY for everyone together, so a leaked URL can't burn through the key.
// The app also sends APP_TOKEN (not a real secret: it is in the open-source app), which
// stops casual misuse of the URL. Photos are not stored.

const SCANS_PER_DEVICE_PER_DAY = 5;
const SCANS_PER_DAY = 300;
const MAX_IMAGE_BYTES = 1_500_000;

const PROMPT = `This is a photo of an Egyptian vehicle licence card (رخصة تسيير).
Read it and answer with JSON only, using these keys (empty string or null when not on the card):
plate (the plate letters and numbers in the box at the top, Arabic letters spaced, digits as 0-9, e.g. "ك ف د 1387"),
make, model (as written, Arabic), year (model year, number), body (e.g. ليموزين), color (whole colour, e.g. رمادي غامق),
cc (engine size number from "سم٣"), cylinders (number), fuel (e.g. بنزين), engine_no (after موتور), chassis_no (after شاسيه),
traffic_unit (وحدة مرور ...), issued (تاريخ الاصدار as YYYY-MM-DD), expires (تاريخ الانتهاء as YYYY-MM-DD),
inspection_year (الفحص الفني, number).
Convert every Arabic-Indic digit to 0-9. Do not include the owner's name.`;

const json = (status, body) => new Response(JSON.stringify(body), { status, headers: { "content-type": "application/json" } });

async function bump(env, key, limit) {
  const n = parseInt((await env.LIMITS.get(key)) || "0", 10);
  if (n >= limit) return false;
  await env.LIMITS.put(key, String(n + 1), { expirationTtl: 60 * 60 * 26 });
  return true;
}

async function pickModel(env) {
  const cached = await env.LIMITS.get("model");
  if (cached) return cached;
  const r = await fetch("https://generativelanguage.googleapis.com/v1beta/models?pageSize=200", { headers: { "x-goog-api-key": env.GEMINI_KEY } });
  let best = "gemini-flash-latest";
  if (r.ok) {
    const names = ((await r.json()).models || [])
      .filter((m) => (m.supportedGenerationMethods || []).includes("generateContent"))
      .map((m) => m.name.replace("models/", ""));
    const skip = ["lite", "tts", "image", "live", "audio", "embedding", "preview", "exp", "thinking"];
    const ver = names
      .map((n) => [n, n.match(/^gemini-(\d+)(?:\.(\d+))?-flash(?:-\d+)?$/)])
      .filter(([n, m]) => m && !skip.some((s) => n.includes(s)))
      .map(([n, m]) => [n, parseInt(m[1], 10) * 100 + parseInt(m[2] || "0", 10)])
      .sort((a, b) => b[1] - a[1]);
    if (ver.length) best = ver[0][0];
  }
  await env.LIMITS.put("model", best, { expirationTtl: 60 * 60 * 24 });
  return best;
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method !== "POST" || url.pathname !== "/scan") return json(404, { error: "not_found" });
    if (request.headers.get("x-app-token") !== env.APP_TOKEN) return json(403, { error: "forbidden" });
    const device = (request.headers.get("x-device-id") || "").slice(0, 64);
    if (!/^[A-Za-z0-9-]{16,64}$/.test(device)) return json(400, { error: "bad_device" });

    const day = new Date().toISOString().slice(0, 10);
    if (!(await bump(env, `all:${day}`, SCANS_PER_DAY))) return json(429, { error: "busy" });
    if (!(await bump(env, `dev:${device}:${day}`, SCANS_PER_DEVICE_PER_DAY))) return json(429, { error: "device_limit" });

    const img = await request.arrayBuffer();
    if (img.byteLength < 1000 || img.byteLength > MAX_IMAGE_BYTES) return json(413, { error: "bad_image" });
    let b64 = "";
    const bytes = new Uint8Array(img);
    for (let i = 0; i < bytes.length; i += 0x8000) b64 += String.fromCharCode(...bytes.subarray(i, i + 0x8000));
    b64 = btoa(b64);

    const body = JSON.stringify({
      contents: [{ parts: [{ text: PROMPT }, { inline_data: { mime_type: "image/jpeg", data: b64 } }] }],
      generationConfig: { responseMimeType: "application/json", temperature: 0 },
    });
    for (let attempt = 0; attempt < 2; attempt++) {
      const model = await pickModel(env);
      const r = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
        method: "POST",
        headers: { "content-type": "application/json", "x-goog-api-key": env.GEMINI_KEY },
        body,
      });
      if (r.status === 404) { await env.LIMITS.delete("model"); continue; }
      if (!r.ok) return json(502, { error: "upstream", status: r.status });
      const text = (await r.json())?.candidates?.[0]?.content?.parts?.[0]?.text || "";
      return new Response(text.trim().replace(/^```json/, "").replace(/```$/, "").trim(), { headers: { "content-type": "application/json" } });
    }
    return json(502, { error: "no_model" });
  },
};
