# Preserve Xposed entry points
-keep public class * implements de.robv.android.xposed.IXposedHookLoadPackage
-keep public class * implements de.robv.android.xposed.IXposedHookZygoteInit
-keep public class * implements de.robv.android.xposed.IXposedHookInitPackageResources

# Preserve BuildConfig for Xposed module identification
-keep class balti.xposed.pixelifygooglephotos.BuildConfig { *; }

# Preserve DeviceProps for dynamic field access if needed (though mostly static)
-keep class balti.xposed.pixelifygooglephotos.DeviceProps { *; }