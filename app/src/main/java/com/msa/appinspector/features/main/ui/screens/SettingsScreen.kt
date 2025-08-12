package com.msa.appinspector.features.main.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.msa.appinspector.R
import com.msa.appinspector.features.main.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settingsState by viewModel.settingsState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // بخش تنظیمات عمومی
            Text(
                text = stringResource(R.string.general),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            SwitchSettingItem(
                title = stringResource(R.string.live_log_enabled),
                description = stringResource(R.string.live_log_enabled_desc),
                checked = settingsState.liveLogEnabled,
                onCheckedChange = viewModel::toggleLiveLog
            )

            SwitchSettingItem(
                title = stringResource(R.string.log_service),
                description = stringResource(R.string.log_service_desc),
                checked = settingsState.logServiceEnabled,
                onCheckedChange = viewModel::toggleLogService
            )

            // بخش تنظیمات نوتیفیکیشن
            Text(
                text = stringResource(R.string.notifications),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            SwitchSettingItem(
                title = stringResource(R.string.log_alerts),
                description = stringResource(R.string.log_alerts_desc),
                checked = settingsState.logAlertsEnabled,
                onCheckedChange = viewModel::toggleLogAlerts
            )

            SwitchSettingItem(
                title = stringResource(R.string.error_notifications),
                checked = settingsState.errorNotificationsEnabled,
                onCheckedChange = viewModel::toggleErrorNotifications
            )

            SwitchSettingItem(
                title = stringResource(R.string.warning_notifications),
                checked = settingsState.warningNotificationsEnabled,
                onCheckedChange = viewModel::toggleWarningNotifications
            )

            SwitchSettingItem(
                title = stringResource(R.string.info_notifications),
                checked = settingsState.infoNotificationsEnabled,
                onCheckedChange = viewModel::toggleInfoNotifications
            )

            // بخش تنظیمات امنیتی
            Text(
                text = stringResource(R.string.security),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            SwitchSettingItem(
                title = stringResource(R.string.root_access),
                description = stringResource(R.string.root_access_desc),
                checked = settingsState.rootAccessEnabled,
                onCheckedChange = viewModel::toggleRootAccess
            )
        }
    }
}

@Composable
private fun SwitchSettingItem(
    title: String,
    description: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall
            )
            if (!description.isNullOrEmpty()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}