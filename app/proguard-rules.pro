# Preserve Xposed entry points, default constructors, and hook callbacks
-keep public class * implements de.robv.android.xposed.IXposedHookLoadPackage {
    public <init>();
    public void handleLoadPackage(de.robv.android.xposed.callbacks.XC_LoadPackage$LoadPackageParam);
}
-keep public class * implements de.robv.android.xposed.IXposedHookZygoteInit {
    public <init>();
    public void initZygote(de.robv.android.xposed.IXposedHookZygoteInit$StartupParam);
}
-keep public class * implements de.robv.android.xposed.IXposedHookInitPackageResources {
    public <init>();
    public void handleInitPackageResources(de.robv.android.xposed.callbacks.XC_InitPackageResources$InitPackageResourcesParam);
}

# Preserve BuildConfig for Xposed module identification
-keep class balti.xposed.pixelifygooglephotos.BuildConfig { *; }

# Preserve DeviceProps for dynamic field access if needed (though mostly static)
-keep class balti.xposed.pixelifygooglephotos.DeviceProps { *; }