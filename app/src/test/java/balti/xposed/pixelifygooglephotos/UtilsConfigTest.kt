package balti.xposed.pixelifygooglephotos

import android.content.SharedPreferences
import org.junit.Assert.*
import org.junit.Test

class UtilsConfigTest {

    private class FakeSharedPreferences : SharedPreferences {
        val data = LinkedHashMap<String, Any?>()

        override fun getAll(): MutableMap<String, *> = HashMap(data)
        override fun getString(key: String?, defValue: String?): String? =
            if (data.containsKey(key)) data[key] as? String else defValue
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            if (data.containsKey(key)) (data[key] as? Set<String>)?.toMutableSet() else defValues
        override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean =
            if (data.containsKey(key)) (data[key] as? Boolean) ?: defValue else defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun edit(): SharedPreferences.Editor = FakeEditor(data)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        private class FakeEditor(private val target: MutableMap<String, Any?>) : SharedPreferences.Editor {
            private val pending = LinkedHashMap<String, Any?>()
            private var clearAll = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = values?.toSet()
            }
            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun remove(key: String?): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = null
            }
            override fun clear(): SharedPreferences.Editor = apply { clearAll = true }
            override fun commit(): Boolean {
                apply()
                return true
            }
            override fun apply() {
                if (clearAll) target.clear()
                for ((k, v) in pending) {
                    if (v == null) target.remove(k) else target[k] = v
                }
            }
        }
    }

    @Test
    fun testExportExcludesInternalKeysAndRoundTripsCleanly() {
        val utils = Utils()
        val sourcePrefs = FakeSharedPreferences()
        sourcePrefs.edit()
            .putString(Constants.PREF_DEVICE_TO_SPOOF, "Pixel XL")
            .putStringSet(Constants.PREF_SPOOF_FEATURES_LIST, mutableSetOf("Pixel 2016"))
            .putBoolean(Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS, false)
            .putBoolean(Constants.PREF_OVERRIDE_ROM_FEATURE_LEVELS, false)
            .putBoolean(Constants.PREF_ENABLE_VERBOSE_LOGS, true)
            .putBoolean(Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, false)
            .putString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, "Q 10.0")
            .putInt(Constants.PREF_LAST_VERSION, 7)
            .putString(Constants.PREF_REMOTE_DEVICE_CONFIG, "[{\"deviceName\":\"X\"}]")
            .apply()

        val exportedJson = utils.buildConfigJson(sourcePrefs)
        assertFalse(exportedJson.contains(Constants.PREF_LAST_VERSION))
        assertFalse(exportedJson.contains(Constants.PREF_REMOTE_DEVICE_CONFIG))

        val targetPrefs = FakeSharedPreferences()
        utils.applyConfigJson(exportedJson, targetPrefs)

        assertEquals("Pixel XL", targetPrefs.getString(Constants.PREF_DEVICE_TO_SPOOF, null))
        assertEquals(setOf("Pixel 2016"), targetPrefs.getStringSet(Constants.PREF_SPOOF_FEATURES_LIST, null))
        assertEquals(false, targetPrefs.getBoolean(Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS, true))
        assertEquals(false, targetPrefs.getBoolean(Constants.PREF_OVERRIDE_ROM_FEATURE_LEVELS, true))
        assertEquals(true, targetPrefs.getBoolean(Constants.PREF_ENABLE_VERBOSE_LOGS, false))
        assertEquals(false, targetPrefs.getBoolean(Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, true))
        assertEquals("Q 10.0", targetPrefs.getString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, null))
    }

    @Test
    fun testImportPartialConfigUsesSafeDefaults() {
        val utils = Utils()
        val targetPrefs = FakeSharedPreferences()
        val minimalJson = """
            {
              "PREF_DEVICE_TO_SPOOF": "Pixel 5",
              "PREF_SPOOF_FEATURES_LIST": ["Pixel 2016", "Pixel 2020"]
            }
        """.trimIndent()

        utils.applyConfigJson(minimalJson, targetPrefs)

        assertEquals("Pixel 5", targetPrefs.getString(Constants.PREF_DEVICE_TO_SPOOF, null))
        assertEquals(true, targetPrefs.getBoolean(Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS, false))
        assertEquals(true, targetPrefs.getBoolean(Constants.PREF_OVERRIDE_ROM_FEATURE_LEVELS, false))
        assertEquals(false, targetPrefs.getBoolean(Constants.PREF_ENABLE_VERBOSE_LOGS, true))
        assertEquals(false, targetPrefs.getBoolean(Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, true))
        assertNull(targetPrefs.getString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, null))
    }

    @Test
    fun testForceStopRejectsInvalidPackageName() {
        val utils = Utils()
        assertFalse(utils.runForceStopCommand("com.google.android.apps.photos; rm -rf /"))
        assertFalse(utils.runForceStopCommand(""))
    }

    @Test
    fun testImportBlankManualVersionClearsToNullAndLegacyPixel10aResolves() {
        val utils = Utils()
        val targetPrefs = FakeSharedPreferences()
        val legacyJson = """
            {
              "PREF_DEVICE_TO_SPOOF": "Pixel 10a",
              "PREF_SPOOF_ANDROID_VERSION_MANUAL": "   "
            }
        """.trimIndent()

        utils.applyConfigJson(legacyJson, targetPrefs)

        assertNull(targetPrefs.getString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, null))
        val savedDevice = targetPrefs.getString(Constants.PREF_DEVICE_TO_SPOOF, null)
        assertEquals("Pixel 10", DeviceProps.getDeviceProps(savedDevice)?.deviceName)
    }
}
