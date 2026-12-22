package balti.xposed.pixelifygooglephotos.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import balti.xposed.pixelifygooglephotos.Constants
import balti.xposed.pixelifygooglephotos.DeviceProps

class FeatureCustomizeViewModel(application: Application) : AndroidViewModel(application) {

    private val pref: SharedPreferences? by lazy {
        try {
            @Suppress("DEPRECATION")
            application.getSharedPreferences(Constants.SHARED_PREF_FILE_NAME, Context.MODE_WORLD_READABLE)
        } catch (_: Exception) {
            null
        }
    }

    val featureStates = mutableStateMapOf<String, Boolean>()

    init {
        val defaultFeatures = DeviceProps.defaultFeatures
        val defaultFeatureLevelsName = defaultFeatures.map { it.displayName }.toSet()
        val enabledFeaturesNames = pref?.getStringSet(Constants.PREF_SPOOF_FEATURES_LIST, defaultFeatureLevelsName)
            ?: defaultFeatureLevelsName

        DeviceProps.allFeatures.forEach { feature ->
            featureStates[feature.displayName] = enabledFeaturesNames.contains(feature.displayName)
        }
    }

    fun toggleFeature(featureName: String, isChecked: Boolean) {
        featureStates[featureName] = isChecked
    }

    fun saveFeatures(): Boolean {
        val checkedFeatureNames = featureStates.filter { it.value }.keys.toSet()
        pref?.edit()?.run {
            putStringSet(Constants.PREF_SPOOF_FEATURES_LIST, checkedFeatureNames)
            apply()
            return true
        }
        return false
    }
}
