package balti.xposed.pixelifygooglephotos

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import balti.xposed.pixelifygooglephotos.Constants.PREF_DEVICE_TO_SPOOF
import balti.xposed.pixelifygooglephotos.Constants.PREF_ENABLE_VERBOSE_LOGS
import balti.xposed.pixelifygooglephotos.Constants.PREF_LAST_VERSION
import balti.xposed.pixelifygooglephotos.Constants.PREF_OVERRIDE_ROM_FEATURE_LEVELS
import balti.xposed.pixelifygooglephotos.Constants.PREF_REMOTE_DEVICE_CONFIG
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_FEATURES_LIST
import balti.xposed.pixelifygooglephotos.Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL


/**
 * Utilities class for various functions.
 */
class Utils {

    companion object {
        private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z0-9._]+$")
    }

    /**
     * Run root force-stop command. Safe to call from a background thread (Dispatchers.IO).
     */
    fun runForceStopCommand(packageName: String): Boolean {
        if (!PACKAGE_NAME_REGEX.matches(packageName)) return false
        return try {
            val process = ProcessBuilder("su", "-c", "am force-stop $packageName")
                .redirectErrorStream(true)
                .start()
            process.waitFor() == 0
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Open app settings fallback when root force-stop fails.
     */
    fun openAppDetailsSettings(packageName: String, context: Context) {
        Toast.makeText(context, R.string.failed_to_stop_package, Toast.LENGTH_SHORT).show()
        val intent = Intent().apply {
            action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            data = Uri.fromParts("package", packageName, null)
        }
        context.startActivity(intent)
    }

    /**
     * Used to force close an app.
     * Prefer calling [runForceStopCommand] on a background thread from UI callers.
     */
    fun forceStopPackage(packageName: String, context: Context) {
        Toast.makeText(context, R.string.killing_please_wait, Toast.LENGTH_SHORT).show()
        val success = runForceStopCommand(packageName)
        if (!success) {
            openAppDetailsSettings(packageName, context)
        }
    }

    /**
     * Launch an app.
     */
    fun openApplication(packageName: String, context: Context){
        try {
            val pm = context.packageManager
            val launchIntent = pm.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                context.startActivity(launchIntent)
            }
        }
        catch (e: Exception){
            Toast.makeText(context, R.string.failed_to_launch_package, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Write all keys of shared preference in a file as a JSON string.
     *
     * @param context Activity context
     * @param uri Uri of file to write to.
     * Using uri as it can be used to write a file in internal cache directory,
     * as well as an external location opened using [Intent.ACTION_CREATE_DOCUMENT].
     * @param pref SharedPreference instance.
     */
    fun buildConfigJson(pref: SharedPreferences?): String {
        val fieldsNotToCopy = setOf(
            PREF_LAST_VERSION,
            PREF_SPOOF_FEATURES_LIST,
            PREF_REMOTE_DEVICE_CONFIG
        )

        val jsonObject = JSONObject()
        pref?.all?.let { allPrefs ->
            for (key in allPrefs.keys) {
                if (key !in fieldsNotToCopy) jsonObject.put(key, allPrefs[key])
            }
        }

        pref?.getStringSet(PREF_SPOOF_FEATURES_LIST, setOf())?.let {
            jsonObject.put(PREF_SPOOF_FEATURES_LIST, JSONArray(it.toTypedArray()))
        }

        return jsonObject.toString(4)
    }

    fun writeConfigFile(context: Context, uri: Uri, pref: SharedPreferences?) {
        val outputStream = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("Unable to open output stream for $uri")

        BufferedWriter(OutputStreamWriter(outputStream)).use { writer ->
            writer.write(buildConfigJson(pref))
        }
    }

    fun applyConfigJson(jsonString: String, pref: SharedPreferences?) {
        val jsonObject = JSONObject(jsonString)

        fun convertJsonArrayToList(jsonArray: JSONArray): List<String> {
            val list = ArrayList<String>()
            for (i in 0 until jsonArray.length()) {
                list.add(jsonArray[i].toString())
            }
            return list
        }

        pref?.edit()?.apply {
            PREF_SPOOF_FEATURES_LIST.let { key ->
                jsonObject.optJSONArray(key)?.let {
                    putStringSet(key, convertJsonArrayToList(it).toSet())
                }
            }

            PREF_DEVICE_TO_SPOOF.let { key ->
                if (jsonObject.has(key) && !jsonObject.isNull(key)) {
                    val value = jsonObject.optString(key, "")
                    if (value.isNotBlank()) {
                        putString(key, value)
                    }
                }
            }

            PREF_STRICTLY_CHECK_GOOGLE_PHOTOS.let { key ->
                putBoolean(key, jsonObject.optBoolean(key, true))
            }

            PREF_OVERRIDE_ROM_FEATURE_LEVELS.let { key ->
                putBoolean(key, jsonObject.optBoolean(key, true))
            }

            /** Advanced options */

            PREF_ENABLE_VERBOSE_LOGS.let { key ->
                putBoolean(key, jsonObject.optBoolean(key, false))
            }

            PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE.let { key ->
                putBoolean(key, jsonObject.optBoolean(key, false))
            }

            PREF_SPOOF_ANDROID_VERSION_MANUAL.let { key ->
                val manualVersion = if (jsonObject.has(key) && !jsonObject.isNull(key)) {
                    jsonObject.optString(key, "").takeIf { it.isNotBlank() }
                } else {
                    null
                }
                putString(key, manualVersion)
            }

            apply()
        }
    }

    /**
     * Read an exported JSON file and stores entries in shared preference.
     *
     * @param context Activity context
     * @param uri Uri of file to read from.
     * @param pref SharedPreference instance.
     */
    fun readConfigFile(context: Context, uri: Uri, pref: SharedPreferences?) {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open input stream for $uri")

        val jsonString = inputStream.use { input ->
            ByteArrayOutputStream().use { output ->
                input.copyTo(output)
                output.toString()
            }
        }
        applyConfigJson(jsonString, pref)
    }

    /**
     * Fetch device config from GitHub, cache it locally, and persist to XSharedPreferences
     * so hooked processes can resolve remotely defined devices.
     */
    fun fetchDeviceConfig(context: Context, pref: SharedPreferences? = null) {
        val configUrl = "https://raw.githubusercontent.com/BaltiApps/Pixelify-Google-Photos/main/device_config.json"
        val cacheFile = File(context.filesDir, "device_config.json")

        // Load cached config first if exists
        val cachedJson = pref?.getString(PREF_REMOTE_DEVICE_CONFIG, null)?.takeIf { it.isNotBlank() }
            ?: if (cacheFile.exists()) cacheFile.readText() else null
        if (cachedJson != null) {
            DeviceProps.loadRemoteConfig(cachedJson)
        }

        // Fetch new config in background (should be called from coroutine)
        var connection: HttpURLConnection? = null
        try {
            val url = URL(configUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
            }

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                if (jsonString.length <= 262_144 && DeviceProps.loadRemoteConfig(jsonString)) {
                    cacheFile.writeText(jsonString)
                    pref?.edit()?.putString(PREF_REMOTE_DEVICE_CONFIG, jsonString)?.apply()
                }
            }
        } catch (e: Exception) {
            // Ignore network errors, keep using cache or defaults
        } finally {
            connection?.disconnect()
        }
    }

}