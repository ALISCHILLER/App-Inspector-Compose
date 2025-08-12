package com.msa.appinspector.features.main.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.msa.appinspector.R
import com.msa.appinspector.domain.model.LogEntry
import com.msa.appinspector.features.main.ui.components.LogViewer
import com.msa.appinspector.features.main.viewmodel.LogsViewModel

@Composable
fun LogsScreen(
    packageName: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LogsViewModel = hiltViewModel()
) {
    LaunchedEffect(packageName) {
        viewModel.loadLogs(packageName)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.logs)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.clearLogs() },
                icon = { Icon(Icons.Default.Delete, contentDescription = null) },
                text = { Text(stringResource(R.string.clear_logs)) }
            )
        }
    ) { padding ->
        Box(modifier = modifier.padding(padding)) {
            val logs by viewModel.logs.collectAsState(emptyList())
            LogViewer(logs = logs)
        }
    }
}