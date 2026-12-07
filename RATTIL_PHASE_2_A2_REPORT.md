# Rattil — تقرير المرحلة 2-A.2

التاريخ: 2026-12-07

## القرار النهائي: مقبول بشروط

عولجت مشكلات تصنيف أخطاء Keystore، الحفاظ على البيانات عند الأخطاء المؤقتة، تمرير الإلغاء، تسجيل الخروج المحلي ورسالة فشل الخادم. أضيفت اختبارات تستخدم SessionManager الحقيقي وOkHttp عبر خادم loopback محلي، لكن لم يمكن تنفيذ اختبارات Android instrumentation لغياب محاكي يقلع. كما أن مجموعة الوحدة الكاملة ما زالت تفشل في اختبار Robolectric بسبب خلل تهيئة native runtime قبل تنفيذ الاختبار. لذلك القبول مشروط بتشغيل instrumentation على محاكي/جهاز مستقر ومعالجة عطل Robolectric أو توثيق بيئة CI متوافقة.

لم تتغير Endpoints أو DTOs أو JSON، ولم يُعدّل Laravel أو قاعدة البيانات، ولم تُنشأ مفاتيح توقيع.

## ما عولج

### Keystore والتخزين

- صار `AndroidKeystoreTokenCipher` يصنف الأخطاء إلى: مفتاح مفقود، مفتاح غير صالح نهائيًا/غير قابل للاستعادة، نص مشفر تالف، وخطأ تشفير مؤقت.
- `AEADBadTagException` و`BadPaddingException` وIV/Base64 غير الصالح تُعامل كتلف في ciphertext. لا توجد محاولة لفكها بمفتاح جديد.
- عند المفتاح المفقود أو غير الصالح أو البيانات التالفة، يمسح SessionManager مادة الجلسة غير القابلة للاستعادة ويعيد حالة تطلب تسجيل الدخول. عند وجود Token قديم صريح قابل للترحيل، يحاول استخدامه لإنشاء نسخة مشفرة جديدة قبل حذف القيمة القديمة.
- عند أخطاء Keystore المؤقتة أو فشل قراءة/كتابة DataStore، تبقى القيم المحفوظة كما هي، وتعود حالة قابلة لإعادة المحاولة. أضيفت حالة واجهة `STORAGE_RETRY_REQUIRED` وزر إعادة المحاولة؛ يعيد المحاولة التهيئة/الترحيل قبل طلب `me`.
- عند تشفير تسجيل دخول جديد، إذا ثبت أن alias القديم غير قابل للاستخدام، يحذفه وينشئ مفتاحًا جديدًا ثم يعيد التشفير مرة واحدة. هذا المسار يستخدم لحفظ Token جديد/قديم صريح، وليس لفك ciphertext الموجود.

### Cancellation وLogout

- كل catch blocks في `SessionManager` و`AndroidKeystoreTokenCipher` تعيد رمي `CancellationException`. عولجت كذلك مسارات `runCatching` السابقة في AuthViewModel حتى لا تبتلع الإلغاء.
- Logout ما زال يمسح الجلسة محليًا عندما يعيد الخادم خطأ شبكة/HTTP. تعرض الواجهة رسالة خروج من الجهاز مع خطأ الخادم بدل ادعاء نجاح Logout على الخادم.

### اختبارات 401 وRobolectric

- أضيف خادم HTTP محلي صغير في instrumentation tests. تمر الاختبارات عبر RattilApiClient وOkHttp interceptor وSessionManager الحقيقيين، وتغطي 401 لتسجيل الدخول، 401 متزامنة لطلبات `me`، حفظ حدث الانتهاء حتى يقرأه collector لاحقًا، ومنع 401 للرمز القديم من مسح جلسة أحدث.
- حافظت على اختبار Robolectric والـassertion الأصلي. لم أخفض SDK لإخفاء الفشل؛ محاولة SDK 34 تعذرت لأن Robolectric لم يستطع تنزيل Android runtime في بيئة الشبكة المقيدة.

## الملفات المعدلة أو المضافة

- `app/src/main/java/com/example/data/local/AndroidKeystoreTokenCipher.kt` — أصناف أخطاء التشفير، تصنيف المفتاح/البيانات، وإعادة إنشاء alias غير القابل للاستخدام عند تشفير Token جديد.
- `app/src/main/java/com/example/data/local/SessionManager.kt` — حفظ الجلسة عند الخطأ المؤقت، تنظيف الحالات غير القابلة للاستعادة، إعادة المحاولة وتمرير الإلغاء.
- `app/src/main/java/com/example/ui/viewmodel/AuthViewModel.kt` — حالة إعادة محاولة التخزين، احترام الإلغاء، ورسائل نتيجة Logout البعيد.
- `app/src/main/java/com/example/MainActivity.kt` و`app/src/main/java/com/example/ui/screens/auth/LoginScreen.kt` — توجيه وإظهار زر إعادة محاولة استعادة التخزين.
- `app/src/test/java/com/example/ui/viewmodel/AuthSessionViewModelTest.kt` — اختبار إعادة محاولة تهيئة التخزين واختبار Logout عند فشل الخادم.
- `app/src/androidTest/java/com/example/data/local/SessionSecurityInstrumentedTest.kt` — اختبارات الإلغاء في التحميل والترحيل والحفظ، الفشل المؤقت، والفشل النهائي/التلف.
- `app/src/androidTest/java/com/example/data/remote/RattilApi401InstrumentedTest.kt` — خادم loopback واختبارات 401 وLogout offline عبر المكونات الحقيقية.
- `app/src/debug/AndroidManifest.xml` و`app/src/debug/res/xml/rattil_test_network_security_config.xml` — سماح cleartext محصور في `localhost` لبناء Debug كي يصل الاختبار إلى خادم loopback. إعداد Release يبقى على `usesCleartextTraffic=false` ولم يتغير.
- `app/src/test/java/com/example/ExampleRobolectricTest.kt` — توثيق سبب الإبقاء على SDK 35 والاختبار الفاشل ظاهرًا؛ assertion لم يتغير.

حُفظت نسخة الملفات قبل التعديل في `.phase2_a2_backup_20261207/`. لم تُعدّل ملفات Laravel أو عقد API.

## الاختبارات والبناء

استُخدم JDK 17.0.21. النتائج المنفذة فعلًا:

| الأمر | النتيجة |
|---|---|
| `:app:testDebugUnitTest` | **فشل جزئيًا**: 8 اختبارات نُفذت؛ نجح 7 وفشل `ExampleRobolectricTest`. نجحت اختبارات AuthSessionViewModel الستة واختبار الوحدة العادي. |
| `:app:assembleDebug` | **نجاح**. |
| `:app:assembleDebugAndroidTest` | **نجاح**: جُمعت 15 حالة instrumentation (11 للجلسة/Keystore و4 لـHTTP/Logout). لم تُنفذ على جهاز. |
| `:app:minifyReleaseWithR8 --rerun-tasks` | **نجاح**: نُفذت 30 مهمة فعلية؛ انتهى Gradle بـ`BUILD SUCCESSFUL` بعد 6m 26s. لا يعني ذلك إنتاج APK أو اختبار Moshi وقت التشغيل. |
| `:app:assembleRelease` | لم يُنفذ: `my-upload-key.jks` غير موجود، ومتغيرات `KEYSTORE_PATH` و`STORE_PASSWORD` و`KEY_PASSWORD` غير مضبوطة. الإعداد لا يسمح ببناء Release موقّع دون بيانات المالك. لم يُنشأ مفتاح. |

فشل Robolectric الحالي هو `NullPointerException` في `DefaultNativeRuntimeLoader.java:201` لأن `AndroidVersions.CURRENT` تساوي null قبل تنفيذ جسم الاختبار. إعادة الاختبار على SDK 35 أعادت نفس النتيجة. محاولة SDK 34 فشلت قبل تشغيل الاختبار بسبب `SocketException: Permission denied: connect` عند تنزيل `android-all-instrumented`. يوجد بلاغ Robolectric مطابق عن هذا الفشل على SDK 35/36 في [issue #10586](https://github.com/robolectric/robolectric/issues/10586)؛ ويذكر البلاغ أن المشكلة تظهر بصورة متقطعة في تهيئة native runtime. لذلك التشخيص المؤكد محليًا هو فشل تهيئة Robolectric، أما سبب التهيئة الداخلي فلم يُحسم. كما أن إصدار Robolectric 4.16 مبني في جدول التوافق المنشور على AGP 8.12، بينما المشروع يستخدم AGP 9.1.1؛ هذا اختلاف بيئة يستحق المتابعة ولا يثبت وحده أنه سبب الـNPE ([جدول التوافق](https://robolectric.org/compatibility_table/)).

## ما لم يُنفذ وأسبابه

- اختبارات Android Keystore وMock HTTP **لم تُنفذ**. يتوفر AVD `Medium_Phone_API_37.0` لكن تشغيله لا يصل إلى `sys.boot_completed`؛ ظل `adb devices` فارغًا بعد مهلة 150 ثانية، فأوقفت عملية المحاكي التي بدأها التدقيق. نجاح `assembleDebugAndroidTest` يعني compile/package فقط.
- لم يُبنَ APK Release أو يُفحص. لا يوجد keystore ولا كلمات مرور توقيع في البيئة، ولم أنشئها.
- لم يمكن إثبات عمل Moshi بعد R8 داخل APK بسبب غياب APK Release؛ نجاح مهمة minify وحده لا يثبت parsing وقت التشغيل.
- Gradle يطبع تحذير غياب `google-services.json` مع سياسة WARN ويواصل البناء. يلزم مالك المشروع تأكيد إعداد Firebase في Release.

## المخاطر المتبقية

- البيانات القديمة تظل نصًا واضحًا إذا تعذر ترحيلها مؤقتًا؛ تُحفظ لتجنب فقد الجلسة، ويعيد زر المحاولة التهيئة/الترحيل.
- بعد الترحيل، فقد مفتاح Keystore أو تلف GCM tag يجعل Token غير قابل للاستعادة ويطلب تسجيل الدخول.
- الاختبارات الجديدة تغطي مسارات حقيقية عند تشغيلها على Android، لكنها حاليًا غير مثبتة التنفيذ على جهاز.
- فشل Robolectric لا يزال يمنع نجاح المجموعة الكاملة. الإبقاء على SDK 35 مقصود حتى لا نخفي العطل؛ لا يمكن التحقق من SDK 34 دون إتاحة تنزيل runtime.
- لم يُختبر Laravel ولم تتغير واجهاته، امتثالًا لحدود المرحلة.

## شروط إنهاء المرحلة

1. تشغيل `connectedDebugAndroidTest` على محاكي يقلع والتحقق من 401 المتزامنة وKeystore cancellation والـlocal logout.
2. معالجة/توثيق Robolectric على بيئة متوافقة، ثم تحقيق نجاح `testDebugUnitTest` كاملة دون حذف الاختبار.
3. بعد أن يجهز مالك المشروع إعداد التوقيع، بناء APK Release وفحصه runtime للتأكد من Moshi بعد التصغير.

لم تبدأ هذه المرحلة أي تكامل Laravel.
