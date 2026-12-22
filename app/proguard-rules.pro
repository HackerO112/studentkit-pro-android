# ProfileInstaller & Startup
-keep class androidx.profileinstaller.** { *; }

# Keep Android WebView JavascriptInterface Bridge intact under R8
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface,Annotation,InnerClasses
-keep class org.studentkit.proplus.engine.AndroidWebBridge { *; }
-keep class org.studentkit.proplus.StudentKitApp
-keep class org.studentkit.proplus.MainActivity
-keep class org.studentkit.proplus.service.** { *; }
