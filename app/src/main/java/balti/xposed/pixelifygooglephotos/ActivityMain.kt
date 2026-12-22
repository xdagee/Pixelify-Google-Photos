package balti.xposed.pixelifygooglephotos

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import balti.xposed.pixelifygooglephotos.Constants.CONF_EXPORT_NAME
import balti.xposed.pixelifygooglephotos.ui.MainScreen
import balti.xposed.pixelifygooglephotos.ui.MainViewModel
import balti.xposed.pixelifygooglephotos.ui.PixelifyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


class ActivityMain : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val utils by lazy { Utils() }

    private val childActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                viewModel.notifySettingsChanged()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PixelifyTheme {
                MainScreen(
                    viewModel = viewModel,
                    onNavigateToCustomizeFeatures = {
                        childActivityLauncher.launch(Intent(this, FeatureCustomize::class.java))
                    },
                    onNavigateToAdvancedOptions = {
                        childActivityLauncher.launch(Intent(this, AdvancedOptionsActivity::class.java))
                    },
                    onExportConfig = {
                        AlertDialog.Builder(this).apply {
                            setTitle(R.string.export_config)
                            setMessage(R.string.export_config_desc)
                            setPositiveButton(R.string.share) { _, _ -> shareConfFile() }
                            setNegativeButton(R.string.save) { _, _ -> saveConfFile() }
                            setNeutralButton(android.R.string.cancel, null)
                        }.show()
                    },
                    onImportConfig = {
                        AlertDialog.Builder(this).apply {
                            setTitle(R.string.import_config)
                            setMessage(R.string.import_config_desc)
                            setPositiveButton(android.R.string.ok) { _, _ -> importConfFile() }
                            setNegativeButton(android.R.string.cancel, null)
                        }.show()
                    },
                    onForceStopPhotos = {
                        Toast.makeText(this, R.string.killing_please_wait, Toast.LENGTH_SHORT).show()
                        lifecycleScope.launch {
                            val success = withContext(Dispatchers.IO) {
                                utils.runForceStopCommand(Constants.PACKAGE_NAME_GOOGLE_PHOTOS)
                            }
                            if (!success) {
                                utils.openAppDetailsSettings(Constants.PACKAGE_NAME_GOOGLE_PHOTOS, this@ActivityMain)
                            }
                        }
                    },
                    onOpenPhotos = {
                        utils.openApplication(Constants.PACKAGE_NAME_GOOGLE_PHOTOS, this)
                    },
                    onOpenWebLink = { openWebLink(it) },
                    onExit = { finish() }
                )
            }
        }
    }

    private fun restartActivity() {
        finish()
        startActivity(intent)
    }

    private fun openWebLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
            })
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareConfFile() {
        try {
            val confFile = File(cacheDir, CONF_EXPORT_NAME)
            val uriFromFile = Uri.fromFile(confFile)
            confFile.delete()
            utils.writeConfigFile(this, uriFromFile, viewModel.getSharedPrefs())

            val confFileShareUri =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
                    FileProvider.getUriForFile(this, BuildConfig.APPLICATION_ID, confFile)
                else uriFromFile

            Intent().run {
                action = Intent.ACTION_SEND
                type = "*/*"
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                this.putExtra(Intent.EXTRA_STREAM, confFileShareUri)
                startActivity(Intent.createChooser(this, getString(R.string.share_config_file)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "${getString(R.string.share_error)}: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveConfFile() {
        val openIntent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_TITLE, CONF_EXPORT_NAME)
        }
        Toast.makeText(this, R.string.select_a_location, Toast.LENGTH_SHORT).show()
        configCreateLauncher.launch(openIntent)
    }

    private val configCreateLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.data ?: return@registerForActivityResult
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        utils.writeConfigFile(this@ActivityMain, uri, viewModel.getSharedPrefs())
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@ActivityMain, R.string.export_complete, Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@ActivityMain,
                                "${getString(R.string.share_error)}: ${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

    private fun importConfFile() {
        val openIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        configOpenLauncher.launch(openIntent)
    }

    private val configOpenLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.data ?: return@registerForActivityResult
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        utils.readConfigFile(this@ActivityMain, uri, viewModel.getSharedPrefs())
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@ActivityMain, R.string.import_complete, Toast.LENGTH_SHORT).show()
                            restartActivity()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@ActivityMain,
                                "${getString(R.string.read_error)}: ${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
}