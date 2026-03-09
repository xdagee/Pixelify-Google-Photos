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
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL
import balti.xposed.pixelifygooglephotos.Constants.PREF_SPOOF_FEATURES_LIST
import balti.xposed.pixelifygooglephotos.Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL


/**
 * Utilities class for various functions.
 */
class Utils {

    /**
     * Used to force close an app.
     *
     * Uses root to stop an application.
     *
     * Tried my level best to use xposed API to force stop the application,
     * but it kept throwing error that XposedHelpers not found. No idea why.
     */
    fun forceStopPackage(packageName: String, context: Context){
        // Helper to run root command securely
        fun runRootCommand(command: String): Boolean {
            return try {
                val process = ProcessBuilder("su", "-c", command)
                    .redirectErrorStream(true)
                    .start()
                process.waitFor() == 0
            } catch (e: Exception) {
                false
            }
        }

        Toast.makeText(context, R.string.killing_please_wait, Toast.LENGTH_SHORT).show()
        
        // Execute in background to avoid Main Thread Network/IO strict mode violations
        // simpler approach here since it's a short command, but ideally should be coroutine.
        // For now, ensuring no crash allows fallback.
        val success = runRootCommand("am force-stop $packageName")
        
        if (!success) {
            Toast.makeText(context, R.string.failed_to_stop_package, Toast.LENGTH_SHORT).show()
            val intent = Intent().apply {
                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                data = Uri.fromParts("package", packageName, null)
            }
            context.startActivity(intent)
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
    fun writeConfigFile(context: Context, uri: Uri, pref: SharedPreferences?) {

        // List of keys from shared preference which need not be copied to file.
        // Or copied later like PREF_SPOOF_FEATURES_LIST.
        val fieldsNotToCopy = listOf(PREF_LAST_VERSION, PREF_SPOOF_FEATURES_LIST)

        val outputStream = context.contentResolver.openOutputStream(uri)
        val writer = BufferedWriter(OutputStreamWriter(outputStream))

        val jsonObject = JSONObject()
        pref?.all?.let { allPrefs ->
            for (key in allPrefs.keys){
                if (key !in fieldsNotToCopy) jsonObject.put(key, allPrefs[key])
            }
        }

        // Store PREF_SPOOF_FEATURES_LIST
        pref?.getStringSet(PREF_SPOOF_FEATURES_LIST, setOf())?.let {
            jsonObject.put(PREF_SPOOF_FEATURES_LIST, JSONArray(it.toTypedArray()))
        }

        writer.run {
            write(jsonObject.toString(4))
            close()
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

        var jsonObject = JSONObject()
        val baos = ByteArrayOutputStream()

        val inputStream = context.contentResolver.openInputStream(uri)
        inputStream?.use { input ->
            baos.use { output ->
                input.copyTo(output)
            }
            jsonObject = JSONObject(baos.toString())
        }

        /**
         * In inbuilt function exists to convert JSONArray to List.
         */
        fun convertJsonArrayToList(jsonArray: JSONArray): List<String> {
            val list = ArrayList<String>()
            for (i in 0 until jsonArray.length()) {
                list.add(jsonArray[i].toString())
            }
            return list
        }

        /**
         * Check for field and store in shared prefs.
         */
        pref?.edit()?.apply {

            PREF_SPOOF_FEATURES_LIST.let { key ->
                jsonObject.optJSONArray(key)?.let {
                    putStringSet(key, convertJsonArrayToList(it).toSet())
                }
            }

            PREF_DEVICE_TO_SPOOF.let { key ->
                jsonObject.optString(key)?.let {
                    putString(key, it)
                }
            }

            PREF_STRICTLY_CHECK_GOOGLE_PHOTOS.let { key ->
                jsonObject.optBoolean(key, true).let {
                    putBoolean(key, it)
                }
            }

            PREF_OVERRIDE_ROM_FEATURE_LEVELS.let { key ->
                jsonObject.optBoolean(key, true).let {
                    putBoolean(key, it)
                }
            }

            /** Advanced options */

            PREF_ENABLE_VERBOSE_LOGS.let { key ->
                jsonObject.optBoolean(key, true).let {
                    putBoolean(key, it)
                }
            }

            PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE.let { key ->
                jsonObject.optBoolean(key, true).let {
                    putBoolean(key, it)
                }
            }

            PREF_SPOOF_ANDROID_VERSION_MANUAL.let { key ->
                jsonObject.optString(key)?.let {
                    putString(key, it)
                }
            }

            apply()
    }
    }

    /**
     * Fetch device config from GitHub and cache it.
     */
    fun fetchDeviceConfig(context: Context) {
        val configUrl = "https://raw.githubusercontent.com/BaltiApps/Pixelify-Google-Photos/main/device_config.json"
        val cacheFile = File(context.filesDir, "device_config.json")
        
        // Load cached config first if exists
        if (cacheFile.exists()) {
            DeviceProps.loadRemoteConfig(cacheFile.readText())
        }

        // Fetch new config in background (should be called from coroutine)
        try {
            val url = URL(configUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                // Validate by parsing
                DeviceProps.loadRemoteConfig(jsonString)
                // Save to cache
                cacheFile.writeText(jsonString)
            }
        } catch (e: Exception) {
            // Ignore network errors, keep using cache or defaults
        }
    }

}