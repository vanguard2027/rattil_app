# Rattil — تقرير المرحلة 2-A.3: تشغيل المحاكي والتحقق التشغيلي

**التاريخ:** 2026-12-07  
**القرار:** غير مقبول للتحقق التشغيلي على الجهاز؛ بقي التطبيق غير مثبت ولم تعمل اختبارات Instrumentation.

## 1. بيئة Android التي تم التحقق منها

| العنصر | النتيجة الفعلية |
|---|---|
| Android SDK | `C:\Users\مملكة العروض\AppData\Local\Android\Sdk` |
| Platform-Tools / ADB | موجود؛ ADB 1.0.41، الإصدار 37.0.3 |
| Android Emulator | موجود؛ 37.3.10.0 |
| Build-Tools | 36.0.0 و36.0.0-2 |
| SDK Platforms | android-36.1 وandroid-37.0؛ لا توجد API 35 |
| System Images | صورة واحدة: Android 37.0 Google Play x86_64؛ لا توجد API 35 |
| Java | Eclipse Temurin JDK 17.0.21+1، المسار `C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot` |
| تسريع العتاد | فحص المحاكي السابق لهذه المحاولة أظهر WHPX متاحًا |
| AVD موجود مسبقًا | `Medium_Phone_API_37.0`، Medium Phone، 2048 MiB RAM، heap 336 MiB، 4 أنوية، GPU auto، API 37.0 |

أدوات `sdkmanager` و`avdmanager` غير موجودة ضمن `cmdline-tools/latest/bin`، ولم تتوفر صورة API 35. لذلك لم أتمكن من تنزيل/إنشاء محاكي API 35 في هذه البيئة. لم أغيّر إعدادات BIOS أو Hyper-V أو AVD الأصلي.

## 2. محاولات الإقلاع ونتيجتها

شغلت AVD الموجود باستخدام Software GPU، وطلبت للمحاولة إعدادًا بذاكرة 2048 MiB ونواتين وheap قدره 256 MiB. لم يصل أي جهاز إلى ADB خلال مهلة تقارب ثلاث دقائق، وكانت قيمة `adb shell getprop sys.boot_completed` فارغة في جميع المحاولات؛ لذلك لم أعتبر المحاكي جاهزًا.

ظهرت أخطاء صلاحيات عند إنشاء ملفات القفل داخل مجلد AVD الأصلي خارج مساحة العمل، منها `emu-last-feature-flags.protobuf.lock` ثم `snapshot.lock.lock` مع `error: 5`. نقل مجلد إعدادات Android للمستخدم إلى مساحة قابلة للكتابة أزال مسار الخطأ الأول، لكنه لم يغيّر موقع AVD القائم ولم يحل خطأ قفل snapshot. لم أنسخ قرص AVD الكبير أو أغيّر صلاحيات ملفات خارج مساحة العمل. أوقفت عمليات المحاكي التي بدأت لهذه المحاولة فقط. لم يظهر تنبيه System UI، ولم يتوفر سجل Android أو قياس موارد من داخل جهاز لم يقلع.

## 3. البناء والتثبيت والتشغيل

- `:app:assembleDebug`: **نجح** (`BUILD SUCCESSFUL`، جميع المهام محدثة). لم يتطلب تنزيل اعتماد جديد.
- تثبيت APK وتشغيله على المحاكي: **لم ينفذا**، لأن ADB لم ير جهازًا جاهزًا.
- شاشة تسجيل الدخول، عدم الانهيار، التنقل، وعرض أخطاء الشبكة: **لم يتم التحقق منها تشغيليًا**.
- لم أجرب تسجيل دخول حقيقيًا ولم أرسل طلبًا لخادم API.

## 4. Android Instrumentation Tests

شغلت الأمر المطلوب `:app:connectedDebugAndroidTest`. اكتملت مهام التجميع السابقة للاختبارات، بما فيها `compileDebugAndroidTestKotlin` و`packageDebugAndroidTest`، لكن المهمة فشلت قبل بدء الاختبارات عند حل الاعتماد:

`com.android.tools.utp:android-test-plugin-host-additional-test-output:32.1.1`

تعذر تنزيل POM من `dl.google.com` بسبب `java.net.SocketException: Permission denied: getsockopt`. لم تُنفذ أي حالة Instrumentation على الجهاز. ملفات الاختبارات تتضمن حالات Keystore وciphertext المعدل، واستجابات 401 المتزامنة، و401 من token قديم، وlogout عند انقطاع الخادم؛ نجاح تجميعها **ليس** إثباتًا لنجاح تشغيلها.

## 5. Robolectric واختبارات الوحدة

شغلت `:app:testDebugUnitTest` فعليًا مرتين:

1. المحاولة الأولى توقفت عند `Couldn't create lock file C:\.robolectric-download-lock` (`Access is denied`) بسبب مجلد المستخدم الافتراضي غير القابل للكتابة.
2. أعدت التشغيل مع توجيه `user.home` إلى مجلد قابل للكتابة. عندها نُفذت الاختبارات: **8 إجمالًا؛ 7 نجحت وواحد فشل**. اختبارات `ExampleUnitTest` واختبارات `AuthSessionViewModelTest` الستة نجحت. فشل `ExampleRobolectricTest.read string from context` بـ`NullPointerException` عند `DefaultNativeRuntimeLoader.java:201`، قبل تحقق assertion الخاص بالاختبار.

إذًا مشكلة `AndroidVersions.CURRENT == null` لم تظهر في التشغيل الثاني؛ العطل الحالي في تهيئة Robolectric/native runtime. تعذر اختبار توافق إصدار Robolectric/AGP/JDK بعزلٍ إضافي بسبب منع الشبكة عن تنزيل الاعتمادات. لم أحذف الاختبار ولم أغيّر assertion. يلزم إصلاح بيئة Robolectric/نسخ native runtime المتوافقة ثم إعادة تشغيله، مع إبقاء الاختبار.

## 6. الأخطاء والقيود

1. لا توجد صورة Android 15 API 35 محلية، وأدوات إدارة SDK المطلوبة غير موجودة.
2. AVD API 37 الموجود لا يقلع بسبب منع إنشاء ملفات القفل في مسار بياناته خارج مساحة العمل؛ `adb devices` بقي بلا أجهزة.
3. اتصال الشبكة ممنوع عند تنزيل اعتماد UTP المطلوب لتشغيل Instrumentation.
4. Robolectric يفشل أثناء تهيئة runtime الأصلي، مع أن 7 اختبارات وحدة أخرى نجحت.
5. لم يمكن تثبيت التطبيق أو فحص واجهته أو Crash logs على جهاز Android فعلي.

## 7. الملفات والتغييرات

أنشأت هذا التقرير فقط كملف مشروع دائم في هذه المرحلة. لم أعدّل كود التطبيق أو Laravel أو API Contract أو الاختبارات، ولم أنشئ مفاتيح توقيع. أزلت ملفات stdout وstderr المؤقتة التي أنشأتها للمحاكي بعد توثيق سبب فشله.

تظهر في `git status` تغييرات مصدرية وتقارير من المراحل السابقة (ومنها ملفات SessionManager وAuthViewModel واختبارات Android). لم تُنشأ هذه التغييرات ضمن هذه المرحلة، ولم أعدّلها خلالها. يجب عدم نسبها إلى تحقق 2-A.3.

## 8. ما يلزم قبل إعادة التحقق

1. إتاحة SDK writable للمستخدم الحالي أو إنشاء نسخة AVD جديدة في مسار قابل للكتابة، مع تثبيت صورة API 35 إن كانت مطلوبة.
2. توفير صلاحية الوصول لمستودع Google Maven حتى يحل Gradle اعتماد UTP.
3. إعادة الإقلاع حتى يظهر الجهاز في `adb devices` وتكون `sys.boot_completed=1`.
4. إعادة تشغيل `connectedDebugAndroidTest` ومراجعة تقارير الاختبار الفعلية.
5. إصلاح/توفير Robolectric native runtime المتوافق ثم إعادة `testDebugUnitTest`.
6. بعد جاهزية الجهاز، تثبيت Debug APK وفحص شاشة الدخول والتنقل والسجلات دون استخدام حساب حقيقي.

**الخلاصة:** تحقق بناء Debug ونجاح 7/8 من اختبارات الوحدة، لكن لا يوجد إثبات لتشغيل التطبيق أو Instrumentation على Emulator. لذلك لا يحقق هذا التشغيل شرط المرحلة، والقرار النهائي **غير مقبول** إلى أن تتوفر بيئة Emulator وMaven قابلة للاستخدام وتنجح إعادة التحقق.
