# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# -----------------------------
# Gson: Keep model classes and fields used for JSON parsing
# -----------------------------
# Keep all your app's data classes (replace package if needed)
-keep class com.wesleyng.citizenapp.data.model.** {
    <fields>;
    <methods>;
}

-keepclassmembers class com.wesleyng.citizenapp.data.model.** {
    <fields>;
}

-keepclassmembers class com.wesleyng.citizenapp.data.model.** {
    public <init>(...);
}

# Keep generic type information for Gson
-keepattributes Signature

# Keep annotations used in your models
-keepattributes *Annotation*