package balti.xposed.pixelifygooglephotos.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import balti.xposed.pixelifygooglephotos.BuildConfig
import balti.xposed.pixelifygooglephotos.Constants
import balti.xposed.pixelifygooglephotos.DeviceProps
import balti.xposed.pixelifygooglephotos.Utils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class MainUiState(
    val deviceToSpoof: String = DeviceProps.defaultDeviceName,
    val availableDevices: List<String> = DeviceProps.allDevices.map { it.deviceName },
    val overrideRomFeatureLevels: Boolean = true,
    val strictlyCheckGooglePhotos: Boolean = true,
    val showRebootSnack: Boolean = false,
    val updateUrl: String? = null,
    val isModuleEnabled: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val pref: SharedPreferences? by lazy {
        try {
            @Suppress("DEPRECATION")
            application.getSharedPreferences(Constants.SHARED_PREF_FILE_NAME, Context.MODE_WORLD_READABLE)
        } catch (_: Exception) {
            null
        }
    }

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val utils = Utils()

    init {
        loadSettings()
        checkForUpdates()
    }

    private fun loadSettings() {
        val rawDevice = pref?.getString(Constants.PREF_DEVICE_TO_SPOOF, DeviceProps.defaultDeviceName)
            ?: DeviceProps.defaultDeviceName
        val resolvedDevice = DeviceProps.resolveDeviceName(rawDevice) ?: DeviceProps.defaultDeviceName
        _uiState.update { state ->
            state.copy(
                deviceToSpoof = resolvedDevice,
                availableDevices = DeviceProps.allDevices.map { it.deviceName },
                overrideRomFeatureLevels = pref?.getBoolean(Constants.PREF_OVERRIDE_ROM_FEATURE_LEVELS, true) ?: true,
                strictlyCheckGooglePhotos = pref?.getBoolean(Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS, true) ?: true,
                isModuleEnabled = pref != null
            )
        }
    }

    fun notifySettingsChanged() {
        loadSettings()
        _uiState.update { it.copy(showRebootSnack = true) }
    }

    fun updateDeviceToSpoof(deviceName: String) {
        pref?.edit()?.run {
            putString(Constants.PREF_DEVICE_TO_SPOOF, deviceName)
            
            val defaultFeatureLevelForDevice = DeviceProps.getDeviceProps(deviceName)?.featureLevelName
            val defaultFeaturesForDevice = DeviceProps.getFeaturesUpTo(defaultFeatureLevelForDevice)
                .map { it.displayName }.toSet()
            putStringSet(Constants.PREF_SPOOF_FEATURES_LIST, defaultFeaturesForDevice)
            
            apply()
        }
        _uiState.update { it.copy(deviceToSpoof = deviceName, showRebootSnack = true) }
    }

    fun updateOverrideRomFeatureLevels(enabled: Boolean) {
        pref?.edit()?.run {
            putBoolean(Constants.PREF_OVERRIDE_ROM_FEATURE_LEVELS, enabled)
            apply()
        }
        _uiState.update { it.copy(overrideRomFeatureLevels = enabled, showRebootSnack = true) }
    }

    fun updateStrictlyCheckGooglePhotos(enabled: Boolean) {
        pref?.edit()?.run {
            putBoolean(Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS, enabled)
            apply()
        }
        _uiState.update { it.copy(strictlyCheckGooglePhotos = enabled, showRebootSnack = true) }
    }

    fun resetSettings() {
        pref?.edit()?.run {
            putString(Constants.PREF_DEVICE_TO_SPOOF, DeviceProps.defaultDeviceName)
            putBoolean(Constants.PREF_OVERRIDE_ROM_FEATURE_LEVELS, true)
            putBoolean(Constants.PREF_STRICTLY_CHECK_GOOGLE_PHOTOS, true)
            putStringSet(
                Constants.PREF_SPOOF_FEATURES_LIST,
                DeviceProps.defaultFeatures.map { it.displayName }.toSet()
            )
            putBoolean(Constants.PREF_ENABLE_VERBOSE_LOGS, false)
            putBoolean(Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, false)
            putString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, null)
            apply()
        }
        loadSettings()
        _uiState.update { it.copy(showRebootSnack = true) }
    }

    fun consumeRebootSnack() {
        _uiState.update { it.copy(showRebootSnack = false) }
    }

    private fun checkForUpdates() {
        viewModelScope.launch {
            val foundUrl = withContext(Dispatchers.IO) {
                utils.fetchDeviceConfig(getApplication(), pref)
                isUpdateAvailable()
            }
            _uiState.update {
                it.copy(
                    updateUrl = foundUrl,
                    availableDevices = DeviceProps.allDevices.map { device -> device.deviceName }
                )
            }
        }
    }

    private fun isUpdateAvailable(): String? {
        fun getUpdateStatus(url: String): Boolean {
            var connection: HttpURLConnection? = null
            val jsonString = try {
                connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return false
                }
                connection.inputStream.bufferedReader().use { it.readText() }
            } catch (_: Exception) {
                return false
            } finally {
                connection?.disconnect()
            }

            return if (jsonString.isNotBlank()) {
                try {
                    val json = JSONObject(jsonString)
                    val remoteVersion = json.getInt(Constants.FIELD_LATEST_VERSION_CODE)
                    BuildConfig.VERSION_CODE < remoteVersion
                } catch (_: Exception) {
                    false
                }
            } else false
        }

        return when {
            getUpdateStatus(Constants.UPDATE_INFO_URL) -> Constants.RELEASES_URL
            getUpdateStatus(Constants.UPDATE_INFO_URL2) -> Constants.RELEASES_URL2
            else -> null
        }
    }
    
    fun getSharedPrefs() = pref
}
