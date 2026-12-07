# مواصفات Laravel REST API لتطبيق رَتِّل (Rattil)

تم تصميم تطبيق Android ليتكامل مباشرة مع قاعدة بيانات وموديلات نظام Laravel الحالية باستخدام **Laravel Sanctum** (Bearer Token) عبر المسار الأساسي `/api/v1/`، دون إنشاء نظام مستخدمين أو بيانات منفصل.

## 1. المصادقة (Auth)
- `POST /api/v1/auth/login` — يستقبل `{ username, password, device_name }`، يتحقق من `is_active = true` ويعيد `{ token, user: { id, name, username, role, is_active, student_id, teacher_id } }`.
- `POST /api/v1/auth/logout` — يحذف التوكن الحالي ويعيد `{ message }`.
- `GET /api/v1/auth/me` — يعيد بيانات المستخدم الحالي.

## 2. بوابة المدير (`role:admin`)
- `GET /api/v1/admin/dashboard` — `{ student_count, teacher_count, circle_count, course_count }`
- `GET /api/v1/admin/reports?from=&to=` — `{ from, to, totals: { sessions, records, present, absent, memorization_count }, students: [{ id, name, total, present, absent }] }`
- **الطلاب:** `GET/POST /api/v1/admin/students`, `GET /api/v1/admin/students/trashed`, `POST /api/v1/admin/students/{id}/restore`, `GET/PUT/DELETE /api/v1/admin/students/{id}`, `POST /api/v1/admin/students/{id}/messages`
- **المحفّظون:** `GET/POST /api/v1/admin/teachers`, `GET /api/v1/admin/teachers/trashed`, `POST /api/v1/admin/teachers/{id}/restore`, `PUT/DELETE /api/v1/admin/teachers/{id}`
- **الحلقات:** `GET/POST /api/v1/admin/circles`, `GET/PUT/DELETE /api/v1/admin/circles/{id}`, `POST /api/v1/admin/circles/{id}/enrollments`, `POST /api/v1/admin/circles/{circleId}/students/{studentId}/transfer`, `DELETE /api/v1/admin/circles/{circleId}/students/{studentId}`
- **الدورات:** `GET/POST /api/v1/admin/courses`, `GET/PUT/DELETE /api/v1/admin/courses/{id}`, `POST /api/v1/admin/courses/{id}/enrollments`, `DELETE /api/v1/admin/courses/{courseId}/enrollments/{enrollmentId}`

## 3. الحضور والتسميع المشترك (`role:admin,teacher`)
- `GET/POST /api/v1/attendance`, `GET/DELETE /api/v1/attendance/{id}`, `POST /api/v1/attendance/{id}/approve`, `POST /api/v1/attendance/{id}/correct` (للمدير فقط)
- `GET/POST /api/v1/memorization`, `GET /api/v1/memorization/options`, `GET /api/v1/memorization/previous?student_id=&surah=`

## 4. بوابة المحفّظ (`role:teacher`)
- `GET /api/v1/teacher/dashboard`
- `GET /api/v1/teacher/circles/{id}`
- `GET /api/v1/teacher/students/{id}`

## 5. بوابة الطالب (`role:student`)
- `GET /api/v1/student/dashboard`
- `PUT /api/v1/student/profile`
- `GET /api/v1/student/notifications`
- `POST /api/v1/student/notifications/{id}/read`
