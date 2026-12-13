# TIME LUX – ساعة فجر حضرموت

**تصميم وإعداد:** أبو مالك هاشم بلقصير الحضرمي  
**الموقع:** اليمن – حضرموت – تريم – ديار آل قصير  
**جوال / واتساب:** 777759521  
© جميع الحقوق محفوظة – أبو مالك هاشم بلقصير الحضرمي.

## المتطلبات وبناء ملف APK
1. افتح هذا المجلد في **Android Studio Ladybug (2024.2+)** أو أحدث مع **JDK 17** و **Android SDK 35**.
2. اسمح لـ Gradle بمزامنة المكتبات (`Sync Project with Gradle Files`).
3. لبناء ملف APK تجريبي للتثبيت على الهاتف:
   ```bash
   ./gradlew assembleDebug
   ```
   سيظهر الملف في: `app/build/outputs/apk/debug/app-debug.apk`.
4. لبناء نسخة إصدار (Release):
   ```bash
   ./gradlew assembleRelease
   ```
