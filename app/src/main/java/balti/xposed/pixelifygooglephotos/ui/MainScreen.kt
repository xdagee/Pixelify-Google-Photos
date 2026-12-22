package balti.xposed.pixelifygooglephotos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import balti.xposed.pixelifygooglephotos.Constants
import balti.xposed.pixelifygooglephotos.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onNavigateToCustomizeFeatures: () -> Unit,
    onNavigateToAdvancedOptions: () -> Unit,
    onExportConfig: () -> Unit,
    onImportConfig: () -> Unit,
    onForceStopPhotos: () -> Unit,
    onOpenPhotos: () -> Unit,
    onOpenWebLink: (String) -> Unit,
    onExit: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showChangelogDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.showRebootSnack) {
        if (uiState.showRebootSnack) {
            snackbarHostState.showSnackbar(
                message = context.getString(R.string.please_force_stop_google_photos),
                duration = SnackbarDuration.Short
            )
            viewModel.consumeRebootSnack()
        }
    }

    if (showChangelogDialog) {
        AlertDialog(
            onDismissRequest = { showChangelogDialog = false },
            title = { Text(stringResource(R.string.version_head)) },
            text = { Text(stringResource(R.string.version_desc)) },
            confirmButton = {
                TextButton(onClick = { showChangelogDialog = false }) {
                    Text(stringResource(android.R.string.ok))
                }
            }
        )
    }

    if (!uiState.isModuleEnabled) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.app_name)) },
            text = { Text(stringResource(R.string.module_not_enabled)) },
            confirmButton = {
                TextButton(onClick = onExit) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { showChangelogDialog = true }) {
                        Icon(Icons.Default.Info, contentDescription = stringResource(R.string.changelog))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
        ) {
            // Import/Export & Reset Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(onClick = onExportConfig) {
                    Icon(painterResource(R.drawable.ic_export), contentDescription = stringResource(R.string.export_config))
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalIconButton(onClick = onImportConfig) {
                    Icon(painterResource(R.drawable.ic_import), contentDescription = stringResource(R.string.import_config))
                }
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { viewModel.resetSettings() }) {
                    Text(stringResource(R.string.reset))
                }
            }

            // Device Spoof Settings Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.device_to_spoof),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.spoofs_build_and_features),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick = { expanded = true }) {
                                Text(uiState.deviceToSpoof)
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                uiState.availableDevices.forEach { deviceName ->
                                    DropdownMenuItem(
                                        text = { Text(deviceName) },
                                        onClick = {
                                            viewModel.updateDeviceToSpoof(deviceName)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.customize_feature_flags),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { onNavigateToCustomizeFeatures() }
                            .fillMaxWidth()
                    )
                }
            }

            // Spoof Options Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.override_rom_feature_levels),
                        description = stringResource(R.string.override_rom_feature_levels_desc),
                        checked = uiState.overrideRomFeatureLevels,
                        onCheckedChange = { viewModel.updateOverrideRomFeatureLevels(it) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                    SettingsSwitchRow(
                        title = stringResource(R.string.spoof_only_in_google_photos),
                        description = stringResource(R.string.spoof_only_in_google_photos_desc),
                        checked = uiState.strictlyCheckGooglePhotos,
                        onCheckedChange = { viewModel.updateStrictlyCheckGooglePhotos(it) }
                    )
                }
            }

            // Advanced Options Card
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onNavigateToAdvancedOptions() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.advanced_options),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(painterResource(R.drawable.ic_open), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Update Available Banner
            if (uiState.updateUrl != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { onOpenWebLink(uiState.updateUrl!!) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.update_available),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(painterResource(R.drawable.ic_open), null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Telegram Link
            Text(
                text = stringResource(R.string.telegram_group),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { onOpenWebLink(Constants.TELEGRAM_GROUP) }
                    .padding(8.dp)
            )

            // Action Buttons Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(onClick = onForceStopPhotos) {
                    Text(stringResource(R.string.force_stop_google_photos))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onOpenPhotos) {
                    Icon(painterResource(R.drawable.ic_open), null)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
