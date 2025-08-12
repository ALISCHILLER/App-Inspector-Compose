package com.msa.appinspector.features.main.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.msa.appinspector.domain.model.LogEntry

@Composable
fun LogViewer(
    logs: List<LogEntry>,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(logs) { log ->
            LogItem(log = log)
            Divider()
        }
    }
}

@Composable
private fun LogItem(log: LogEntry) {
    val backgroundColor = when (log.level) {
        "E", "ERROR" -> Color(0xFFFFEEEE)
        "W", "WARN" -> Color(0xFFFFF8E6)
        "D", "DEBUG" -> Color(0xFFE6F0FF)
        else -> Color.Transparent
    }

    val textColor = when (log.level) {
        "E", "ERROR" -> Color.Red
        "W", "WARN" -> Color(0xFFFFA726)
        "D", "DEBUG" -> Color(0xFF2196F3)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(12.dp)
    ) {
        Row {
            Text(
                text = "[${log.level}]",
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = textColor,
                modifier = Modifier.width(60.dp)
            )
            Text(
                text = log.tag,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = log.message,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = formatTimestamp(log.timestamp),
                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }

        // نمایش الگوهای تشخیص داده شده
        if (log.detectedPatterns.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                log.detectedPatterns.forEach { pattern ->
                    PatternTag(pattern)
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
        }
    }
}

@Composable
private fun PatternTag(pattern: String) {
    val patternColor = when (pattern) {
        "SECURITY" -> Color.Red
        "PERFORMANCE" -> Color(0xFFFFA726)
        "NETWORK" -> Color(0xFF2196F3)
        else -> Color(0xFF9E9E9E)
    }

    Box(
        modifier = Modifier
            .background(patternColor.copy(alpha = 0.1f), MaterialTheme.shapes.small)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = pattern,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            color = patternColor
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}