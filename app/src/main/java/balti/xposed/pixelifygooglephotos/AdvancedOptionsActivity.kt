package balti.xposed.pixelifygooglephotos

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import balti.xposed.pixelifygooglephotos.ui.AdvancedOptionsScreen
import balti.xposed.pixelifygooglephotos.ui.AdvancedOptionsViewModel
import balti.xposed.pixelifygooglephotos.ui.PixelifyTheme

class AdvancedOptionsActivity : ComponentActivity() {

    private val viewModel: AdvancedOptionsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PixelifyTheme {
                AdvancedOptionsScreen(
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
