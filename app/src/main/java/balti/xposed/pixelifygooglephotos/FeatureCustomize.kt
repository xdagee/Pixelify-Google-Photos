package balti.xposed.pixelifygooglephotos

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import balti.xposed.pixelifygooglephotos.ui.FeatureCustomizeScreen
import balti.xposed.pixelifygooglephotos.ui.FeatureCustomizeViewModel
import balti.xposed.pixelifygooglephotos.ui.PixelifyTheme

/**
 * Provides granular controls for selecting some specific feature flags.
 */
class FeatureCustomize : ComponentActivity() {

    private val viewModel: FeatureCustomizeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PixelifyTheme {
                FeatureCustomizeScreen(
                    viewModel = viewModel,
                    onBack = { finish() },
                    onSaved = {
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                )
            }
        }
    }
}
