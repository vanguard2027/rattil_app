# Rattil — المرحلة 1.5: حالة عقد API وتدقيق الجلسة

**تاريخ الفحص:** 7 ديسمبر 2026  
**نطاق العمل:** فحص مساحة العمل `C:\xampp\htdocs\rattel_app` للعثور على مصدر Laravel، وفحص إعلانات Retrofit ونماذج Android وتدفق الجلسة. لم يُعدّل أي ملف كود أو قاعدة بيانات، ولم تُرسل طلبات إلى خادم.

## القرار التنفيذي

**لا، لا يوجد حاليًا عقد API موثوق يسمح ببدء إصلاح توافق Android مع الخادم.** لم يُعثر على مشروع Laravel فعلي أو routes API أو تنفيذ Sanctum/التفويض. لا توجد Endpoints مؤكدة في هذا الفحص. المسارات أدناه إعلانات موجودة في Android فقط، ولا يصح اعتبارها Endpoints متاحة أو اختراع JSON/Validation/Status Codes لها.

بناءً على شرط المهمة، يتوقف تثبيت العقد عند هذه النقطة. هذا التقرير يحدد الأدلة المتاحة وما يلزم إحضاره، ويصف سلوك الجلسة الذي يظهر في Android دون ادعاء سياسة الخادم.

## 1. نتيجة البحث عن مشروع Laravel

جرت فهرسة ملفات المشروع والبحث عن `routes/api.php`, `routes/web.php`, `artisan`, `composer.json`, Controllers/Requests/Resources/Policies/Middleware ومigrations. لم يظهر أي من الملفات الأساسية التالية:

- `routes/api.php` أو ملفات routes API إضافية، ولا `routes/web.php`.
- `artisan`, `composer.json`, `composer.lock` أو تعريف Laravel قابل للبناء.
- Controllers خاصة بـAPI، Form Requests، API Resources، Middleware، Policies/Gates أو ملفات إعداد Sanctum.
- إعدادات `config/auth.php` و`config/sanctum.php` أو migrations الخاصة بجدول `personal_access_tokens`.

الموجود `public/assets/aistudio/` ويحتوي ملفات PHP مجتزأة بأسماء مولّدة (Controllers/Models/Blade ومجموعة migrations) وليس مشروع Laravel مكتملًا. لا يمكن ربط ملفات النماذج والمتحكمات هذه بمسارات أو middleware محدد، ولا تثبت أنها الخادم المرتبط بالتطبيق.

`LARAVEL_API_SPEC.md:1-31` يسرد مسارات وحقولًا ويدّعي Sanctum، والنص العربي مقروء بترميز UTF-8، لكنه لا يذكر مصدر إصدار أو commit أو أمثلة HTTP موثوقة. يعامل هذا التقرير محتواه كادعاء غير مؤكد فقط.

**مصادر Laravel التي أمكن رؤيتها:** الملفات الموجودة تحت `public/assets/aistudio/` فقط. لا يمكن نسبتها إلى إصدار Laravel حي أو إثبات اكتمالها. لم تُعرض أي كلمات مرور أو رموز.

## 2. Endpoints مؤكدة

**لا يوجد Endpoint مؤكد من Laravel في الملفات المتاحة.** وبناء عليه لا يمكن ملء Method/المسار الكامل/Authentication/Role/Request JSON/Validation/Response JSON/HTTP status/error messages على أنها عقد فعلي.

وجود `@GET` أو `@POST` في Retrofit، أو سطر مسار في ملف المواصفة غير الموثق، ليس دليلًا على تسجيل Route أو عمله.

## 3. Endpoints غير المؤكدة: ما يعلنه Android فقط

القائمة التالية جرد لواجهة العميل، وليست عقدًا مؤكدًا. المسارات النسبية تضاف إلى base URL قابل للتغيير؛ قيمة fallback هي `https://rattil.example.com/api/v1/` في `RattilApiClient.kt:80-84`، و`RATTIL_API_BASE_URL` في `app/build.gradle.kts:21`.

| الوظائف المعلنة في Android | HTTP والمسارات المعلنة (غير مؤكدة) | مرجع Android | ما لا يمكن إثباته دون Laravel |
|---|---|---|---|
| Auth: دخول وخروج وهوية المستخدم | `POST auth/login`, `POST auth/logout`, `GET auth/me` | `RattilApiService.kt:48-56` | تسجيل المسارات، middleware، شكل الاستجابة والأخطاء، token expiry/revocation |
| Admin: لوحة وتقارير | `GET admin/dashboard`, `GET admin/reports?from=&to=` | `RattilApiService.kt:58-67` | أسماء/أنواع الحقول الفعلية، شروط التاريخ، التفويض |
| Admin: طلاب ورسائل وسلة/استعادة | `GET/POST admin/students`, `GET admin/students/trashed`, `POST admin/students/{id}/restore`, `GET/PUT/DELETE admin/students/{id}`, `POST admin/students/{id}/messages` | `RattilApiService.kt:68-100` | Request/validation/response؛ pagination؛ soft-delete؛ صلاحيات السجل |
| Admin: معلمون وسلة/استعادة | `GET/POST admin/teachers`, `GET admin/teachers/trashed`, `POST admin/teachers/{id}/restore`, `PUT/DELETE admin/teachers/{id}` | `RattilApiService.kt:101-123` | جميع تفاصيل العقد والصلاحيات |
| Admin: حلقات واشتراكات ونقل طلاب | `GET/POST admin/circles`, `GET/PUT/DELETE admin/circles/{id}`, `POST admin/circles/{id}/enrollments`, `POST admin/circles/{circleId}/students/{studentId}/transfer`, `DELETE admin/circles/{circleId}/students/{studentId}` | `RattilApiService.kt:124-164` | أسماء JSON، قواعد enrollment/transfer، التفويض والاستجابات |
| Admin: دورات وتسجيل | `GET/POST admin/courses`, `GET/PUT/DELETE admin/courses/{id}`, `POST admin/courses/{id}/enrollments`, `DELETE admin/courses/{courseId}/enrollments/{enrollmentId}` | `RattilApiService.kt:165-194` | عقد الطلب والاستجابة وسلطة الإلغاء/التسجيل |
| حضور مشترك حسب افتراض العميل | `GET/POST attendance`, `GET/DELETE attendance/{id}`, `POST attendance/{id}/approve`, `POST attendance/{id}/correct` | `RattilApiService.kt:196-220` | هل الدوران مخولان؟ العقد يشير إلى أن التصحيح Admin فقط لكن لا يفرضه Android API؛ قواعد الحالة والاستجابة |
| تسميع مشترك حسب افتراض العميل | `GET/POST memorization`, `GET memorization/options`, `GET memorization/previous?student_id=&surah=` | `RattilApiService.kt:221-236` | الصلاحيات، القيود، البنية والقيم المقبولة |
| Teacher | `GET teacher/dashboard`, `GET teacher/circles/{id}`, `GET teacher/students/{id}` | `RattilApiService.kt:237-246` | تقييد المدرس بحلقاته وطلابه، وJSON الحقيقي |
| Student | `GET student/dashboard`, `PUT student/profile`, `GET student/notifications`, `POST student/notifications/{id}/read` | `RattilApiService.kt:247-259` | حصر البيانات بالطالب الحالي وقواعد تحديث الملف/قراءة الرسائل |

### بيانات يرسلها Android أو يتوقعها — ليست JSON موثقًا من الخادم

- `RattilModels.kt:29-40`: يتوقع طلب login `username`, `password`, `device_name`؛ واستجابة `token`, `user`، مع `expires_at` اختياري. لا نعرف إن كان الخادم يقبل هذا الطلب أو يعيد هذه المفاتيح.
- `RattilModels.kt:18-25`: يتوقع للمستخدم `id`, `name`, `username`, `role`, `is_active`, `student_id`, `teacher_id`.
- بقية الطلبات والاستجابات ممثلة في DTOs من `RattilModels.kt:43-455`، لكن لا يوجد Laravel Resource أو مثال JSON يمكن مقارنته بها.
- `RattilRepository.kt:64-93` يتوقع أخطاء JSON بها `message` و/أو `errors`، ويحوّل رموز HTTP معينة إلى رسائل مستخدم. لا دليل أن الخادم يرجع هذا التنسيق أو كل هذه الرموز.

## 4. مطابقة Android مع Laravel

| محور المطابقة | ما يثبته Android | الدليل من Laravel | النتيجة |
|---|---|---|---|
| Methods والمسارات | 51 دالة Retrofit في `RattilApiService.kt:48-259` | لا routes API متاحة | غير قابل للمقارنة؛ لا يوجد مسار مؤكد |
| Request JSON والحقول | DTOs في `RattilModels.kt:29-455`، وطلبات موزعة في `RattilRepository.kt` | لا Form Requests/API Controllers | غير مؤكد |
| أسماء الحقول وأنواعها | Moshi `@Json` وKotlin types/defaults | لا API Resources/JSON حقيقي | غير مؤكد؛ لا يمكن إعلان mismatch محدد موثوق |
| Response JSON | أنواع Retrofit المعلنة، منها Lists وDTOs مباشرة | لا API Resources أو traces | غير مؤكد؛ لا يمكن إثبات direct list مقابل pagination/wrapper |
| Validation ورسائل 4xx | parsing عام لـ`message`/`errors` وتخمين رسائل حسب status في Repository | لا Form Requests أو استجابات فعلية | غير مؤكد |
| Authentication | `Authorization: Bearer` عند وجود token | لا Sanctum config أو route middleware | غير مؤكد |
| Authorization للأدوار | اختيار شاشات بناءً على `user.role` في `MainActivity.kt:120-124` | لا Policies/Middleware API | غير مؤكد؛ توجيه Android لا يثبت صلاحية الخادم |

لا أسجل اختلافات مؤكدة بين Android وLaravel لعدم توفر جانب Laravel. أي اختلاف لاحظ في التقرير الهندسي السابق بين Retrofit ومتحكمات الويب/المواصفة لا يكفي لتقرير عقد API: لا نعرف إن كانت ملفات الويب هي backend المقصود أو إن كانت هناك طبقة API منفصلة.

## 5. سياسة المصادقة والصلاحيات

### ما يظهر في Android

- `RattilApiClient.kt:46-60` يضيف `Accept: application/json` و`Content-Type: application/json`، ويرسل `Authorization: Bearer <token>` إذا كان token موجودًا.
- الدور يحدد وجهة التنقل في `MainActivity.kt:120-124`. هذا تحكم واجهة وليس حاجز صلاحيات أمنيًا.
- لا يستطيع هذا الفحص تأكيد استخدام Sanctum، ولا اسم guard أو middleware أو صلاحية أي دور/مورد على الخادم.

### ما لا يمكن تقريره

- الأدوار المسموحة لكل مسار، ومنع الطالب من قراءة بيانات طالب آخر، ومنع المعلم من تجاوز حلقاته، وحماية عمليات Admin.
- هل إصدار token مقيد الصلاحيات، وما مدة صلاحيته، وهل الإبطال يحذف token الحالي أو جميع tokens.
- هل API يستخدم Bearer tokens أصلًا. المواصفة تدّعي استخدام Sanctum، لكن لا يوجد كود Laravel يؤكد ذلك.

## 6. دورة الجلسة وسياسة الانتهاء

| الحدث | السلوك الموجود في Android | سياسة Laravel الفعلية |
|---|---|---|
| Login | `RattilRepository.kt:96-102` يرسل `LoginRequest` ويحفظ token والمستخدم عند نجاح فك الاستجابة؛ نموذج المستخدم يتضمن `expires_at` اختياريًا لكن لا يظهر استخدامه | غير معروفة |
| حفظ الرمز | `SessionManager.kt:64-69` يكتب token نصًا عاديًا في Preferences DataStore، ويحتفظ بنسخة في `MutableStateFlow` | لا يمكن ربط token بتخزين Sanctum أو عمره |
| استعادة التطبيق | `SessionManager.kt:50-58` يقرأ DataStore بتزامن `runBlocking`. `AuthViewModel.kt:35-44` يجمع المستخدم ويطلب `auth/me` إذا كان token موجودًا | لا نعرف هل token ما زال صالحًا |
| Refresh Me | `RattilRepository.kt:110-116` ينفذ `GET auth/me` ويحدث بيانات المستخدم عند النجاح؛ هذا **ليس** تجديد token | لا يوجد دليل endpoint refresh token؛ لا نفترض وجوده |
| فشل `auth/me` | نتيجة الاستدعاء مهملة في `AuthViewModel.kt:41-44`. الخطأ غير 401 لا يمسح المستخدم المحفوظ؛ قد تبقى البوابة معروضة أثناء offline | لا نعرف إن كانت الشبكة انقطعت أو token رُفض إلا من نتيجة API غير المعروضة |
| HTTP 401 | `RattilApiClient.kt:56-60` يرسل حدث انتهاء لكل 401 عدا URL ينتهي بـ`auth/login`; `SessionManager.kt:94-97` يمسح الذاكرة ويستخدم `tryEmit`; `AuthViewModel.kt:51-61` يمسح DataStore عند استلام الحدث | لا نعرف معنى 401 أو سياسة revocation. لا يوجد refresh retry مثبت |
| Logout | `RattilRepository.kt:104-108` يحاول `POST auth/logout` ثم يمسح محليًا سواء نجح الطلب أو فشل | غير معروف هل المسار موجود أو ما الذي يبطل على الخادم |
| انقطاع الإنترنت | Repository يعيد `ApiResult.Error` عند IOException؛ session تبقى محليًا، ونتيجة refresh عند بدء التشغيل لا تستخدم | لا يمكن التمييز من الخادم أو تقييم وضع offline بلا اختبار |

**خلاصة الانتهاء:** لا توجد سياسة انتهاء صالحة للإثبات. `expires_at` حقل اختياري متوقع من Android فقط؛ لا دليل Laravel على TTL أو إبطال أو refresh. لا يوجد دليل تنفيذ Refresh Token في الملفات الموجودة.

## 7. توصيات حماية Token وترحيل الجلسات

هذه توصيات للتنفيذ في مرحلة لاحقة، وليست تغييرات منفذة:

1. استخدام مفتاح تشفير AES-GCM مولّد/مُدار في Android Keystore، مع تشفير token قبل كتابته في تخزين التطبيق. حفظ IV والنسخة المشفرة مع version/schema، وعدم تسجيل الرمز أو جسم login.
2. عدم اعتبار DataStore وحده مخزنًا مشفرًا. قصر ما يحفظ من بيانات المستخدم على ما يلزم، وفصل رمز المصادقة عن حالة واجهة المستخدم.
3. ترحيل سلس: عند أول تشغيل بعد الإصدار الجديد، قراءة المفتاح القديم مرة واحدة، تشفير القيمة وكتابتها إلى المفتاح الجديد، ثم التحقق من نجاح الكتابة وفكها محليًا قبل حذف المفتاح القديم. لا تمسح الجلسة عند فشل ترحيل عابر؛ احتفظ بالنسخة القديمة مؤقتًا، أظهر خطأ قابلًا لإعادة المحاولة، ولا تحذفها إلا بعد ترحيل ناجح. وثّق نافذة التوافق ومخاطر وجود نسخة قديمة نصية، ثم أزل fallback القديم في إصدار لاحق بعد التأكد من نجاح الترحيل.
4. إذا كان مفتاح Keystore مفقودًا/غير قابل للاستخدام (مثل إعادة ضبطه أو تغير حالة الجهاز)، لا تسجل خروجًا صامتًا أو تمسح بيانات الجلسة دون تفسير. اطلب إعادة مصادقة واضحة، وامسح الرمز القديم بعد إقرار المستخدم أو بعد رفض الخادم له.
5. اطلب من فريق Laravel سياسة معلنة لعمر Sanctum token والإبطال عند logout وتعطيل الحساب، واستجابات 401/403، وهل يوجد refresh فعلي. لا تبنِ refresh تلقائيًا قبل وجود endpoint وآلية موثقة.
6. بعد تثبيت ذلك، اختبر الترحيل من النسخة السابقة، فشل Keystore، 401 متزامنة، offline، logout أثناء انقطاع الشبكة، وإعادة تشغيل التطبيق دون إرسال بيانات حقيقية إلى سجلات الاختبار.

## 8. ما يلزم لتثبيت العقد

يرجى توفير مشروع Laravel المرتبط نفسه (أو commit/tag محدد منه)، مع الملفات التالية كاملة وبمساراتها الأصلية:

1. `routes/api.php` وأي ملفات routes إضافية يتم تحميلها من `RouteServiceProvider`/bootstrap، مع نسخة `php artisan route:list --path=api -v` بعد إزالة أي بيانات بيئية سرية.
2. جميع API Controllers والخدمات التي تستدعيها لمسارات Rattil.
3. Form Requests، API Resources/Collections، Transformers/DTOs أو أي كود يبني JSON.
4. `bootstrap/app.php` أو إعدادات RouteServiceProvider، middleware، guards/providers من `config/auth.php`، إعداد Sanctum من `config/sanctum.php`، وسياسات/Gates.
5. Models والعلاقات/Scopes ذات الصلة بالأدوار وملكية الطلاب والحلقات.
6. Migrations المرتبطة بـusers/roles/students/teachers/tokens/attendance/memorization/courses/circles/notifications، وأي migrations تعدلها.
7. `composer.json` و`composer.lock` لمعرفة نسخ Laravel وSanctum، مع حذف الأسرار من `.env`؛ لا ترسل كلمات مرور أو tokens.
8. OpenAPI أو أمثلة HTTP ناجحة وفاشلة من بيئة اختبار، مع بيانات مستعارة بالكامل، إذا كان التنفيذ غير موجود في المصدر أو يتطلب توضيح middleware الخارجي.

بعد توفرها، يمكن إنشاء جدول حقيقي لكل Route مع الـmiddleware والـRequest والـResource وقواعد Form Request والحالات والرسائل كما ينفذها المصدر، ثم مطابقة ذلك مع Android.

## 9. الملفات التي قد تحتاج تعديلًا لاحقًا

لا تعديل الآن. بعد إثبات العقد، الملفات المرشحة للمراجعة/التعديل هي:

- Android: `app/src/main/java/com/example/data/remote/RattilApiService.kt`, `RattilModels.kt`, `RattilRepository.kt`, `RattilApiClient.kt`, `SessionManager.kt`, `AuthViewModel.kt`, `MainActivity.kt`، وViewModels الخاصة بالأدوار حسب نتائج المطابقة.
- Laravel: ملفات Routes وAPI Controllers وRequests وResources وMiddleware/Policies وSanctum config/migrations ذات الصلة، لكن لا يمكن تحديد الأسماء أو الحاجة لتعديلها قبل رؤية المشروع.

**لم يُغيّر أي ملف من ملفات التطبيق أو قاعدة البيانات.** أُنشئ هذا التقرير فقط بناء على طلب المستخدم.

