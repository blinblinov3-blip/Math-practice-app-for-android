# Applied ONLY with -PtestRelease (Firebase Test Lab instrumentation against the minified release build).
# The androidTest APK links against androidx/kotlin classes provided by the app APK, so they must
# survive R8 under their real names. App code (com.example.**, Symja, etc.) is still shrunk/optimized.
-dontobfuscate
-keep class androidx.** { *; }
-keep interface androidx.** { *; }
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }
-keep class org.junit.** { *; }
-dontwarn **
-keep class javax.** { *; }
-keep interface javax.** { *; }
-keep class dagger.** { *; }
-keep class org.hamcrest.** { *; }
-keep class com.google.common.** { *; }
-keep class com.google.errorprone.** { *; }
-keep class org.jspecify.** { *; }
