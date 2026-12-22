package balti.xposed.pixelifygooglephotos

import org.junit.Assert.*
import org.junit.Test

class DevicePropsTest {

    @Test
    fun testBaklavaAndroidVersionExists() {
        val baklava = DeviceProps.getAndroidVersionFromLabel("Baklava 16.0")
        assertNotNull("Baklava 16.0 should exist", baklava)
        assertEquals("16", baklava?.release)
        assertEquals(36, baklava?.sdk)
    }

    @Test
    fun testLegacyPixel10aResolvesNonDestructively() {
        val resolved = DeviceProps.getDeviceProps("Pixel 10a")
        assertNotNull("Legacy Pixel 10a preference should resolve safely", resolved)
        assertEquals("Pixel 10", resolved?.deviceName)
        assertEquals("frankel", resolved?.props?.get("DEVICE"))
        assertFalse(
            "Fabricated Pixel 10a entry should not be listed in default devices",
            DeviceProps.allDevices.any { it.props["DEVICE"] == "rango_a" }
        )
    }

    @Test
    fun testGetFeaturesUpTo() {
        val features = DeviceProps.getFeaturesUpTo("Pixel 2017")
        val displayNames = features.map { it.displayName }
        assertTrue(displayNames.contains("Pixel 2016"))
        assertTrue(displayNames.contains("Pixel 2017"))
        assertFalse(displayNames.contains("Pixel 2018"))
    }

    @Test
    fun testGetFeaturesUpToFromDeviceName() {
        val featureNames = DeviceProps.getFeaturesUpToFromDeviceName("Pixel 2")
        assertTrue(featureNames.contains("Pixel 2016"))
        assertTrue(featureNames.contains("Pixel 2017"))
        assertFalse(featureNames.contains("Pixel 2018"))
    }

    @Test
    fun testDefaultDeviceIsPixel5() {
        val defaultDevice = DeviceProps.getDeviceProps(DeviceProps.defaultDeviceName)
        assertNotNull("Default device ${DeviceProps.defaultDeviceName} should exist", defaultDevice)
        assertEquals("Pixel 5", DeviceProps.defaultDeviceName)
    }

    @Test
    fun testDefaultFeaturesMatchDefaultDevice() {
        val defaultDevice = DeviceProps.getDeviceProps(DeviceProps.defaultDeviceName)
        val defaultFeaturesDisplayNames = DeviceProps.defaultFeatures.map { it.displayName }
        assertTrue(
            "Default features should include the feature level of the default device",
            defaultFeaturesDisplayNames.contains(defaultDevice?.featureLevelName)
        )
        assertTrue(defaultFeaturesDisplayNames.contains("Pixel 2020"))
        assertFalse(defaultFeaturesDisplayNames.contains("Pixel 2021"))
    }

    @Test
    fun testLoadRemoteConfigAndDeduplication() {
        val remoteJson = """
            [
              {
                "deviceName": "Pixel 5",
                "props": {"MODEL": "Duplicate"},
                "featureLevelName": "Pixel 2020"
              },
              {
                "deviceName": "Pixel Custom Test",
                "props": {
                  "BRAND": "google",
                  "MANUFACTURER": "Google",
                  "DEVICE": "testdev",
                  "PRODUCT": "testdev",
                  "MODEL": "Pixel Custom Test",
                  "FINGERPRINT": "google/testdev/testdev:16/TEST/1:user/release-keys"
                },
                "featureLevelName": "Pixel 2025",
                "androidVersion": {
                  "label": "Baklava 16.0",
                  "release": "16",
                  "sdk": 36
                }
              }
            ]
        """.trimIndent()

        assertTrue(DeviceProps.loadRemoteConfig(remoteJson))
        val custom = DeviceProps.getDeviceProps("Pixel Custom Test")
        assertNotNull(custom)
        assertEquals("testdev", custom?.props?.get("DEVICE"))
        assertEquals(36, custom?.androidVersion?.sdk)

        // Default Pixel 5 must not be overwritten or duplicated
        val pixel5Entries = DeviceProps.allDevices.filter { it.deviceName == "Pixel 5" }
        assertEquals(1, pixel5Entries.size)
        assertEquals("Pixel 5", pixel5Entries.first().props["MODEL"])

        // Invalid JSON must fail without wiping previously loaded remote devices
        assertFalse(DeviceProps.loadRemoteConfig("{invalid"))
        assertNotNull(DeviceProps.getDeviceProps("Pixel Custom Test"))

        // Clean up remote devices
        assertTrue(DeviceProps.loadRemoteConfig("[]"))
        assertNull(DeviceProps.getDeviceProps("Pixel Custom Test"))
    }

    @Test
    fun testAllBuiltInDeviceProfilesAreWellFormed() {
        val requiredKeys = setOf("BRAND", "MANUFACTURER", "DEVICE", "PRODUCT", "MODEL", "FINGERPRINT")
        val validFeatureLevels = DeviceProps.allFeatures.map { it.displayName }.toSet()
        val fingerprintRegex = Regex("^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+:[^:]+:user/release-keys$")

        val nonNoneDevices = DeviceProps.allDevices.filter { it.deviceName != "None" }
        assertTrue("Expected built-in Pixel profiles", nonNoneDevices.size >= 20)

        nonNoneDevices.forEach { entry ->
            assertTrue("Missing props for ${entry.deviceName}", entry.props.keys.containsAll(requiredKeys))
            assertTrue(
                "Invalid feature level ${entry.featureLevelName} for ${entry.deviceName}",
                entry.featureLevelName in validFeatureLevels
            )
            assertNotNull("Missing Android version for ${entry.deviceName}", entry.androidVersion)
            val fp = entry.props["FINGERPRINT"] ?: ""
            assertTrue("Malformed fingerprint '$fp' for ${entry.deviceName}", fingerprintRegex.matches(fp))
        }
    }
}
