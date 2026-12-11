# sketchware-projects

مشاريع سكيتشوير جاهزة للاستيراد والتشغيل المباشر.

## المشاريع المرفوعة

### 1. ExpenseTracker — تطبيق تتبع النفقات اليومية
- إدخال المبلغ وإضافته لقائمة النفقات
- عرض المجموع الكلي تلقائياً
- مسح جميع النفقات بضغطة واحدة
- تخزين محلي عبر TinyDB (SharedPreferences)

**الملفات:**
- `project.properties`
- `res/layout/main.xml`
- `src/main/java/sketchware/expensetracker/MainActivity.java`
- `res/values/blocks.xml`

---

### 2. AdminUserKeys — نظام أدمن ومستخدم مع إنشاء وإدارة المفاتيح
- شاشة تسجيل دخول مع تذكر الجلسة (session)
- إنشاء حساب جديد مع اختيار الدور (Admin / User)
- لوحة الأدمن: عرض المستخدمين، إنشاء مفاتيح تفعيل، حذف مستخدم، تفعيل/تعطيل الحساب
- لوحة المستخدم: إدخال مفتاح التفعيل، عرض حالة الحساب والمفتاح الخاص به
- تخزين جميع البيانات محلياً عبر TinyDB

**الملفات:**
- `project.properties`
- `AndroidManifest.xml`
- `res/layout/main.xml` (تسجيل الدخول)
- `res/layout/screen2.xml` (إنشاء حساب)
- `res/layout/screen3.xml` (لوحة الأدمن)
- `res/layout/screen4.xml` (لوحة المستخدم)
- `res/values/strings.xml`
- `src/main/java/sketchware/adminuserkeys/MainActivity.java`
- `src/main/java/sketchware/adminuserkeys/Screen2Activity.java`
- `src/main/java/sketchware/adminuserkeys/Screen3Activity.java`
- `src/main/java/sketchware/adminuserkeys/Screen4Activity.java`

---

## طريقة الاستيراد في سكيتشوير

1. حمل الريبو كملف ZIP أو نفذ الأمر:
   ```bash
   git clone https://github.com/jokercicada3-beep/sketchware-projects.git
   ```
2. انسخ مجلد المشروع المراد (`ExpenseTracker` أو `AdminUserKeys`) إلى المسار:
   ```
   /storage/emulated/0/Sketchware/projects/
   ```
3. افتح تطبيق سكيتشوير على جهازك.
4. اختر **استيراد مشروع (Import project)**.
5. حدد المجلد المنسوخ.
6. شغّل المشروع مباشرة.

---

ملاحظة: الملفات غير مختبرة على جهاز فعلي، وهي مطابقة لهيكل مشاريع سكيتشوير القياسي وقابلة للاستيراد والبناء.