# MiniSocialMediaApp

تطبيق تواصل اجتماعي مصغّر مبني بـ **Java** و**Android Studio** كمشروع لمساق تطوير تطبيقات الجوال 2 في جامعة الأقصى، ويعتمد على خدمات **Firebase** للمصادقة، حفظ المنشورات، والدردشة الفورية.

## الميزات الأساسية
- **المصادقة وإدارة الحسابات:** تسجيل الدخول (`LoginActivity`) وإنشاء حساب جديد (`RegisterActivity`) عبر Firebase Authentication.
- **صور البروفايل (Base64):** تحويل الصورة المختارة إلى Base64 مصغّر وحفظها مع بيانات المستخدم لتجنب قيود/فوترة Firebase Storage.
- **المنشورات:** نشر منشورات نصية وعرضها لحظياً في `RecyclerView` (`activity_main.xml` و`item_post.xml`) عبر Cloud Firestore.
- **الدردشة الفورية:** إرسال واستقبال الرسائل الفورية تحت المسار `chats/global` عبر Firebase Realtime Database.
- **الواجهة:** تصميم بسيط وهادئ باللون الأبيض، الرمادي الفاتح، والأزرق السماوي.

## التقنيات المستخدمة
- **اللغة والإطار:** Java, Android SDK, XML, Material Components
- **الخدمات الخلفية:** Firebase Authentication, Cloud Firestore, Firebase Realtime Database

## هيكل الملفات الرئيسي
- `app/src/main/java/com/example/minisocialmediaapp/LoginActivity.java`
- `app/src/main/java/com/example/minisocialmediaapp/RegisterActivity.java`
- `app/src/main/java/com/example/minisocialmediaapp/MainActivity.java`
- `app/src/main/res/layout/activity_login.xml`
- `app/src/main/res/layout/activity_register.xml`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/layout/item_post.xml`
- `app/src/main/AndroidManifest.xml`

## إعدادات Firebase
1. أنشئ مشروعاً على Firebase Console وأضف تطبيق Android بحزمة `com.example.minisocialmediaapp`.
2. نزّل ملف `google-services.json` وضعه داخل مجلد `app/`.
3. فعّل **Authentication** (البريد الإلكتروني/كلمة المرور).
4. أنشئ **Cloud Firestore** و**Realtime Database** في وضع الاختبار (Test Mode) أثناء التطوير.

## طريقة التشغيل
1. افتح المشروع في **Android Studio**.
2. نفّذ **File > Sync Project with Gradle Files**.
3. نفّذ **Build > Clean Project** ثم **Build > Rebuild Project**.
4. شغّل التطبيق على محاكي أو هاتف Android متصل بالإنترنت.
## التحميل والعرض
- **ملف التطبيق (APK):** [MiniSocialMediaApp.apk](./MiniSocialMediaApp.apk)
- **فيديو العرض (Demo):** ضعي هنا رابط الفيديو على Google Drive أو YouTube
