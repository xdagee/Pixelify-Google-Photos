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
    fun testPixel10aExists() {
        val pixel10a = DeviceProps.getDeviceProps("Pixel 10a")
        assertNotNull("Pixel 10a should exist in device list", pixel10a)
        assertEquals("Pixel 2026 mid-year", pixel10a?.featureLevelName)
        assertEquals("Pixel 10a", pixel10a?.props?.get("MODEL"))
    }

    @Test
    fun testGetFeaturesUpTo() {
        val features = DeviceProps.getFeaturesUpTo("Pixel 2017")
        // Should include Pixel 2016 and Pixel 2017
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
    fun testDefaultDeviceIsAvailable() {
        val defaultDevice = DeviceProps.getDeviceProps(DeviceProps.defaultDeviceName)
        assertNotNull("Default device ${DeviceProps.defaultDeviceName} should exist", defaultDevice)
        assertEquals("Pixel 10a", DeviceProps.defaultDeviceName)
    }

    @Test
    fun testDefaultFeaturesMatchDefaultDevice() {
        val defaultDevice = DeviceProps.getDeviceProps(DeviceProps.defaultDeviceName)
        val defaultFeaturesDisplayNames = DeviceProps.defaultFeatures.map { it.displayName }
        assertTrue(
            "Default features should include the feature level of the default device",
            defaultFeaturesDisplayNames.contains(defaultDevice?.featureLevelName)
        )
        assertTrue(defaultFeaturesDisplayNames.contains("Pixel 2026 mid-year"))
    }
}
