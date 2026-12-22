package balti.xposed.pixelifygooglephotos

import org.json.JSONArray
import org.json.JSONObject

/**
 * Build values taken from:
 * Pixel 6:
 * https://github.com/DotOS/android_frameworks_base/blob/dot12/core/java/com/android/internal/util/custom/PixelPropsUtils.java
 * Pixel 2:
 * https://gist.github.com/markstachowski/4069f15c5c989827b9e64c0aec045434
 * Pixel 5a:
 * https://github.com/LineageOS/android_device_google_barbet/blob/lineage-18.1/lineage_barbet.mk
 * All other pixels:
 * https://github.com/orgs/Pixel-Props/repositories
 * Also from
 * https://github.com/DotOS/android_frameworks_base/commit/3f7ea7d070017ed1f38035333f084865865698b2
 *
 * Features taken from:
 * https://t.me/PixelProps
 * https://github.com/DotOS/android_vendor_dot/blob/dot12/prebuilt/common/etc/pixel_2016_exclusive.xml
 * https://github.com/ayush5harma/PixelFeatureDrops/tree/master/system/etc/sysconfig
 * 
 * Updated January 2026 with Pixel 6a through Pixel 9 series devices.
 */
object DeviceProps {

    /**
     * Class to store different feature flags for different pixels.
     * @param displayName String to show to user to customize flag selection. Example "Pixel 2020"
     * Also note that these display names are what is actually stored in shared preferences.
     * The actual feature flags are then derived from the display names.
     * @param featureFlags List of actual features spoofed to Google Photos for that particular [displayName].
     * Example, for [displayName] = "Pixel 2020", [featureFlags] = listOf("com.google.android.feature.PIXEL_2020_EXPERIENCE")
     */
    class Features(
        val displayName: String,
        val featureFlags: List<String>,
    ){
        constructor(displayName: String, vararg featureFlags: String) : this(
            displayName,
            featureFlags.toList()
        )

        constructor(displayName: String, singleFeature: String) : this(
            displayName,
            listOf(singleFeature)
        )
    }

    /**
     * List of all possible feature flags.
     * CHRONOLOGY IS IMPORTANT. Elements are arranged in accordance of device release date.
     */
    val allFeatures = listOf(

        Features("Pixel 2016", // Pixel XL
            "com.google.android.apps.photos.NEXUS_PRELOAD",
            "com.google.android.apps.photos.nexus_preload",
            "com.google.android.feature.PIXEL_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_PRELOAD",
            "com.google.android.apps.photos.PIXEL_2016_PRELOAD",
        ),

        Features("Pixel 2017", // Pixel 2
            "com.google.android.feature.PIXEL_2017_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2017_PRELOAD"
        ),

        Features("Pixel 2018", // Pixel 3 XL
            "com.google.android.feature.PIXEL_2018_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2018_PRELOAD"
        ),

        Features("Pixel 2019 mid-year", // Pixel 3a XL
            "com.google.android.feature.PIXEL_2019_MIDYEAR_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2019_MIDYEAR_PRELOAD",
        ),

        Features("Pixel 2019", // Pixel 4 XL
            "com.google.android.feature.PIXEL_2019_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2019_PRELOAD",
        ),

        Features("Pixel 2020 mid-year", // Pixel 4a
            "com.google.android.feature.PIXEL_2020_MIDYEAR_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2020_MIDYEAR_PRELOAD",
        ),

        Features("Pixel 2020", // Pixel 5
            "com.google.android.feature.PIXEL_2020_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2020_PRELOAD",
        ),

        Features("Pixel 2021 mid-year", // Pixel 5a
            "com.google.android.feature.PIXEL_2021_MIDYEAR_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2021_MIDYEAR_PRELOAD",
        ),

        Features("Pixel 2021", // Pixel 6 / 6 Pro
            "com.google.android.feature.PIXEL_2021_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2021_PRELOAD",
        ),

        Features("Pixel 2022 mid-year", // Pixel 6a
            "com.google.android.feature.PIXEL_2022_MIDYEAR_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2022_MIDYEAR_PRELOAD",
        ),

        Features("Pixel 2022", // Pixel 7 / 7 Pro
            "com.google.android.feature.PIXEL_2022_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2022_PRELOAD",
        ),

        Features("Pixel 2023 mid-year", // Pixel 7a / Pixel Fold / Pixel Tablet
            "com.google.android.feature.PIXEL_2023_MIDYEAR_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2023_MIDYEAR_PRELOAD",
        ),

        Features("Pixel 2023", // Pixel 8 / 8 Pro
            "com.google.android.feature.PIXEL_2023_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2023_PRELOAD",
        ),

        Features("Pixel 2024 mid-year", // Pixel 8a
            "com.google.android.feature.PIXEL_2024_MIDYEAR_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2024_MIDYEAR_PRELOAD",
        ),

        Features("Pixel 2024", // Pixel 9 / 9 Pro / 9 Pro XL / 9 Pro Fold
            "com.google.android.feature.PIXEL_2024_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2024_PRELOAD",
        ),

        Features("Pixel 2025", // Pixel 10 / 10 Pro / 10 Pro XL / 10 Pro Fold
            "com.google.android.feature.PIXEL_2025_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2025_PRELOAD",
        ),

        Features("Pixel 2026 mid-year", // Pixel 10a
            "com.google.android.feature.PIXEL_2026_MIDYEAR_EXPERIENCE",
            "com.google.android.apps.photos.PIXEL_2026_MIDYEAR_PRELOAD",
        ),
    )

    /**
     * Example if [featureLevel] = "Pixel 2020", return will have
     * list of all elements from [allFeatures] from "Pixel 2016" i.e. index = 0,
     * to "Pixel 2020" i.e index = 6, both inclusive.
     */
    fun getFeaturesUpTo(featureLevel: String?): List<Features> {
        val allFeatureDisplayNames = allFeatures.map { it.displayName }
        val levelIndex = if (featureLevel != null) allFeatureDisplayNames.indexOf(featureLevel) else -1
        return if (levelIndex == -1) listOf()
        else {
            allFeatures.withIndex().filter { it.index <= levelIndex }.map { it.value }
        }
    }

    /**
     * Class storing android version information to be faked.
     *
     * @param label Just a string to show the user. Not spoofed.
     * @param release Corresponds to `ro.build.version.release`. Example values: "12", "11", "8.1.0" etc.
     * @param sdk Corresponds to `ro.build.version.sdk`.
     */
    data class AndroidVersion(
        val label: String,
        val release: String,
        val sdk: Int,
    ){
        fun getAsMap() = hashMapOf(
            Pair("RELEASE", release),
            Pair("SDK_INT", sdk),
            Pair("SDK", sdk.toString()),
        )
    }

    /**
     * List of all major android versions.
     * Pixel 1 series launched with nougat, so that is the lowest version.
     */
    val allAndroidVersions = listOf(
        AndroidVersion("Nougat 7.1.2", "7.1.2", 25),
        AndroidVersion("Oreo 8.1.0", "8.1.0", 27),
        AndroidVersion("Pie 9.0", "9", 28),
        AndroidVersion("Q 10.0", "10", 29),
        AndroidVersion("R 11.0", "11", 30),
        AndroidVersion("S 12.0", "12", 31),
        AndroidVersion("S_V2 12L", "12", 32),
        AndroidVersion("Tiramisu 13.0", "13", 33),
        AndroidVersion("UpsideDownCake 14.0", "14", 34),
        AndroidVersion("VanillaIceCream 15.0", "15", 35),
        AndroidVersion("Baklava 16.0", "16", 36),
    )

    /**
     * Get instance of [AndroidVersion] from specified [label].
     * Send null if no such label.
     */
    fun getAndroidVersionFromLabel(label: String) = allAndroidVersions.find { it.label == label }

    /**
     * Class to contain device names and their respective build properties.
     * @param deviceName Actual device names, example "Pixel 4a".
     * @param props Contains the device properties to spoof.
     * @param featureLevelName Points to the features expected to be spoofed from [allFeatures],
     * from "Pixel 2016" up to this level.
     */
    data class DeviceEntries(
        val deviceName: String,
        val props: HashMap<String, String>,
        val featureLevelName: String,
        val androidVersion: AndroidVersion?,
    )

    /**
     * List of all devices and their build props and their required feature levels.
     */
    private val defaultDevices = listOf(

        DeviceEntries("None", hashMapOf(), "None", null),

        // ========== Pixel 1 Series (2016) ==========
        DeviceEntries(
            "Pixel XL", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "marlin"),
                Pair("PRODUCT", "marlin"),
                Pair("MODEL", "Pixel XL"),
                Pair("FINGERPRINT", "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys"),
            ),
            "Pixel 2016",
            getAndroidVersionFromLabel("Q 10.0"),
        ),

        // ========== Pixel 2 Series (2017) ==========
        DeviceEntries(
            "Pixel 2", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "walleye"),
                Pair("PRODUCT", "walleye"),
                Pair("MODEL", "Pixel 2"),
                Pair("FINGERPRINT", "google/walleye/walleye:8.1.0/OPM1.171019.021/4565141:user/release-keys"),
            ),
            "Pixel 2017",
            getAndroidVersionFromLabel("Oreo 8.1.0"),
        ),

        // ========== Pixel 3 Series (2018) ==========
        DeviceEntries(
            "Pixel 3 XL", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "crosshatch"),
                Pair("PRODUCT", "crosshatch"),
                Pair("MODEL", "Pixel 3 XL"),
                Pair("FINGERPRINT", "google/crosshatch/crosshatch:11/RQ3A.211001.001/7641976:user/release-keys"),
            ),
            "Pixel 2018",
            getAndroidVersionFromLabel("R 11.0"),
        ),

        // ========== Pixel 3a Series (2019 mid-year) ==========
        DeviceEntries(
            "Pixel 3a XL", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "bonito"),
                Pair("PRODUCT", "bonito"),
                Pair("MODEL", "Pixel 3a XL"),
                Pair("FINGERPRINT", "google/bonito/bonito:11/RQ3A.211001.001/7641976:user/release-keys"),
            ),
            "Pixel 2019 mid-year",
            getAndroidVersionFromLabel("R 11.0"),
        ),

        // ========== Pixel 4 Series (2019) ==========
        DeviceEntries(
            "Pixel 4 XL", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "coral"),
                Pair("PRODUCT", "coral"),
                Pair("MODEL", "Pixel 4 XL"),
                Pair("FINGERPRINT", "google/coral/coral:12/SP1A.211105.002/7743617:user/release-keys"),
            ),
            "Pixel 2019",
            getAndroidVersionFromLabel("S 12.0"),
        ),

        // ========== Pixel 4a (2020 mid-year) ==========
        DeviceEntries(
            "Pixel 4a", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "sunfish"),
                Pair("PRODUCT", "sunfish"),
                Pair("MODEL", "Pixel 4a"),
                Pair("FINGERPRINT", "google/sunfish/sunfish:11/RQ3A.211001.001/7641976:user/release-keys"),
            ),
            "Pixel 2020 mid-year",
            getAndroidVersionFromLabel("R 11.0"),
        ),

        // ========== Pixel 5 (2020) ==========
        DeviceEntries(
            "Pixel 5", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "redfin"),
                Pair("PRODUCT", "redfin"),
                Pair("MODEL", "Pixel 5"),
                Pair("FINGERPRINT", "google/redfin/redfin:12/SP1A.211105.003/7757856:user/release-keys"),
            ),
            "Pixel 2020",
            getAndroidVersionFromLabel("S 12.0"),
        ),

        // ========== Pixel 5a (2021 mid-year) ==========
        DeviceEntries(
            "Pixel 5a", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "barbet"),
                Pair("PRODUCT", "barbet"),
                Pair("MODEL", "Pixel 5a"),
                Pair("FINGERPRINT", "google/barbet/barbet:11/RD2A.211001.002/7644766:user/release-keys"),
            ),
            "Pixel 2021 mid-year",
            getAndroidVersionFromLabel("R 11.0"),
        ),

        // ========== Pixel 6 Series (2021) ==========
        DeviceEntries(
            "Pixel 6", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "oriole"),
                Pair("PRODUCT", "oriole"),
                Pair("MODEL", "Pixel 6"),
                Pair("FINGERPRINT", "google/oriole/oriole:14/AP2A.240805.005/12025142:user/release-keys"),
            ),
            "Pixel 2021",
            getAndroidVersionFromLabel("UpsideDownCake 14.0"),
        ),

        DeviceEntries(
            "Pixel 6 Pro", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "raven"),
                Pair("PRODUCT", "raven"),
                Pair("MODEL", "Pixel 6 Pro"),
                Pair("FINGERPRINT", "google/raven/raven:14/AP2A.240805.005/12025142:user/release-keys"),
            ),
            "Pixel 2021",
            getAndroidVersionFromLabel("UpsideDownCake 14.0"),
        ),

        // ========== Pixel 6a (2022 mid-year) ==========
        DeviceEntries(
            "Pixel 6a", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "bluejay"),
                Pair("PRODUCT", "bluejay"),
                Pair("MODEL", "Pixel 6a"),
                Pair("FINGERPRINT", "google/bluejay/bluejay:14/AP2A.240805.005/12025142:user/release-keys"),
            ),
            "Pixel 2022 mid-year",
            getAndroidVersionFromLabel("UpsideDownCake 14.0"),
        ),

        // ========== Pixel 7 Series (2022) ==========
        DeviceEntries(
            "Pixel 7", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "panther"),
                Pair("PRODUCT", "panther"),
                Pair("MODEL", "Pixel 7"),
                Pair("FINGERPRINT", "google/panther/panther:14/AP2A.240805.005/12025142:user/release-keys"),
            ),
            "Pixel 2022",
            getAndroidVersionFromLabel("UpsideDownCake 14.0"),
        ),

        DeviceEntries(
            "Pixel 7 Pro", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "cheetah"),
                Pair("PRODUCT", "cheetah"),
                Pair("MODEL", "Pixel 7 Pro"),
                Pair("FINGERPRINT", "google/cheetah/cheetah:14/AP2A.240805.005/12025142:user/release-keys"),
            ),
            "Pixel 2022",
            getAndroidVersionFromLabel("UpsideDownCake 14.0"),
        ),

        // ========== Pixel 7a / Fold / Tablet (2023 mid-year) ==========
        DeviceEntries(
            "Pixel 7a", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "lynx"),
                Pair("PRODUCT", "lynx"),
                Pair("MODEL", "Pixel 7a"),
                Pair("FINGERPRINT", "google/lynx/lynx:14/AP2A.240805.005/12025142:user/release-keys"),
            ),
            "Pixel 2023 mid-year",
            getAndroidVersionFromLabel("UpsideDownCake 14.0"),
        ),

        DeviceEntries(
            "Pixel Fold", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "felix"),
                Pair("PRODUCT", "felix"),
                Pair("MODEL", "Pixel Fold"),
                Pair("FINGERPRINT", "google/felix/felix:14/AP2A.240805.005/12025142:user/release-keys"),
            ),
            "Pixel 2023 mid-year",
            getAndroidVersionFromLabel("UpsideDownCake 14.0"),
        ),

        DeviceEntries(
            "Pixel Tablet", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "tangorpro"),
                Pair("PRODUCT", "tangorpro"),
                Pair("MODEL", "Pixel Tablet"),
                Pair("FINGERPRINT", "google/tangorpro/tangorpro:14/AP2A.240805.005/12025142:user/release-keys"),
            ),
            "Pixel 2023 mid-year",
            getAndroidVersionFromLabel("UpsideDownCake 14.0"),
        ),

        // ========== Pixel 8 Series (2023) ==========
        DeviceEntries(
            "Pixel 8", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "shiba"),
                Pair("PRODUCT", "shiba"),
                Pair("MODEL", "Pixel 8"),
                Pair("FINGERPRINT", "google/shiba/shiba:15/AP3A.241105.008/12485168:user/release-keys"),
            ),
            "Pixel 2023",
            getAndroidVersionFromLabel("VanillaIceCream 15.0"),
        ),

        DeviceEntries(
            "Pixel 8 Pro", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "husky"),
                Pair("PRODUCT", "husky"),
                Pair("MODEL", "Pixel 8 Pro"),
                Pair("FINGERPRINT", "google/husky/husky:15/AP3A.241105.008/12485168:user/release-keys"),
            ),
            "Pixel 2023",
            getAndroidVersionFromLabel("VanillaIceCream 15.0"),
        ),

        // ========== Pixel 8a (2024 mid-year) ==========
        DeviceEntries(
            "Pixel 8a", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "akita"),
                Pair("PRODUCT", "akita"),
                Pair("MODEL", "Pixel 8a"),
                Pair("FINGERPRINT", "google/akita/akita:15/AP3A.241105.008/12485168:user/release-keys"),
            ),
            "Pixel 2024 mid-year",
            getAndroidVersionFromLabel("VanillaIceCream 15.0"),
        ),

        // ========== Pixel 9 Series (2024) ==========
        DeviceEntries(
            "Pixel 9", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "tokay"),
                Pair("PRODUCT", "tokay"),
                Pair("MODEL", "Pixel 9"),
                Pair("FINGERPRINT", "google/tokay/tokay:15/AP3A.241105.008/12485168:user/release-keys"),
            ),
            "Pixel 2024",
            getAndroidVersionFromLabel("VanillaIceCream 15.0"),
        ),

        DeviceEntries(
            "Pixel 9 Pro", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "caiman"),
                Pair("PRODUCT", "caiman"),
                Pair("MODEL", "Pixel 9 Pro"),
                Pair("FINGERPRINT", "google/caiman/caiman:15/AP3A.241105.008/12485168:user/release-keys"),
            ),
            "Pixel 2024",
            getAndroidVersionFromLabel("VanillaIceCream 15.0"),
        ),

        DeviceEntries(
            "Pixel 9 Pro XL", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "komodo"),
                Pair("PRODUCT", "komodo"),
                Pair("MODEL", "Pixel 9 Pro XL"),
                Pair("FINGERPRINT", "google/komodo/komodo:15/AP3A.241105.008/12485168:user/release-keys"),
            ),
            "Pixel 2024",
            getAndroidVersionFromLabel("VanillaIceCream 15.0"),
        ),

        DeviceEntries(
            "Pixel 9 Pro Fold", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "comet"),
                Pair("PRODUCT", "comet"),
                Pair("MODEL", "Pixel 9 Pro Fold"),
                Pair("FINGERPRINT", "google/comet/comet:15/AP3A.241105.008/12485168:user/release-keys"),
            ),
            "Pixel 2024",
            getAndroidVersionFromLabel("VanillaIceCream 15.0"),
        ),

        // ========== Pixel 10 Series (2025) ==========
        DeviceEntries(
            "Pixel 10", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "frankel"),
                Pair("PRODUCT", "frankel"),
                Pair("MODEL", "Pixel 10"),
                Pair("FINGERPRINT", "google/frankel/frankel:16/BP4A.260105.004/14587043:user/release-keys"),
            ),
            "Pixel 2025",
            getAndroidVersionFromLabel("Baklava 16.0"),
        ),

        DeviceEntries(
            "Pixel 10 Pro", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "blazer"),
                Pair("PRODUCT", "blazer"),
                Pair("MODEL", "Pixel 10 Pro"),
                Pair("FINGERPRINT", "google/blazer/blazer:16/BP4A.260105.004/14587043:user/release-keys"),
            ),
            "Pixel 2025",
            getAndroidVersionFromLabel("Baklava 16.0"),
        ),

        DeviceEntries(
            "Pixel 10 Pro XL", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "mustang"),
                Pair("PRODUCT", "mustang"),
                Pair("MODEL", "Pixel 10 Pro XL"),
                Pair("FINGERPRINT", "google/mustang/mustang:16/BP4A.260105.004/14587043:user/release-keys"),
            ),
            "Pixel 2025",
            getAndroidVersionFromLabel("Baklava 16.0"),
        ),

        DeviceEntries(
            "Pixel 10 Pro Fold", hashMapOf(
                Pair("BRAND", "google"),
                Pair("MANUFACTURER", "Google"),
                Pair("DEVICE", "rango"),
                Pair("PRODUCT", "rango"),
                Pair("MODEL", "Pixel 10 Pro Fold"),
                Pair("FINGERPRINT", "google/rango/rango:16/BP4A.260105.004/14587043:user/release-keys"),
            ),
            "Pixel 2025",
            getAndroidVersionFromLabel("Baklava 16.0"),
        ),
    )

    @Volatile
    private var remoteDevices = listOf<DeviceEntries>()

    private val defaultDeviceNames: Set<String> = defaultDevices.map { it.deviceName }.toSet()

    /**
     * Legacy device name aliases for non-destructive migration of removed/unverified entries.
     */
    private val legacyDeviceAliases = mapOf(
        "Pixel 10a" to "Pixel 10"
    )

    /**
     * Combined list of default and remote devices, avoiding duplicate device names.
     */
    val allDevices: List<DeviceEntries>
        get() = defaultDevices + remoteDevices.filter { it.deviceName !in defaultDeviceNames }

    /**
     * Parse and load remote configuration from JSON string.
     * Returns true if parsing succeeded, false otherwise.
     */
    fun loadRemoteConfig(jsonString: String): Boolean {
        return try {
            val jsonArray = JSONArray(jsonString)
            val newDevices = ArrayList<DeviceEntries>()
            val seenNames = HashSet<String>(defaultDeviceNames)

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val deviceName = obj.getString("deviceName").trim()
                if (deviceName.isBlank() || !seenNames.add(deviceName)) continue
                val props = HashMap<String, String>()
                val propsJson = obj.getJSONObject("props")
                propsJson.keys().forEach { key ->
                    val value = propsJson.optString(key, "")
                    if (key.isNotBlank() && value.isNotBlank()) {
                        props[key] = value
                    }
                }
                val featureLevelName = obj.getString("featureLevelName").trim()
                if (featureLevelName.isBlank()) continue

                val androidVersionJson = obj.optJSONObject("androidVersion")
                val androidVersion = if (androidVersionJson != null) {
                    AndroidVersion(
                        androidVersionJson.getString("label"),
                        androidVersionJson.getString("release"),
                        androidVersionJson.getInt("sdk")
                    )
                } else null

                newDevices.add(DeviceEntries(deviceName, props, featureLevelName, androidVersion))
            }
            remoteDevices = newDevices
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Resolve a legacy device name to a supported profile if needed.
     */
    fun resolveDeviceName(deviceName: String?): String? {
        if (deviceName == null) return null
        val devices = allDevices
        if (devices.any { it.deviceName == deviceName }) return deviceName
        return legacyDeviceAliases[deviceName] ?: deviceName
    }

    /**
     * Get instance of [DeviceEntries] from a supplied [deviceName].
     */
    fun getDeviceProps(deviceName: String?): DeviceEntries? {
        val resolvedName = resolveDeviceName(deviceName) ?: return null
        return allDevices.find { it.deviceName == resolvedName }
    }

    /**
     * Call [getFeaturesUpTo] using a device name rather than feature level.
     * Used in spinner in main activity.
     */
    fun getFeaturesUpToFromDeviceName(deviceName: String?): Set<String>{
        return getDeviceProps(deviceName)?.let {
            getFeaturesUpTo(it.featureLevelName).map { feature -> feature.displayName }.toSet()
        }?: setOf()
    }

    /**
     * Default name of device to spoof.
     * Pixel 5 is the last Pixel supporting unlimited Storage Saver backup in Google Photos.
     */
    val defaultDeviceName = "Pixel 5"

    /**
     * Default feature level to spoof up to. Corresponds to what is expected for the device in [defaultDeviceName].
     */
    val defaultFeatures = getFeaturesUpTo("Pixel 2020")

}