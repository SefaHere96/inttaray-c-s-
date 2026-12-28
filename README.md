# SRowser — Android TV browser

A starter Android Studio project for Grundig Android TV / Android 14.

## Included
- Android TV launcher entry
- SRowser splash screen with “by SefaHere96”
- WebView-based browsing, Google search and URL navigation
- TV remote focusable controls, Back navigation and full-screen toggle
- JavaScript, DOM storage and HTML5 media settings

## Build APK
1. Open this folder in Android Studio.
2. Allow Gradle sync and install Android SDK Platform 35 if prompted.
3. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Important limitations
This is a first functional prototype, not a full Chromium browser. Android System WebView provides the rendering engine, so sites requiring desktop Chrome features, Widevine/DRM, protected streaming, extensions, or advanced download handling may not work. DRM services such as Netflix may require their official TV app. Test on the exact Grundig model before wider distribution.
