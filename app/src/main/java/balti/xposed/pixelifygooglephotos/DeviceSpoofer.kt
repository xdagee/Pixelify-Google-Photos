package balti.xposed.pixelifygooglephotos

import android.os.Build
import android.util.Log
import balti.xposed.pixelifygooglephotos.Constants.PACKAGE_NAME_GOOGLE_PHOTOS
import balti.xposed.pixelifygooglephotos.Constants.PREF_DEVICE_TO_SPOOF
import balti.xposed.pixelifygooglephotos.Constants.PREF_ENABLE_VERBOSE_LOGS
import balti.xposed.pixelifygooglephotos.Constants.PREF_REMOTE_DEVICE_CONFIG
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL
import balti.xposed.pixelifygooglephotos.Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Codenames of pixels:
 * https://oneandroid.net/all-google-pixel-codenames-from-sailfish-to-redfin/
 *
 * Device properties stored in [DeviceProps].
 */
class DeviceSpoofer: IXposedHookLoadPackage {

    /**
     * Simple message to log messages in lsposed log as well as android log.
     */
    private fun log(message: String){
        XposedBridge.log("PixelifyGooglePhotos: $message")
        Log.d("PixelifyGooglePhotos", message)
    }

    /**
     * To read preference of user.
     */
    private val pref by lazy {
        XSharedPreferences(BuildConfig.APPLICATION_ID, Constants.SHARED_PREF_FILE_NAME)
    }

    @Volatile
    private var verboseLog: Boolean = false

    @Volatile
    private var spoofedSystemProps: Map<String, String> = emptyMap()

    @Volatile
    private var spoofedSdkInt: Int? = null

    private val systemPropertiesHooked = AtomicBoolean(false)

    internal companion object {
        private const val CLASS_SYSTEM_PROPERTIES = "android.os.SystemProperties"

        private val BUILD_KEY_TO_SYSPROPS: Map<String, List<String>> = mapOf(
            "BRAND" to listOf(
                "ro.product.brand",
                "ro.product.system.brand",
                "ro.product.vendor.brand",
                "ro.product.odm.brand",
                "ro.product.product.brand",
                "ro.product.system_ext.brand"
            ),
            "MANUFACTURER" to listOf(
                "ro.product.manufacturer",
                "ro.product.system.manufacturer",
                "ro.product.vendor.manufacturer",
                "ro.product.odm.manufacturer",
                "ro.product.product.manufacturer",
                "ro.product.system_ext.manufacturer"
            ),
            "DEVICE" to listOf(
                "ro.product.device",
                "ro.product.system.device",
                "ro.product.vendor.device",
                "ro.product.odm.device",
                "ro.product.product.device",
                "ro.product.system_ext.device"
            ),
            "PRODUCT" to listOf(
                "ro.product.name",
                "ro.product.system.name",
                "ro.product.vendor.name",
                "ro.product.odm.name",
                "ro.product.product.name",
                "ro.product.system_ext.name"
            ),
            "MODEL" to listOf(
                "ro.product.model",
                "ro.product.system.model",
                "ro.product.vendor.model",
                "ro.product.odm.model",
                "ro.product.product.model",
                "ro.product.system_ext.model"
            ),
            "FINGERPRINT" to listOf(
                "ro.build.fingerprint",
                "ro.system.build.fingerprint",
                "ro.vendor.build.fingerprint",
                "ro.odm.build.fingerprint",
                "ro.product.build.fingerprint",
                "ro.system_ext.build.fingerprint",
                "ro.bootimage.build.fingerprint"
            )
        )

        internal fun shouldSkipPackage(
            strictlyCheckGooglePhotos: Boolean,
            packageName: String?
        ): Boolean {
            return strictlyCheckGooglePhotos && packageName != PACKAGE_NAME_GOOGLE_PHOTOS
        }

        internal fun resolveAndroidVersion(
            followDevice: Boolean,
            manualLabel: String?,
            device: DeviceProps.DeviceEntries?
        ): DeviceProps.AndroidVersion? {
            return if (followDevice) {
                device?.androidVersion
            } else {
                manualLabel?.takeIf { it.isNotBlank() }?.let {
                    DeviceProps.getAndroidVersionFromLabel(it)
                }
            }
        }

        internal fun buildSystemPropertiesMap(
            deviceProps: Map<String, String>?,
            androidVersion: DeviceProps.AndroidVersion?
        ): Map<String, String> {
            val map = LinkedHashMap<String, String>()
            deviceProps?.forEach { (buildKey, value) ->
                BUILD_KEY_TO_SYSPROPS[buildKey]?.forEach { propKey ->
                    map[propKey] = value
                }
            }
            if (androidVersion != null) {
                map["ro.build.version.release"] = androidVersion.release
                map["ro.build.version.release_or_codename"] = androidVersion.release
                map["ro.build.version.sdk"] = androidVersion.sdk.toString()
            }
            return map
        }
    }

    private fun reloadPrefs() {
        try {
            pref.reload()
            pref.getString(PREF_REMOTE_DEVICE_CONFIG, null)?.takeIf { it.isNotBlank() }?.let {
                DeviceProps.loadRemoteConfig(it)
            }
        } catch (t: Throwable) {
            log("Failed to reload preferences: ${t.message}")
        }
    }

    private fun resolveDeviceToSpoof(): DeviceProps.DeviceEntries? {
        val deviceName = pref.getString(PREF_DEVICE_TO_SPOOF, DeviceProps.defaultDeviceName)
        log("Device spoof: $deviceName")
        return DeviceProps.getDeviceProps(deviceName)
    }

    private fun resolveAndroidVersionToSpoof(device: DeviceProps.DeviceEntries?): DeviceProps.AndroidVersion? {
        return resolveAndroidVersion(
            followDevice = pref.getBoolean(PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, false),
            manualLabel = pref.getString(PREF_SPOOF_ANDROID_VERSION_MANUAL, null),
            device = device
        )
    }

    /**
     * Inspired by:
     * https://github.com/itsuki-t/FakeDeviceData/blob/master/src/jp/rmitkt/xposed/fakedevicedata/FakeDeviceData.java
     */
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam?) {
        reloadPrefs()

        /**
         * If user selects to never use this on any other app other than Google photos,
         * then check package name and return if necessary.
         */
        if (shouldSkipPackage(
                strictlyCheckGooglePhotos = pref.getBoolean(PREF_STRICTLY_CHECK_GOOGLE_PHOTOS, true),
                packageName = lpparam?.packageName
            )
        ) return

        verboseLog = pref.getBoolean(PREF_ENABLE_VERBOSE_LOGS, false)
        val finalDeviceToSpoof = resolveDeviceToSpoof()
        val androidVersionToSpoof = resolveAndroidVersionToSpoof(finalDeviceToSpoof)
        spoofedSystemProps = buildSystemPropertiesMap(finalDeviceToSpoof?.props, androidVersionToSpoof)
        spoofedSdkInt = androidVersionToSpoof?.sdk

        log("Loaded DeviceSpoofer for ${lpparam?.packageName}")
        log("Device spoof: ${finalDeviceToSpoof?.deviceName}")

        val classLoader = lpparam?.classLoader ?: return

        finalDeviceToSpoof?.props?.run {

            if (keys.isEmpty()) return@run

            val classBuild = try {
                XposedHelpers.findClass("android.os.Build", classLoader)
            } catch (t: Throwable) {
                log("Failed to find android.os.Build: ${t.message}")
                return@run
            }
            keys.forEach { key ->
                try {
                    XposedHelpers.setStaticObjectField(classBuild, key, this[key])
                    if (verboseLog) log("DEVICE PROPS: $key - ${this[key]}")
                } catch (t: Throwable) {
                    log("Failed to spoof Build.$key: ${t.message}")
                }
            }

        }

        androidVersionToSpoof?.getAsMap()?.run {

            val classBuild = try {
                XposedHelpers.findClass("android.os.Build.VERSION", classLoader)
            } catch (t: Throwable) {
                log("Failed to find android.os.Build.VERSION: ${t.message}")
                return@run
            }

            keys.forEach { key ->
                try {
                    XposedHelpers.setStaticObjectField(classBuild, key, this[key])
                    if (verboseLog) log("VERSION SPOOF: $key - ${this[key]}")
                } catch (t: Throwable) {
                    log("Failed to spoof Build.VERSION.$key: ${t.message}")
                }
            }
        }

        hookSystemPropertiesIfNeeded(classLoader)

    }

    private fun hookSystemPropertiesIfNeeded(classLoader: ClassLoader) {
        if (spoofedSystemProps.isEmpty() && spoofedSdkInt == null) return
        if (!systemPropertiesHooked.compareAndSet(false, true)) return

        var hookedAny = false

        val stringHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam?) {
                val key = param?.args?.firstOrNull() as? String ?: return
                val spoofed = spoofedSystemProps[key] ?: return
                param.result = spoofed
                if (verboseLog) log("SYSPROP: $key -> $spoofed")
            }
        }

        try {
            XposedHelpers.findAndHookMethod(
                CLASS_SYSTEM_PROPERTIES,
                classLoader,
                "get",
                String::class.java,
                stringHook
            )
            hookedAny = true
        } catch (t: Throwable) {
            log("Failed to hook SystemProperties.get(String): ${t.message}")
        }

        try {
            XposedHelpers.findAndHookMethod(
                CLASS_SYSTEM_PROPERTIES,
                classLoader,
                "get",
                String::class.java,
                String::class.java,
                stringHook
            )
            hookedAny = true
        } catch (t: Throwable) {
            log("Failed to hook SystemProperties.get(String, String): ${t.message}")
        }

        try {
            XposedHelpers.findAndHookMethod(
                CLASS_SYSTEM_PROPERTIES,
                classLoader,
                "getInt",
                String::class.java,
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam?) {
                        val key = param?.args?.firstOrNull() as? String ?: return
                        if (key == "ro.build.version.sdk") {
                            val sdk = spoofedSdkInt ?: return
                            param.result = sdk
                            if (verboseLog) log("SYSPROP_INT: $key -> $sdk")
                        }
                    }
                }
            )
            hookedAny = true
        } catch (t: Throwable) {
            log("Failed to hook SystemProperties.getInt(String, int): ${t.message}")
        }

        if (!hookedAny) {
            systemPropertiesHooked.set(false)
        }
    }

}