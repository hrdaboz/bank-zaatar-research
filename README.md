# Bank Zaatar Research · بنك زعتر

تطبيق أندرويد أكاديمي لدراسة **مخاطر تخزين بيانات الدخول والجلسة على الجهاز**، مصمم بهوية مصرفية
راقية: أخضر زعتر عميق، ذهبي هادئ، وعاجي. التطبيق **محاكاة بحثية فقط** ولا يمثل بنكًا
حقيقيًا، ولا يستخدم شبكة، ولا ينبغي إدخال أي بيانات حقيقية فيه.

## ما الذي يقدمه؟

- **شاشتان فقط**: تسجيل الدخول، ثم لوحة الحساب.
- **عربي RTL** بالكامل مع أرقام لاتينية، وخط IBM Plex Sans Arabic المرفق داخل التطبيق (OFL).
- شعار أصلي مرسوم متجهيًا (Vector): غصن زعتر داخل ختم دائري، وأيقونات وظيفية مرسومة خصيصًا.
- يبدأ العمل من **Android 8.0 (API 26)** ويتضمن `targetSdk 36` للعمل على الإصدارات الحديثة.
- لا يحتوي أي صلاحيات خطرة أو `INTERNET`.

## نسختان للبحث

| | Vulnerable — مختبر | Secure — آمن |
|---|---|---|
| معرّف الحزمة | `com.zaatar.researchbank.vulnerable` | `com.zaatar.researchbank.secure` |
| `debuggable` | `true` | `false` |
| `allowBackup` | `true` مع قواعد شاملة | `false` مع قواعد استبعاد |
| اسم المستخدم وكلمة المرور | نص صريح في SharedPreferences (`zaatar_auth`) | كلمة المرور لا تُحفظ مطلقًا |
| الجلسة | JSON مقروء في `files/session.json` | جلسة مُشفّرة AES-256-GCM بمفتاح Android Keystore |
| الغرض | إثبات تسريب البيانات عبر `adb shell run-as` | خط أساس دفاعي للمقارنة |

> في النسختين: أي اسم مستخدم وكلمة مرور غير فارغين يُقبلان؛ لأن الهدف هو دراسة التخزين لا التحقق من الهوية.
> لوحة الحساب تعرض بيانات وهمية ثابتة للتصميم فقط ولا تُخزّنها على القرص.

## الاستغلال البحثي

بعد تثبيت `BankZaatar-Vulnerable.apk` وتسجيل الدخول:

```bash
adb shell run-as com.zaatar.researchbank.vulnerable id
adb exec-out run-as com.zaatar.researchbank.vulnerable cat shared_prefs/zaatar_auth.xml
adb exec-out run-as com.zaatar.researchbank.vulnerable cat files/session.json
```

أمثلة `adb backup`، وجمع الملفات، ومقارنة النسخة الآمنة موثّقة في [دليل الفحص](docs/EXPLOIT.md).

## التنزيل والبناء

ينتج GitHub Actions تلقائيًا عند كل دفعة:

- `BankZaatar-Vulnerable.apk` — نسخة المختبر المجهزة للتصحيح.
- `BankZaatar-Secure.apk` — نسخة الإصدار المحصّنة، موقعة بمفتاح مختبر تجريبي فقط (وليس للنشر).
- `SHA256SUMS.txt` — بصمات الملفات.

تجد الملفات في:

- قسم **Releases** في المستودع: https://github.com/hrdaboz/bank-zaatar-research/releases
- تبويب **Actions** ثم آخر تشغيل ثم Artifact باسم `BankZaatar-APKs`.

## البناء محليًا

المطلوب JDK 17 وAndroid SDK Platform 36. لا يلزم تثبيت Android Studio:

```bash
./gradlew assembleVulnerableDebug assembleSecureRelease
```

سياق البناء التلقائي في [workflow](.github/workflows/android.yml). المشروع لا يتطلب أي أسرار أو
متغيرات بيئة؛ كل شيء مبني بـ Gradle وGitHub Actions.

## البنية

```
app/src/main/java/com/zaatar/researchbank/
├── MainActivity.kt        # نقطة الدخول + تبديل الجلستين
├── data/Vault.kt          # المخزن غير الآمن + المخزن المشفّر
└── ui/
    ├── Brand.kt           # شعار الزعتر والأيقونات المتجهية الأصلية
    ├── LoginScreen.kt     # شاشة تسجيل الدخول
    ├── HomeScreen.kt      # لوحة الحساب
    └── Theme.kt           # الألوان والخطوط وأنماط المواد
app/src/vulnerable/       # وسم التصحيح والنسخ الاحتياطي المتساهل
app/src/secure/           # استبعاد النسخ الاحتياطي والقواعد الدفاعية
```

## التنبيه والاستخدام المسؤول

هذا المستودع لأغراض تعليمية وبحثية أمنية فقط. التطبيق واجهة محاكاة وهمية، ولا ينبغي استخدام اسمه
أو شكله لخداع أحد أو جمع بيانات شخصية. عند مشاركة رمز وصول أو صلاحية GitHub لأي أداة، يُفضّل
سحبه أو تدويره بعد الانتهاء. رخّص الشيفرة تحت MIT مع الاحتفاظ بترخيص خط IBM Plex Sans Arabic.
