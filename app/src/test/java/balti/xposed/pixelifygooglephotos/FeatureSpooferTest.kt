package balti.xposed.pixelifygooglephotos

import org.junit.Assert.*
import org.junit.Test

class FeatureSpooferTest {

    @Test
    fun testDefaultFeatureSetsIncludeUpToPixel2020AndExcludeHigher() {
        val (spoofTrue, spoofFalse) = FeatureSpoofer.resolveFeatureSets(
            selectedDisplayNames = null,
            overrideRomLevels = true
        )

        assertTrue(spoofTrue.contains("com.google.android.feature.PIXEL_2020_EXPERIENCE"))
        assertTrue(spoofTrue.contains("com.google.android.apps.photos.PIXEL_2016_PRELOAD"))
        assertFalse(spoofTrue.contains("com.google.android.feature.PIXEL_2021_EXPERIENCE"))

        assertTrue(spoofFalse.contains("com.google.android.feature.PIXEL_2021_EXPERIENCE"))
        assertFalse(spoofFalse.contains("com.google.android.feature.PIXEL_2020_EXPERIENCE"))
    }

    @Test
    fun testEmptySelectionDisablesAllPixelFlagsWhenOverrideEnabled() {
        val (spoofTrue, spoofFalse) = FeatureSpoofer.resolveFeatureSets(
            selectedDisplayNames = emptySet(),
            overrideRomLevels = true
        )

        assertTrue(spoofTrue.isEmpty())
        assertTrue(spoofFalse.contains("com.google.android.feature.PIXEL_2020_EXPERIENCE"))
    }

    @Test
    fun testEvaluateFeatureCheckRespectsOverrideAndIgnoresNonPixelFeatures() {
        val (spoofTrue, spoofFalse) = FeatureSpoofer.resolveFeatureSets(
            selectedDisplayNames = setOf("Pixel 2016", "Pixel 2020"),
            overrideRomLevels = true
        )

        assertEquals(
            true,
            FeatureSpoofer.evaluateFeatureCheck(
                "com.google.android.feature.PIXEL_2020_EXPERIENCE",
                spoofTrue,
                spoofFalse,
                overrideRomLevels = true
            )
        )
        assertEquals(
            false,
            FeatureSpoofer.evaluateFeatureCheck(
                "com.google.android.feature.PIXEL_2024_EXPERIENCE",
                spoofTrue,
                spoofFalse,
                overrideRomLevels = true
            )
        )
        assertNull(
            FeatureSpoofer.evaluateFeatureCheck(
                "com.google.android.feature.PIXEL_2024_EXPERIENCE",
                spoofTrue,
                spoofFalse,
                overrideRomLevels = false
            )
        )
        assertNull(
            FeatureSpoofer.evaluateFeatureCheck(
                "android.hardware.camera",
                spoofTrue,
                spoofFalse,
                overrideRomLevels = true
            )
        )
        assertNull(
            FeatureSpoofer.evaluateFeatureCheck(
                null,
                spoofTrue,
                spoofFalse,
                overrideRomLevels = true
            )
        )
    }

    @Test
    fun testMergeAvailableFeatureNamesAddsSpoofedAndFiltersExcluded() {
        val (spoofTrue, spoofFalse) = FeatureSpoofer.resolveFeatureSets(
            selectedDisplayNames = setOf("Pixel 2016", "Pixel 2020"),
            overrideRomLevels = true
        )

        val romFeatures = listOf(
            "android.hardware.camera",
            "com.google.android.feature.PIXEL_EXPERIENCE",
            "com.google.android.feature.PIXEL_2024_EXPERIENCE"
        )

        val mergedOverrideOn = FeatureSpoofer.mergeAvailableFeatureNames(
            existingNames = romFeatures,
            spoofTrue = spoofTrue,
            spoofFalse = spoofFalse,
            overrideRomLevels = true
        )
        assertTrue(mergedOverrideOn.contains("android.hardware.camera"))
        assertTrue(mergedOverrideOn.contains("com.google.android.feature.PIXEL_2020_EXPERIENCE"))
        assertFalse(mergedOverrideOn.contains("com.google.android.feature.PIXEL_2024_EXPERIENCE"))
        assertEquals(1, mergedOverrideOn.count { it == "com.google.android.feature.PIXEL_EXPERIENCE" })

        val mergedOverrideOff = FeatureSpoofer.mergeAvailableFeatureNames(
            existingNames = romFeatures,
            spoofTrue = spoofTrue,
            spoofFalse = spoofFalse,
            overrideRomLevels = false
        )
        assertTrue(mergedOverrideOff.contains("com.google.android.feature.PIXEL_2024_EXPERIENCE"))
        assertTrue(mergedOverrideOff.contains("com.google.android.feature.PIXEL_2020_EXPERIENCE"))
    }
}
