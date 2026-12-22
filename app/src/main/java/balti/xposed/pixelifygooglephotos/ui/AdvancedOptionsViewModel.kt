package balti.xposed.pixelifygooglephotos.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import balti.xposed.pixelifygooglephotos.Constants
import balti.xposed.pixelifygooglephotos.DeviceProps
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AndroidVersionSpoofMode {
    NONE, FOLLOW_DEVICE, MANUAL
}

data class AdvancedUiState(
    val verboseLogging: Boolean = false,
    val spoofDeviceName: String? = null,
    val spoofDeviceAndroidVersion: String? = null,
    val androidVersionSpoofMode: AndroidVersionSpoofMode = AndroidVersionSpoofMode.NONE,
    val manualAndroidVersion: String? = null
)

class AdvancedOptionsViewModel(application: Application) : AndroidViewModel(application) {

    private val pref: SharedPreferences? by lazy {
        try {
            @Suppress("DEPRECATION")
            application.getSharedPreferences(Constants.SHARED_PREF_FILE_NAME, Context.MODE_WORLD_READABLE)
        } catch (_: Exception) {
            null
        }
    }

    private val _uiState = MutableStateFlow(AdvancedUiState())
    val uiState = _uiState.asStateFlow()

    init {
        val deviceNameInPreference = pref?.getString(Constants.PREF_DEVICE_TO_SPOOF, DeviceProps.defaultDeviceName)
            ?: DeviceProps.defaultDeviceName
        val spoofDevice = DeviceProps.getDeviceProps(deviceNameInPreference)
        val savedManualVersion = pref?.getString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, null)
            ?.takeIf { it.isNotBlank() }

        val mode = when {
            pref?.getBoolean(Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, false) == true -> AndroidVersionSpoofMode.FOLLOW_DEVICE
            savedManualVersion != null -> AndroidVersionSpoofMode.MANUAL
            else -> AndroidVersionSpoofMode.NONE
        }

        _uiState.update { state ->
            state.copy(
                verboseLogging = pref?.getBoolean(Constants.PREF_ENABLE_VERBOSE_LOGS, false) ?: false,
                spoofDeviceName = spoofDevice?.deviceName,
                spoofDeviceAndroidVersion = spoofDevice?.androidVersion?.label,
                androidVersionSpoofMode = mode,
                manualAndroidVersion = savedManualVersion ?: DeviceProps.allAndroidVersions.last().label
            )
        }
    }

    fun updateVerboseLogging(enabled: Boolean) {
        _uiState.update { it.copy(verboseLogging = enabled) }
    }

    fun updateSpoofMode(mode: AndroidVersionSpoofMode) {
        _uiState.update { it.copy(androidVersionSpoofMode = mode) }
    }

    fun updateManualVersion(version: String) {
        _uiState.update { it.copy(manualAndroidVersion = version) }
    }

    fun savePreferences(): Boolean {
        pref?.edit()?.run {
            putBoolean(Constants.PREF_ENABLE_VERBOSE_LOGS, _uiState.value.verboseLogging)

            when (_uiState.value.androidVersionSpoofMode) {
                AndroidVersionSpoofMode.NONE -> {
                    putBoolean(Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, false)
                    putString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, null)
                }
                AndroidVersionSpoofMode.FOLLOW_DEVICE -> {
                    putBoolean(Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, true)
                    putString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, null)
                }
                AndroidVersionSpoofMode.MANUAL -> {
                    putBoolean(Constants.PREF_SPOOF_ANDROID_VERSION_FOLLOW_DEVICE, false)
                    putString(Constants.PREF_SPOOF_ANDROID_VERSION_MANUAL, _uiState.value.manualAndroidVersion)
                }
            }
            apply()
            return true
        }
        return false
    }
}
