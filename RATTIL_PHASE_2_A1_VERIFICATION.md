# Rattil — تقرير التحقق المستقل للمرحلة 2-A.1

التاريخ: 2026-12-07

## القرار النهائي: غير مقبول حاليًا

بنية AES-GCM وترحيل Token تبدو سليمة من مراجعة المصدر، لكن لم تُنفذ اختبارات Android Keystore على جهاز. مجموعة الوحدة الكاملة ما زالت تتضمن فشل Robolectric، واختبار R8 لم يكتمل وقت إعداد هذا التقرير. كما لم يُنتج APK Release بسبب غياب إعدادات/ملف توقيع النشر، لذلك تعذر فحص Moshi بعد التصغير داخل APK. توجد أيضًا نقاط سلوكية تحتاج معالجة قبل الاعتماد، موضحة أدناه. لم يُعدّل أي كود خلال التدقيق.

## نطاق المراجعة والملفات

راجعت Git Diff لكل التغييرات التي كانت موجودة قبل هذا التدقيق، وقرأت الملفات الجديدة يدويًا. شمل النطاق:

- `app/src/main/java/com/example/data/local/AndroidKeystoreTokenCipher.kt` — التشفير وإدارة مفتاح Keystore.
- `app/src/main/java/com/example/data/local/SessionManager.kt` — التخزين، التهيئة، الترحيل، الأقفال وأحداث الانتهاء.
- `app/src/main/java/com/example/data/remote/RattilApiClient.kt` — interceptor لتغيير المضيف وإرفاق Authorization ومعالجة 401 والتسجيل.
- `app/src/main/java/com/example/data/remote/RattilRepository.kt` — Login وLogout وMe وتصنيف أخطاء الشبكة.
- `app/src/main/java/com/example/ui/viewmodel/AuthViewModel.kt` — الاستعادة وOffline و401 وإعادة المحاولة وLogout.
- `app/src/main/java/com/example/MainActivity.kt` و`app/src/main/java/com/example/ui/screens/auth/LoginScreen.kt` — التوجيه والحالات المعروضة.
- `app/build.gradle.kts` و`app/proguard-rules.pro` — رابط API والبناء والتوقيع وR8.
- `app/src/test/java/com/example/ui/viewmodel/AuthSessionViewModelTest.kt` و`app/src/androidTest/java/com/example/data/local/SessionSecurityInstrumentedTest.kt` — اختبارات الوحدة وAndroid.
- `app/src/test/java/com/example/ExampleRobolectricTest.kt` و`gradle/libs.versions.toml` — إعداد Robolectric وإصدارات الأدوات.
- `app/src/main/AndroidManifest.xml` و`app/src/main/res/xml/backup_rules.xml` و`app/src/main/res/xml/data_extraction_rules.xml` و`app/src/main/res/xml/network_security_config.xml` — مراجعة إعدادات التطبيق ذات الصلة.

كان `git diff --check` بلا أخطاء whitespace؛ أظهر فقط تنبيهات Git المعتادة عن تحويل LF إلى CRLF مستقبلًا. لم يظهر تعديل جديد على ملفات التطبيق بسبب هذا التدقيق. الملف الجديد الوحيد الذي أضفته هو هذا التقرير.

## مراجعة التشفير والترحيل

### ما تم إثباته من المصدر

- `AndroidKeystoreTokenCipher.kt:17-22, 34-49, 58-64`: يستخدم `AES/GCM/NoPadding` ومفتاح AES-256 من `AndroidKeyStore`، ويترك Cipher يولد IV عشوائيًا جديدًا مع `setRandomizedEncryptionRequired(true)`. يخزن IV منفصلًا عن النص المشفر.
- `AndroidKeystoreTokenCipher.kt:25-31`: يتحقق من أن IV المفكوك 12 بايت، ويستخدم `GCMParameterSpec` ووسمًا 128 بت؛ سلامة GCM تُرفض عند العبث بالنص المشفر.
- لا يحتوي التنفيذ على تسجيل Token. `RattilApiClient.kt:65-70` يستخدم BASIC في Debug وNONE في Release، ولا يضبط تسجيل headers أو bodies.
- `SessionManager.kt:144-162`: لا يحذف `auth_token` القديم إلا بعد التشفير، وفك التشفير للتحقق من القيمة، وكتابتها، ثم قراءة القيمة المخزنة وفكها مجددًا. عند فشل هذه الخطوات يحافظ على القيمة القديمة.

### حدود ومخاطر مرصودة

1. **Medium — فقد جلسة محتمل عند خطأ Keystore عابر**: `SessionManager.kt:109-120` يعامل كل استثناء من فك التشفير كأنه مفتاح مفقود أو نص تالف؛ إذا لم توجد قيمة قديمة، يمسح النص المشفر وبيانات المستخدم. لم يُميّز بين فقد المفتاح/فساد البيانات وبين خطأ مؤقت في Keystore أو حالة عدم إتاحة الجهاز. الأثر المحتمل: فقدان جلسة قابلة للاستعادة وإلزام المستخدم بتسجيل الدخول.
2. **Medium — القيمة القديمة تظل نصًا واضحًا أثناء تعذر الترحيل**: هذا سلوك مقصود لتفادي فقد الجلسة، لكنه يبقي السر مكشوفًا في التخزين المحلي حتى نجاح إعادة المحاولة. لا توجد حالة قياس/إشعار واجهة لهذه الحالة؛ `migrationPending` يُعاد من SessionManager ولا يظهر استخدامه في AuthViewModel.
3. **Low — إلغاء coroutines يُبتلع**: `SessionManager.kt:133-140, 144-162` يمسك `Exception` عمومًا، بما يشمل `CancellationException` أثناء التهيئة/الترحيل. قد يؤدي ذلك إلى إكمال بعض تحديثات الحالة بعد طلب إلغاء coroutine، ويضعف الإلغاء التعاوني.
4. لم يُثبت سلوك AES-GCM الفعلي على Android Keystore في هذا التدقيق؛ نجاح compile أو وجود اختبار instrumentation لا يثبت تشغيله.

## الجلسات و401 وAuthViewModel

### السلوك المدعوم بالأدلة

- `SessionManager.kt:215-224`: يرفض الحدث الفارغ أو الذي لا يطابق الرمز الحالي، ويضع الرمز في حالة الانتظار قبل إرسال حدث إلى Channel غير محدود؛ هذا يمنع فقد الحدث بسبب غياب collector أو امتلاء buffer.
- `SessionManager.kt:228-245`: يمسح التخزين فقط للرمز الذي ما زال حدثه معلقًا، و`saveSession` يمسح حالة الانتظار عند تسجيل دخول جديد (`:177-190`). القفل يحمي عمليات الحفظ والمسح داخل نسخة SessionManager نفسها.
- `RattilApiClient.kt:51-60`: يربط 401 بالرمز الذي أُرفق بالطلب ويستثني `POST auth/login`.
- `AuthViewModel.kt:104-140`: يفصل 401 عن خطأ الشبكة، ولا يعرض المستخدم كموثق عند Offline، ويبقي الجلسة المحفوظة ويتيح إعادة التحقق.
- اختبارات AuthViewModel الأربعة تستخدم `FakeSessionStore` و`FakeAuthRepository`، وقد نجحت في التشغيل الكامل عدا Robolectric.

### فجوات فعلية في الإثبات

5. **Medium — اختبار «401 متزامنة» لا يخلق تزامنًا حقيقيًا**: `SessionSecurityInstrumentedTest.kt` يستدعي `notifySessionExpired` عشر مرات بالتتابع داخل coroutine واحدة؛ يثبت إزالة التكرار المتسلسل فقط. كما لا يمر عبر OkHttp interceptor أو طلبات HTTP متزامنة.
6. **Medium — حالة الرمز القديم مختبرة على Fake فقط**: اختبار `expiredOldTokenCannotClearANewerLoginAndLogoutClearsLocally` يثبت تصميم FakeSessionStore/FakeRepository، وليس التفاعل الحقيقي بين SessionManager وAuthViewModel وRattilApiClient. لم تتوفر نتيجة instrumentation حقيقية لتغطية السباق في الإنتاج.
7. لا توجد اختبارات فعلية على استجابة 401 من خادم محلي/MockWebServer تثبت أن طلب Login لا يطلق حدثًا وأن الطلبات المحمية المتزامنة تنظف الجلسة مرة واحدة.
8. **Low — رسالة Logout قد توحي بنجاح الخادم رغم فشله**: `RattilRepository.kt:122-125` يعيد نتيجة الخطأ بعد مسح الجلسة محليًا، لكن `AuthViewModel.kt:244-262` يتجاهل قيمة `ApiResult` ويعرض رسالة نجاح Logout بمجرد عودة الدالة. الجلسة المحلية تُمسح كما هو مطلوب للسلوك الحالي، لكن الرسالة لا تفرق بين نجاح/فشل الطلب البعيد.

## نتائج الاختبارات والبناء

بيئة التشغيل: JDK 17.0.21. لم تُستخدم حسابات حقيقية أو بيانات سرية.

| الأمر/الفحص | النتيجة | الدليل/القيد |
|---|---|---|
| `:app:testDebugUnitTest` | فشل جزئيًا | نُفذت 6 اختبارات: نجح 5 وفشل `ExampleRobolectricTest`. |
| `AuthSessionViewModelTest` ضمن التشغيل الكامل | 4/4 نجحت | نتائج XML تُظهر صفر failures/errors لهذا الصنف. الاختبارات تستخدم Fakes. |
| `ExampleUnitTest` ضمن التشغيل الكامل | 1/1 نجح | نتيجة XML: صفر failures/errors. |
| سبب فشل Robolectric | مباشر: NullPointerException | `DefaultNativeRuntimeLoader.java:201` يحاول `AndroidVersions.CURRENT.getSdkInt()` بينما `CURRENT == null`؛ يقع الفشل أثناء إعداد AndroidTestEnvironment قبل تنفيذ جسم الاختبار. إعداد الاختبار `@Config(sdk=[35])` وRobolectric `4.16.1`. السبب الجذري داخل توافق/تهيئة Robolectric لم يُحسم من الأدلة المحلية؛ لذلك لا أنسبه قطعًا إلى JDK أو إصدار SDK بعينه. |
| `:app:assembleDebug` | **نجاح** | انتهى Gradle بـ`BUILD SUCCESSFUL`، وأنتج APK Debug. |
| `:app:assembleDebugAndroidTest` | تجميع ناجح من تشغيل المرحلة السابقة | لا يعني تشغيل الاختبارات على Android. لم يكن هناك جهاز متصل عند هذا التدقيق. |
| `:app:minifyReleaseWithR8 --rerun-tasks` | **نجاح** | أُعيد تنفيذ 30 مهمة فعلية وانتهى Gradle بـ`BUILD SUCCESSFUL` في 6m 26s. ظهرت رسالة غياب `google-services.json` لكن إعداد Gradle يحولها إلى تحذير ويستمر البناء. يثبت ذلك نجاح التصغير فقط، لا عمل APK Release أو JSON runtime. |
| محاكي Android | تعذر الإقلاع | وجد AVD باسم `Medium_Phone_API_37.0` وشُغّل، لكن `adb devices` ظل فارغًا حتى انتهاء مهلة 150 ثانية. أوقفنا عملية المحاكي التي بدأها التدقيق. لم تُشغّل `connectedDebugAndroidTest`. |
| `:app:assembleRelease` / APK Release | لم يُنفذ | الإعداد يشترط `my-upload-key.jks` أو `KEYSTORE_PATH` مع كلمات مرور التوقيع. لم يوجد keystore ولم تكن متغيرات التوقيع مضبوطة. لم ننشئ مفتاحًا، امتثالًا للتعليمات. لا يوجد APK Release يمكن فحصه. |
| فحص Moshi بعد R8 | غير مثبت | توجد قواعد Keep للـDTOs وAdapters في `app/proguard-rules.pro`، لكن دون APK Release وفحص runtime لا يمكن إثبات parsing بعد التصغير. |

## Git Diff والتغييرات غير المقصودة

شمل Diff تسعة ملفات موجودة مسبقًا معدلة في المرحلة 2-A: إعداد Gradle وProGuard، `MainActivity`، `SessionManager`، `RattilApiClient`، `RattilRepository`، شاشة Login، `AuthViewModel` واختبار Robolectric. وشمل ملفات جديدة للتشفير واختباري الوحدة وAndroid. لم أغيّر أيًا منها أثناء هذا التدقيق. راجعت كذلك `git status` و`git diff --check`. مجلدات النسخ الاحتياطية وتقارير المراحل السابقة كانت موجودة قبل بدء هذا التدقيق، ولا أعتبرها من نواتج تعديل الكود في هذه المرحلة.

## المخاطر الأمنية المتبقية

- لم يُختبر Keystore فعليًا، بما يشمل إنشاء المفتاح، IV جديد، رفض ciphertext معدل، فقد المفتاح، أو الترحيل على جهاز.
- نسخ DataStore الاحتياطية معطلة في Manifest (`allowBackup=false`)، وهذا يقلل خطر استعادة ciphertext بلا مفتاح. بيانات `user_json` لا تزال غير مشفرة، رغم فصلها عن Token.
- عند فقد المفتاح بعد ترحيل ناجح، الجلسة لا يمكن استرجاعها ويحتاج المستخدم إلى تسجيل الدخول.
- مع غياب ملف Release والتوقيع لا توجد مراجعة APK/R8 كاملة ولا تجربة parsing فعلية لـMoshi.
- غياب `google-services.json` معلن في البناء بسياسة WARN؛ يلزم التحقق من احتياج وظائف Firebase في Release قبل النشر.
- لم يُفحص الاتصال بخادم Laravel في هذا التدقيق، ولم نختبر API حقيقيًا.

## المطلوب قبل القبول

1. إكمال تشغيل `minifyReleaseWithR8 --rerun-tasks` وتثبيت نتيجته، ثم بناء APK Release باستخدام إعدادات توقيع يهيئها مالك المشروع دون توليد مفاتيح هنا.
2. تشغيل اختبارات Keystore على محاكي/جهاز فعلي بعد توفير محاكي يقلع، وتعديل اختبار 401 ليشمل تزامنًا حقيقيًا وMockWebServer/OkHttp.
3. تحديد تمييز آمن بين خطأ Keystore المؤقت وفقد المفتاح/فساد ciphertext قبل حذف جلسة محفوظة.
4. جعل إلغاء التهيئة والترحيل يحترم `CancellationException`، وإضافة اختبارات تغطي إلغاء العملية.
5. تشخيص توافق Robolectric 4.16.1 وAndroid SDK runtime وتوفير تشغيل وحدة كامل بلا فشل.
6. تصحيح رسالة Logout أو إثبات أن النتيجة البعيدة غير مهمة ضمن عقد Laravel؛ لا تغييرات API في هذا التدقيق.

لم تُنفذ إصلاحات، ولم تُنشأ مفاتيح توقيع، ولم يُستخدم Laravel أو قاعدة البيانات.
