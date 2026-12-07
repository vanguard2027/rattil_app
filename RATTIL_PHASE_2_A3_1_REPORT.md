# Rattil — تقرير المرحلة 2-A.3.1: إصلاح بيئة Android Emulator

**التاريخ:** 2026-12-07  
**الحالة:** غير جاهزة لتشغيل اختبارات الجهاز. لم أعدّل كود التطبيق أو API Contract، ولم أحذف/أنقل AVD.

## 1. مسارات Android وAVD

| العنصر | القيمة/النتيجة |
|---|---|
| Android SDK | `C:\Users\مملكة العروض\AppData\Local\Android\Sdk`، موجود |
| مجلد AVD الافتراضي | `C:\Users\مملكة العروض\.android\avd` |
| AVD الحالي | `Medium_Phone_API_37.0.ini` يشير إلى `Medium_Phone.avd`، الهدف `android-37.0` |
| Android Studio | `C:\Program Files\Android\Android Studio`، موجود |
| AVD صالح للكتابة داخل مساحة العمل | الكتابة التجريبية في جذر المشروع نجحت؛ لم يُنشأ AVD هناك |
| API 35 | غير مثبتة، ولا توجد صورة API 35 محلية |
| صورة API 37 | موجودة: Google Play x86_64، Android 37.0 |

الإعداد الحالي لـ AVD القديم: 2048 MiB RAM، heap ‏336 MiB، 4 أنوية، GPU auto. لم أغيره. لم أعثر على `sdkmanager.bat` أو `avdmanager.bat` ضمن SDK، كما لم تتوفر وسيلة تحكم بواجهة Android Studio/Device Manager في جلسة التنفيذ هذه؛ لذلك لم أتمكن من إنشاء AVD جديد عبر Device Manager. لم أنسخ أو أنقل AVD الحالي. يمكن اختيار مسار جديد قابل للكتابة داخل مساحة العمل عند إنشاء AVD من Device Manager.

## 2. صلاحيات الكتابة وسبب مشكلة AVD

فحصت ACL لمجلد `Medium_Phone.avd`: يظهر حساب Windows `Ashraf` بصلاحية Full Control، لكن رمز التنفيذ الحالي لديه صلاحية قراءة فقط (`CodexSandboxUsers:(RX)`). محاولة كتابة ملف اختبار مؤقت داخل مجلد بيانات AVD فشلت بـ`Access denied`، بينما نجحت الكتابة داخل مساحة المشروع. لذلك لا أستنتج أن ACL الخاص بحساب المالك خاطئ؛ القيد الفعلي هنا هو صلاحية عملية التنفيذ. لم أغيّر ACL أو صلاحيات Windows.

في المرحلة السابقة، سجّل المحاكي `error: 5` عند إنشاء `snapshot.lock.lock` داخل مجلد بيانات هذا AVD. هذا متوافق مع فشل اختبار الكتابة الحالي. لم أعد تشغيل AVD القديم في هذه المرحلة.

## 3. ADB والإقلاع

- `adb start-server`: نجح، exit code 0.
- `adb devices -l`: لا توجد أجهزة متصلة أو محاكيات ظاهرة.
- `adb shell getprop sys.boot_completed`: لم يُرجع قيمة لعدم وجود جهاز.
- لا يوجد AVD جديد أو محاولة إقلاع جديدة في هذه المرحلة.

النتيجة: لم يتحقق شرط الإقلاع `sys.boot_completed=1`.

## 4. Google Maven والـProxy/Firewall

اختبرت رابط POM المطلوب مباشرة من بيئة Windows الحالية باستخدام HTTPS:

`com.android.tools.utp:android-test-plugin-host-additional-test-output:32.1.1`

فشل الاتصال بـ`dl.google.com:443` خلال أقل من ثانية برسالة curl ‏`Failed to connect ... Could not connect to server` (exit code 7). إعداد WinHTTP المقروء هو `Direct access (no proxy server)`. لم تظهر متغيرات بيئة Proxy، ولم أعدّل Proxy أو Firewall. لم يتوفر الاعتماد في Gradle cache الذي جرى فحصه، لذلك لا يمكن تشغيل مهمة Instrumentation دون تنزيله. الفشل السابق لـGradle كان `Permission denied: getsockopt` عند محاولة جلب POM نفسه.

هذا يثبت أن الاتصال المباشر من سياق التنفيذ الحالي لا يصل إلى Google Maven؛ لا يثبت وحده أن Firewall بعينه هو السبب، ولا يثبت عدم اتصال Android Studio في سياق مستخدم آخر.

## 5. الاختبارات

لم أشغّل `:app:connectedDebugAndroidTest` في هذه المرحلة؛ شروطها المسبقة غير متوفرة: لا جهاز يقلع، واعتماد UTP غير موجود والاتصال بالمستودع يفشل. تجميع الاختبارات من مرحلة سابقة لا يعد تشغيلًا لها.

## 6. الملفات والتغييرات

أنشأت هذا التقرير فقط. لم أعدّل ملفات التطبيق أو Laravel أو الاختبارات، ولم أنشئ مفاتيح توقيع. لم أحذف AVD أو ملفاته ولم أغيّر إعدادات Proxy/Firewall/BIOS/Hyper-V.

## 7. القرار والخطوات المتبقية

**البيئة غير جاهزة للاختبارات.** يلزم قبل المتابعة:

1. فتح Android Studio > Device Manager من جلسة Windows تملك وصولًا إلى SDK، وإنشاء AVD جديد في موقع قابل للكتابة. اختر صورة Android 37.0 الموجودة إذا لم تتوفر صورة API 35، وخصص 2048 MiB RAM و256 MiB heap ونواتين؛ استخدم Software graphics إذا لزم.
2. بدء AVD الجديد والتحقق من ظهوره في `adb devices` ومن أن `sys.boot_completed` يساوي `1`.
3. استعادة وصول HTTPS إلى `dl.google.com` أو توفير الاعتماد عبر مستودع/بيئة Windows المصرح بها، دون تغيير الإصدار.
4. بعد تحقق الشرطين السابقين فقط، تشغيل `:app:connectedDebugAndroidTest` وفحص نتائج الاختبارات المنفذة.
