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
import com.msa.appinspector.domain.model.AnalyticsReport
import com.msa.appinspector.features.main.viewmodel.AnalyticsViewModel

@Composable
fun AnalyticsScreen(
    packageName: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    LaunchedEffect(packageName) {
        viewModel.loadAnalyticsReport(packageName)
    }

    val analyticsState by viewModel.analyticsState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.analytics)) },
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
        Box(
            modifier = modifier
                .padding(padding)
        ) {
            when (analyticsState) {
                AnalyticsViewModel.AnalyticsState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is AnalyticsViewModel.AnalyticsState.Error -> {
                    ErrorScreen(
                        message = (analyticsState as AnalyticsViewModel.AnalyticsState.Error).message,
                        onRetry = { viewModel.loadAnalyticsReport(packageName) }
                    )
                }
                is AnalyticsViewModel.AnalyticsState.Success -> {
                    AnalyticsContent(
                        report = (analyticsState as AnalyticsViewModel.AnalyticsState.Success).report,
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    report: AnalyticsReport,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // بخش آمار کلی
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.overview),
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AnalyticsStatItem(
                        value = report.totalLogs.toString(),
                        label = stringResource(R.string.logs)
                    )
                    AnalyticsStatItem(
                        value = report.errorCount.toString(),
                        label = stringResource(R.string.errors)
                    )
                    AnalyticsStatItem(
                        value = report.warningCount.toString(),
                        label = stringResource(R.string.warnings)
                    )
                }
            }
        }

        // بخش الگوهای تشخیص داده شده
        if (report.detectedPatterns.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.detected_patterns),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    report.detectedPatterns.forEach { pattern ->
                        PatternItem(
                            pattern = pattern,
                            count = report.patternCounts[pattern] ?: 0
                        )
                    }
                }
            }
        }

        // بخش آمار سطح
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.log_levels),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LevelItem(
                    level = stringResource(R.string.error),
                    count = report.errorCount,
                    color = MaterialTheme.colorScheme.error
                )
                LevelItem(
                    level = stringResource(R.string.warning),
                    count = report.warningCount,
                    color = MaterialTheme.colorScheme.warning
                )
                LevelItem(
                    level = stringResource(R.string.info),
                    count = report.infoCount,
                    color = MaterialTheme.colorScheme.info
                )
                LevelItem(
                    level = stringResource(R.string.debug),
                    count = report.debugCount,
                    color = MaterialTheme.colorScheme.debug
                )
                LevelItem(
                    level = stringResource(R.string.verbose),
                    count = report.verboseCount,
                    color = MaterialTheme.colorScheme.verbose
                )
            }
        }
    }
}

@Composable
private fun AnalyticsStatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PatternItem(
    pattern: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = pattern,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun LevelItem(
    level: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = level,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}