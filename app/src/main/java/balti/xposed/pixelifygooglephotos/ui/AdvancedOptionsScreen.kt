package balti.xposed.pixelifygooglephotos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import balti.xposed.pixelifygooglephotos.DeviceProps
import balti.xposed.pixelifygooglephotos.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedOptionsScreen(
    viewModel: AdvancedOptionsViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.advanced_options)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (viewModel.savePreferences()) onSaved()
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Verbose Logging
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.updateVerboseLogging(!uiState.verboseLogging) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.enable_verbose_logging), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.enable_verbose_logging_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Checkbox(checked = uiState.verboseLogging, onCheckedChange = { viewModel.updateVerboseLogging(it) })
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            // Android Version Spoofing
            Text(
                text = stringResource(R.string.spoof_android_version),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            // Option 1: Don't spoof
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.updateSpoofMode(AndroidVersionSpoofMode.NONE) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = uiState.androidVersionSpoofMode == AndroidVersionSpoofMode.NONE,
                    onClick = { viewModel.updateSpoofMode(AndroidVersionSpoofMode.NONE) }
                )
                Text(text = stringResource(R.string.dont_spoof_android_version), style = MaterialTheme.typography.bodyLarge)
            }

            // Option 2: Follow spoof device
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.updateSpoofMode(AndroidVersionSpoofMode.FOLLOW_DEVICE) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = uiState.androidVersionSpoofMode == AndroidVersionSpoofMode.FOLLOW_DEVICE,
                    onClick = { viewModel.updateSpoofMode(AndroidVersionSpoofMode.FOLLOW_DEVICE) }
                )
                Column {
                    Text(text = stringResource(R.string.follow_spoof_device_version), style = MaterialTheme.typography.bodyLarge)
                    if (uiState.spoofDeviceName != null) {
                        Text(
                            text = "${uiState.spoofDeviceName}: ${uiState.spoofDeviceAndroidVersion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Option 3: Manually set
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.updateSpoofMode(AndroidVersionSpoofMode.MANUAL) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = uiState.androidVersionSpoofMode == AndroidVersionSpoofMode.MANUAL,
                    onClick = { viewModel.updateSpoofMode(AndroidVersionSpoofMode.MANUAL) }
                )
                Text(text = stringResource(R.string.manually_set_android_version), style = MaterialTheme.typography.bodyLarge)
            }

            if (uiState.androidVersionSpoofMode == AndroidVersionSpoofMode.MANUAL) {
                var expanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.padding(start = 48.dp)) {
                    OutlinedButton(onClick = { expanded = true }) {
                        Text(uiState.manualAndroidVersion ?: "")
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DeviceProps.allAndroidVersions.forEach { version ->
                            DropdownMenuItem(
                                text = { Text(version.label) },
                                onClick = {
                                    viewModel.updateManualVersion(version.label)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
