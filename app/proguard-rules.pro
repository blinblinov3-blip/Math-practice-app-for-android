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

# --- Math Mastery release rules ---
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# Enum names are persisted in Room/DataStore as strings (stage, tier, track, theme).
-keepclassmembers enum com.example.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    **[] $VALUES;
    public *;
}

# Room entities/DAOs (Room ships its own rules; keeping our schema classes is a cheap safety net).
-keep class com.example.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase { <init>(...); }

# Hilt entry points are generated; keep the application and Hilt-generated components.
-keep class com.example.AxiomApplication { *; }
-keep class **_HiltModules* { *; }
-keep class dagger.hilt.internal.aggregatedroot.codegen.** { *; }

# Curriculum JSON is parsed by hand with org.json, so no reflection-based model rules are needed.
-dontwarn org.json.**
-dontwarn com.google.errorprone.annotations.**

# --- Symja (matheclipse-core) algebra engine ---
# Symja creates its built-in functions and rule sets by class name and reflection, so its own
# packages are kept whole. Libraries it calls directly are left to R8's normal shrinking.
-keep class org.matheclipse.** { *; }
-keep class org.apfloat.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod,Exceptions
# Desktop-only APIs Symja references for plotting, image export, timing and code generation.
# They are never reached by the answer checker; on Android the engine falls back if they are.
-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn javax.lang.model.**
-dontwarn java.lang.management.**
-dontwarn org.osgi.framework.**
-dontwarn edu.umd.cs.findbugs.annotations.**
-dontwarn javax.script.**
-dontwarn org.apache.logging.log4j.**
