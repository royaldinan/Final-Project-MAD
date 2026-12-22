# Keep WebView bridge and JavaScript-facing classes if custom bridges are added later.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
