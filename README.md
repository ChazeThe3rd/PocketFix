# PocketFix (100% offline)

Camera-based electronics troubleshooter: on-device OCR (ML Kit), TFLite object-detector slot
(simulated boxes until you add `app/src/main/assets/components_detector.tflite`), offline Room
knowledge base (18 entries) and a local Repair Log with before/after photos. No INTERNET permission.

## Get the APK (no Android Studio needed)
1. Create a new GitHub repo and push the contents of this folder to the `main` branch.
2. Open the repo's **Actions** tab -> **Build PocketFix Debug APK** (runs automatically on push, or press *Run workflow*).
3. When it turns green, open the run and download the **pocketfix-debug-apk** artifact (a zip containing `app-debug.apk`).
4. Copy `app-debug.apk` to your phone and tap it (allow "install unknown apps" for your file manager).

## Or build locally
Android Studio (Ladybug or newer, JDK 17): *File -> Open* this folder, let Gradle sync, then
*Build -> Build APK(s)*. Output: `app/build/outputs/apk/debug/app-debug.apk`.
Command line (Gradle 8.10+ installed): `gradle assembleDebug`.
