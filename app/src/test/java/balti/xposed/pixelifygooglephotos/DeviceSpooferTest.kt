package balti.xposed.pixelifygooglephotos

import org.junit.Assert.*
import org.junit.Test

class DeviceSpooferTest {

    @Test
    fun testShouldSkipPackageRespectsStrictToggle() {
        assertFalse(
            DeviceSpoofer.shouldSkipPackage(
                strictlyCheckGooglePhotos = true,
                packageName = Constants.PACKAGE_NAME_GOOGLE_PHOTOS
            )
        )
        assertTrue(
            DeviceSpoofer.shouldSkipPackage(
                strictlyCheckGooglePhotos = true,
                packageName = "com.example.other"
            )
        )
        assertTrue(
            DeviceSpoofer.shouldSkipPackage(
                strictlyCheckGooglePhotos = true,
                packageName = null
            )
        )
        assertFalse(
            DeviceSpoofer.shouldSkipPackage(
                strictlyCheckGooglePhotos = false,
                packageName = "com.example.other"
            )
        )
    }

    @Test
    fun testResolveAndroidVersionHandlesFollowManualAndBlank() {
        val pixel5 = DeviceProps.getDeviceProps("Pixel 5")
        val noneDevice = DeviceProps.getDeviceProps("None")

        assertEquals(
            "S 12.0",
            DeviceSpoofer.resolveAndroidVersion(
                followDevice = true,
                manualLabel = null,
                device = pixel5
            )?.label
        )
        assertNull(
            DeviceSpoofer.resolveAndroidVersion(
                followDevice = true,
                manualLabel = "Q 10.0",
                device = noneDevice
            )
        )
        assertEquals(
            "Q 10.0",
            DeviceSpoofer.resolveAndroidVersion(
                followDevice = false,
                manualLabel = "Q 10.0",
                device = noneDevice
            )?.label
        )
        assertNull(
            DeviceSpoofer.resolveAndroidVersion(
                followDevice = false,
                manualLabel = "",
                device = pixel5
            )
        )
        assertNull(
            DeviceSpoofer.resolveAndroidVersion(
                followDevice = false,
                manualLabel = "   ",
                device = pixel5
            )
        )
        assertNull(
            DeviceSpoofer.resolveAndroidVersion(
                followDevice = false,
                manualLabel = "Unknown 99.0",
                device = pixel5
            )
        )
    }

    @Test
    fun testBuildSystemPropertiesMapCoversDeviceAndAndroidVersion() {
        val pixel5 = DeviceProps.getDeviceProps("Pixel 5")
        val android12 = DeviceProps.getAndroidVersionFromLabel("S 12.0")

        val sysProps = DeviceSpoofer.buildSystemPropertiesMap(pixel5?.props, android12)
        assertEquals("google", sysProps["ro.product.brand"])
        assertEquals("Google", sysProps["ro.product.manufacturer"])
        assertEquals("redfin", sysProps["ro.product.device"])
        assertEquals("redfin", sysProps["ro.product.name"])
        assertEquals("Pixel 5", sysProps["ro.product.model"])
        assertEquals("Pixel 5", sysProps["ro.product.vendor.model"])
        assertEquals(pixel5?.props?.get("FINGERPRINT"), sysProps["ro.build.fingerprint"])
        assertEquals("12", sysProps["ro.build.version.release"])
        assertEquals("31", sysProps["ro.build.version.sdk"])

        val noneMap = DeviceSpoofer.buildSystemPropertiesMap(emptyMap(), null)
        assertTrue(noneMap.isEmpty())

        val versionOnlyMap = DeviceSpoofer.buildSystemPropertiesMap(emptyMap(), android12)
        assertEquals("12", versionOnlyMap["ro.build.version.release"])
        assertEquals("31", versionOnlyMap["ro.build.version.sdk"])
        assertFalse(versionOnlyMap.containsKey("ro.product.model"))
    }
}
