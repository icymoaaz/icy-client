# Icy Client (Fabric 1.21.11)

## بناء المود على GitHub
1. اعمل repository جديد على GitHub.
2. ارفع كل الملفات (Add file > Upload files).
3. لو فولدر `.github` ما اترفعش: Add file > Create new file، واكتب الاسم
   `.github/workflows/build.yml` والصق محتواه.
4. افتح تبويب Actions واستنى البناء، ونزّل `icy-client` من صفحة التشغيل.

## أو على جهازك
محتاج Java 21 و Gradle 9.2، وبعدين `gradle build`. الملف هيطلع في `build/libs`.

## التشغيل
نزّل Fabric Loader لـ 1.21.11، وحط في فولدر `mods`:
- `icy-client-1.0.1.jar`
- Fabric API لـ 1.21.11

اضغط Right Shift جوه اللعبة.
