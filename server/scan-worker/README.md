# Licence scan proxy

The app sends the licence photo here, and this Cloudflare Worker asks Gemini with the key it
keeps as a secret. Users need no key of their own; the key never ships in the app.

## Deploy (once, about 5 minutes, free)

1. Sign up at dash.cloudflare.com → Workers & Pages → Create → Worker. Name it `drive-bridge-scan`, deploy, then Edit code: paste `worker.js` and Deploy.
2. Storage & Databases → KV → Create namespace `drive-bridge-limits`. In the worker: Settings → Bindings → Add → KV namespace, variable name `LIMITS`, that namespace.
3. Worker → Settings → Variables and Secrets → add two **Secrets**:
   - `GEMINI_KEY`: a key from aistudio.google.com/apikey (a paid-tier key keeps the photos out of Google's training; see the Gemini API terms).
   - `APP_TOKEN`: the `token` value from `scan.properties` in the repo root.
4. Copy the worker's URL (`https://drive-bridge-scan.<you>.workers.dev`) into `scan.properties` as `url=` and build the app.

Limits are at the top of `worker.js`: 5 scans a day per install, 300 a day in all.
