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

# Keep the AIDL surface used by RootService and Shizuku user services.
-keep class moe.xzr.fivegtile.IFivegController { *; }
-keep class moe.xzr.fivegtile.IFivegController$Stub { *; }
-keep class moe.xzr.fivegtile.IFivegController$Stub$Proxy { *; }
-keep class moe.xzr.fivegtile.service.** { *; }

# Hidden framework APIs are provided by the device at runtime.
-keep class android.os.ServiceManager { *; }
-keep class com.android.internal.telephony.ITelephony { *; }
-dontwarn android.os.ServiceManager
-dontwarn com.android.internal.telephony.**
-keepattributes Signature,InnerClasses,EnclosingMethod
