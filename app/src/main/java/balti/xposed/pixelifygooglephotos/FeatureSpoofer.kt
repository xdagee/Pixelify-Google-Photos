package balti.xposed.pixelifygooglephotos

import android.content.pm.FeatureInfo
import android.util.Log
import balti.xposed.pixelifygooglephotos.Constants.PACKAGE_NAME_GOOGLE_PHOTOS
import balti.xposed.pixelifygooglephotos.Constants.PREF_ENABLE_VERBOSE_LOGS
import balti.xposed.pixelifygooglephotos.Constants.PREF_OVERRIDE_ROM_FEATURE_LEVELS
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_FEATURES_LIST
import balti.xposed.pixelifygooglephotos.Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS
import balti.xposed.pixelifygooglephotos.Constants.SHARED_PREF_FILE_NAME
import de.robv.android.xposed.*
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.util.concurrent.atomic.AtomicBoolean

class FeatureSpoofer: IXposedHookLoadPackage {

    /**
     * Actual class is not android.content.pm.PackageManager.
     * It is an abstract class which cannot be hooked.
     * Actual class found from stackoverflow:
     * https://stackoverflow.com/questions/66523720/xposed-cant-hook-getinstalledapplications
     */
    private val CLASS_APPLICATION_MANAGER = "android.app.ApplicationPackageManager"

    /**
     * Method hasSystemFeature(). Two signatures exist. We need to hook both.
     * https://developer.android.com/reference/android/content/pm/PackageManager#hasSystemFeature(java.lang.String)
     * https://developer.android.com/reference/android/content/pm/PackageManager#hasSystemFeature(java.lang.String,%20int)
     */
    private val METHOD_HAS_SYSTEM_FEATURE = "hasSystemFeature"
    private val METHOD_GET_SYSTEM_AVAILABLE_FEATURES = "getSystemAvailableFeatures"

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
        XSharedPreferences(BuildConfig.APPLICATION_ID, SHARED_PREF_FILE_NAME).apply {
            log("Preference location: ${file.canonicalPath}")
        }
    }

    @Volatile
    private var verboseLog: Boolean = false

    @Volatile
    private var overrideCustomROMLevels: Boolean = true

    @Volatile
    private var finalFeaturesToSpoof: Set<String> = emptySet()

    @Volatile
    private var featuresNotToSpoof: Set<String> = emptySet()

    private val hooksInstalled = AtomicBoolean(false)

    internal companion object {
        internal fun resolveFeatureSets(
            selectedDisplayNames: Set<String>?,
            overrideRomLevels: Boolean
        ): Pair<Set<String>, Set<String>> {
            val defaultFeatures = DeviceProps.defaultFeatures
            val defaultFeatureLevelsName = defaultFeatures.map { it.displayName }.toSet()

            val effectiveSet = selectedDisplayNames ?: defaultFeatureLevelsName
            val eligibleFeatures: List<DeviceProps.Features> = when {
                effectiveSet.isEmpty() -> emptyList()
                effectiveSet == defaultFeatureLevelsName -> defaultFeatures
                else -> DeviceProps.allFeatures.filter { effectiveSet.contains(it.displayName) }
            }

            val spoofTrue = LinkedHashSet<String>()
            eligibleFeatures.forEach { spoofTrue.addAll(it.featureFlags) }

            val spoofFalse = if (overrideRomLevels) {
                val allFlags = LinkedHashSet<String>()
                DeviceProps.allFeatures.forEach { allFlags.addAll(it.featureFlags) }
                allFlags.filterTo(LinkedHashSet()) { it !in spoofTrue }
            } else {
                emptySet()
            }

            return Pair(spoofTrue, spoofFalse)
        }

        internal fun evaluateFeatureCheck(
            featureName: String?,
            spoofTrue: Set<String>,
            spoofFalse: Set<String>,
            overrideRomLevels: Boolean
        ): Boolean? {
            if (featureName == null) return null
            if (featureName in spoofTrue) return true
            if (overrideRomLevels && featureName in spoofFalse) return false
            return null
        }

        internal fun mergeAvailableFeatureNames(
            existingNames: List<String>,
            spoofTrue: Set<String>,
            spoofFalse: Set<String>,
            overrideRomLevels: Boolean
        ): List<String> {
            val result = ArrayList<String>(existingNames.size + spoofTrue.size)
            val seen = HashSet<String>(existingNames.size + spoofTrue.size)

            for (name in existingNames) {
                if (overrideRomLevels && name in spoofFalse) continue
                if (seen.add(name)) {
                    result.add(name)
                }
            }
            for (flag in spoofTrue) {
                if (seen.add(flag)) {
                    result.add(flag)
                }
            }
            return result
        }
    }

    private fun refreshConfig() {
        try {
            pref.reload()
        } catch (t: Throwable) {
            log("Failed to reload preferences: ${t.message}")
        }
        verboseLog = pref.getBoolean(PREF_ENABLE_VERBOSE_LOGS, false)
        overrideCustomROMLevels = pref.getBoolean(PREF_OVERRIDE_ROM_FEATURE_LEVELS, true)

        val defaultFeatureLevelsName = DeviceProps.defaultFeatures.map { it.displayName }.toSet()
        val selected = pref.getStringSet(PREF_SPOOF_FEATURES_LIST, defaultFeatureLevelsName)
        val (spoofTrue, spoofFalse) = resolveFeatureSets(selected, overrideCustomROMLevels)

        finalFeaturesToSpoof = spoofTrue
        featuresNotToSpoof = spoofFalse

        log("Pass TRUE for feature flags: $spoofTrue")
        if (overrideCustomROMLevels) {
            log("Pass FALSE for feature flags: $spoofFalse")
        }
    }

    /**
     * If a feature needed for google photos is needed, i.e. features in [finalFeaturesToSpoof],
     * then set result of hooked method [METHOD_HAS_SYSTEM_FEATURE] as `true`.
     * If [PREF_OVERRIDE_ROM_FEATURE_LEVELS] is enabled, and the feature is present in [featuresNotToSpoof]
     * then set result as `false`.
     * Else don't set anything.
     */
    private fun spoofFeatureEnquiryResultIfNeeded(param: XC_MethodHook.MethodHookParam?) {
        val featureName = param?.args?.firstOrNull() as? String
        val decision = evaluateFeatureCheck(
            featureName = featureName,
            spoofTrue = finalFeaturesToSpoof,
            spoofFalse = featuresNotToSpoof,
            overrideRomLevels = overrideCustomROMLevels
        )

        when (decision) {
            true -> {
                param?.setResult(true)
                if (verboseLog) log("TRUE - feature: $featureName")
            }
            false -> {
                param?.setResult(false)
                if (verboseLog) log("FALSE - feature: $featureName")
            }
            null -> {
                if (verboseLog) log("NO_CHANGE - feature: $featureName")
            }
        }
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam?) {
        try {
            pref.reload()
        } catch (t: Throwable) {
            log("Failed to reload preferences: ${t.message}")
        }

        /**
         * If user selects to never use this on any other app other than Google photos,
         * then check package name and return if necessary.
         */
        if (pref.getBoolean(PREF_STRICTLY_CHECK_GOOGLE_PHOTOS, true) &&
            lpparam?.packageName != PACKAGE_NAME_GOOGLE_PHOTOS) return

        refreshConfig()
        log("Loaded FeatureSpoofer for ${lpparam?.packageName}")

        if (!hooksInstalled.compareAndSet(false, true)) {
            return
        }

        var hookedAny = false

        /**
         * Hook hasSystemFeature(String).
         */
        try {
            XposedHelpers.findAndHookMethod(
                CLASS_APPLICATION_MANAGER,
                lpparam?.classLoader,
                METHOD_HAS_SYSTEM_FEATURE, String::class.java,
                object : XC_MethodHook() {

                    override fun beforeHookedMethod(param: MethodHookParam?) {
                        super.beforeHookedMethod(param)
                        spoofFeatureEnquiryResultIfNeeded(param)
                    }

                }
            )
            hookedAny = true
        } catch (t: Throwable) {
            log("Failed to hook hasSystemFeature(String): ${t.message}")
        }

        /**
         * Hook hasSystemFeature(String, int).
         */
        try {
            XposedHelpers.findAndHookMethod(
                CLASS_APPLICATION_MANAGER,
                lpparam?.classLoader,
                METHOD_HAS_SYSTEM_FEATURE, String::class.java, Int::class.java,
                object : XC_MethodHook() {

                    override fun beforeHookedMethod(param: MethodHookParam?) {
                        super.beforeHookedMethod(param)
                        spoofFeatureEnquiryResultIfNeeded(param)
                    }

                }
            )
            hookedAny = true
        } catch (t: Throwable) {
            log("Failed to hook hasSystemFeature(String, int): ${t.message}")
        }

        /**
         * Hook getSystemAvailableFeatures() so enumeration matches hasSystemFeature().
         */
        try {
            XposedHelpers.findAndHookMethod(
                CLASS_APPLICATION_MANAGER,
                lpparam?.classLoader,
                METHOD_GET_SYSTEM_AVAILABLE_FEATURES,
                object : XC_MethodHook() {

                    @Suppress("UNCHECKED_CAST")
                    override fun afterHookedMethod(param: MethodHookParam?) {
                        val existing = param?.result as? Array<FeatureInfo> ?: return
                        val spoofTrue = finalFeaturesToSpoof
                        val spoofFalse = featuresNotToSpoof
                        val overrideRom = overrideCustomROMLevels

                        val merged = ArrayList<FeatureInfo>(existing.size + spoofTrue.size)
                        val seenNames = HashSet<String>(existing.size + spoofTrue.size)

                        for (info in existing) {
                            val name = info.name
                            if (name != null && overrideRom && name in spoofFalse) {
                                continue
                            }
                            if (name == null || seenNames.add(name)) {
                                merged.add(info)
                            }
                        }

                        for (flag in spoofTrue) {
                            if (seenNames.add(flag)) {
                                merged.add(FeatureInfo().apply { name = flag })
                            }
                        }

                        param.result = merged.toTypedArray()
                        if (verboseLog) {
                            log("getSystemAvailableFeatures: returned ${merged.size} features")
                        }
                    }

                }
            )
            hookedAny = true
        } catch (t: Throwable) {
            log("Failed to hook getSystemAvailableFeatures(): ${t.message}")
        }

        if (!hookedAny) {
            hooksInstalled.set(false)
        }

    }
}