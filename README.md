# Drive Bridge

**Android Auto على شاشة عربيتك، ومعاه تنبيهات الطريق وقراءات العربية وسجل المشاوير والصيانة.**

Drive Bridge بيشغّل Android Auto على شاشات العربيات اللي بتدعم بس CarbitLink (EasyConnection) أو QDLink، بكابل USB أو من غير كابل. وفوقه شريط صغير أعلى الشاشة فيه حد السرعة والطقس ومواعيد الصلاة وقراءات الموتور.

## المميزات

- **Android Auto** على شاشة العربية، بكابل أو Wi-Fi.
- **تنبيهات الطريق (مصر، من غير نت):** حد السرعة، الرادارات، المطبات، وأقرب بنزينة.
- **OBD (ELM327 بلوتوث):** حرارة الموتور، البطارية، اللفات، الاستهلاك، أكواد الأعطال ومعناها بالعربي، وصفحة قراءات لايف برسم بياني.
- **فحص العربية:** كارت في الشاشة الرئيسية بيقولك لو فيه حاجة مش طبيعية.
- **سجل المشاوير:** المسافة والوقت والتكلفة، تقييم السواقة لكل مشوار، ورسوم يومي/أسبوعي/شهري.
- **سجل الصيانة:** غيار الزيت (اللي فات واللي جاي)، الصيانة الجاية وتكلفتها.
- **مواعيد العربية:** الرخصة، التأمين، الفحص، الغسيل، مع تذكير.
- **مسح الرخصة:** صوّر رخصة العربية وبياناتها تتملي لوحدها (بمفتاح Gemini مجاني).
- **مواعيد الصلاة** والتاريخ والطقس، **كشف الحادثة**، و**تذكير الاستراحة**.
- عربي بالكامل، ومعاه إنجليزي.

## التحميل والتسطيب

1. نزّل **Drive-Bridge.apk** من [آخر إصدار](https://github.com/em07amed/Drive-Bridge/releases/latest).
2. افتحه وسطّبه. لو Play Protect سأل، اختار التسطيب.
3. الأبلكيشن بيحدّث نفسه لما ينزل إصدار جديد.

**محتاج:** موبايل أندرويد 10 أو أحدث عليه Android Auto، وعربية شاشتها فيها CarbitLink أو EasyConnection أو QDLink.

## أول مرة

1. اسمح بالإشعارات والموقع والمايك.
2. فعّل وضع المطوّر في Android Auto: افتح إعدادات Android Auto ودوس على Version عشر مرات.
3. من ⋮ اختار **Start head unit server**.
4. **بكابل:** وصّل الموبايل في USB العربية واختار Drive Bridge و Always. **من غير كابل:** دوس "اتصل من غير كابل" واختار عربيتك.

## ملاحظات

- وضع المطوّر في Android Auto مش ميزة رسمية، وأي تحديث لـ Android Auto ممكن يبوّظه.
- QDLink شغال بالكابل بس.
- التنبيهات مساعدة بس: التزم دايماً بإشارات الطريق والسرعة المسموحة.

---

## English

Drive Bridge runs Android Auto on car screens that only support CarbitLink (EasyConnection) or QDLink mirroring, over USB or Wi-Fi Direct, and adds offline Egypt road alerts (speed limits, cameras, bumps, fuel stations), OBD readings and a car check, trip history with a driver score and charts, a maintenance log, car reminders, a licence scan, prayer times and crash detection. Arabic first, English included.

Download **Drive-Bridge.apk** from the [latest release](https://github.com/em07amed/Drive-Bridge/releases/latest). Needs Android 10+ with Android Auto.

### Building

Needs JDK 17 and the Android SDK: `./gradlew assembleDebug`. Release builds are signed only when `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword) is in the project root; it is gitignored.

## License

GPL-3.0, see [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md). Android Auto is a trademark of Google LLC. Drive Bridge is not affiliated with Google or the makers of CarbitLink or QDLink.
