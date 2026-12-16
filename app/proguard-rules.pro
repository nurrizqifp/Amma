# Amma release R8 / ProGuard rules
-keep class id.amma.app.AmmaApplication { *; }
-keep class id.amma.MainActivity { *; }

# Strip debug logs in release build
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
