package com.fachriyabdul.httpinspector.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fachriyabdul.httpinspector.core.HttpInspector
import com.fachriyabdul.httpinspector.core.model.HttpHeader
import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import com.fachriyabdul.httpinspector.core.presentation.HttpInspectorFormatting
import com.fachriyabdul.httpinspector.core.presentation.HttpStatusCategory
import com.fachriyabdul.httpinspector.core.presentation.JsonPretty
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun HttpInspectorBottomSheet(
    inspector: HttpInspector,
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val transactions by inspector.observeTransactions().collectAsStateWithLifecycle(initialValue = emptyList())
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val selected = selectedId?.let { id -> transactions.firstOrNull { it.id == id } }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(6),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp, max = 720.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Header(
                showBack = selected != null,
                onBack = { selectedId = null },
                onClear = {
                    scope.launch {
                        inspector.clear()
                        selectedId = null
                    }
                },
            )
            if (selected == null) {
                TransactionList(
                    transactions = transactions,
                    onTransactionClick = { selectedId = it.id },
                )
            } else {
                TransactionDetail(transaction = selected)
            }
        }
    }
}

@Composable
private fun Header(
    showBack: Boolean,
    onBack: () -> Unit,
    onClear: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row {
            if (showBack) {
                TextButton(onClick = onBack) {
                    Text("Back")
                }
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = "HTTP Inspector",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Button(onClick = onClear) {
            Text("Clear logs")
        }
    }
}

@Composable
private fun TransactionList(
    transactions: List<HttpTransaction>,
    onTransactionClick: (HttpTransaction) -> Unit,
) {
    if (transactions.isEmpty()) {
        Text(
            text = "No requests captured yet.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(transactions, key = { it.id }) { transaction ->
            TransactionRow(
                transaction = transaction,
                onClick = { onTransactionClick(transaction) },
            )
        }
    }
}

@Composable
private fun TransactionRow(
    transaction: HttpTransaction,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusBadge(
            code = transaction.statusCode,
            category = HttpStatusCategory.from(transaction.statusCode, transaction.error != null),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${transaction.method} ${transaction.url}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${HttpInspectorFormatting.formatDuration(transaction.durationMs)}  ${HttpInspectorFormatting.formatTimestamp(transaction.requestStartedAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusBadge(
    code: Int?,
    category: HttpStatusCategory,
    modifier: Modifier = Modifier,
) {
    val color = when (category) {
        HttpStatusCategory.SUCCESS -> Color(0xFF1B873F)
        HttpStatusCategory.REDIRECT -> Color(0xFF1565C0)
        HttpStatusCategory.CLIENT_ERROR -> Color(0xFFC62828)
        HttpStatusCategory.SERVER_ERROR -> Color(0xFF8E24AA)
        HttpStatusCategory.FAILED -> Color(0xFF6D4C41)
        HttpStatusCategory.PENDING -> Color(0xFF757575)
    }
    Text(
        text = code?.toString() ?: if (category == HttpStatusCategory.FAILED) "ERR" else "...",
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun TransactionDetail(transaction: HttpTransaction) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DetailSection(
            title = "Overview",
            value = buildString {
                append(transaction.method).append(' ').append(transaction.url).append('\n')
                append("Status: ").append(transaction.statusCode?.toString() ?: if (transaction.error == null) "Pending" else "Failed").append('\n')
                append("Duration: ").append(HttpInspectorFormatting.formatDuration(transaction.durationMs)).append('\n')
                append("Started: ").append(HttpInspectorFormatting.formatTimestamp(transaction.requestStartedAt))
            },
        )
        DetailSection(title = "Request headers", value = transaction.requestHeaders.formatHeaders())
        DetailSection(
            title = "Request body",
            value = transaction.requestBody.formatBody(transaction.requestContentType, transaction.requestBodyOmittedReason),
        )
        DetailSection(title = "Response headers", value = transaction.responseHeaders.formatHeaders())
        DetailSection(
            title = "Response body",
            value = transaction.responseBody.formatBody(transaction.responseContentType, transaction.responseBodyOmittedReason),
        )
        transaction.error?.let { error ->
            DetailSection(title = "Error", value = error)
        }
    }
}

@Composable
private fun DetailSection(title: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        SelectionContainer {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun List<HttpHeader>.formatHeaders(): String =
    if (isEmpty()) "-" else joinToString(separator = "\n") { "${it.name}: ${it.value}" }

private fun String?.formatBody(contentType: String?, omittedReason: String?): String = when {
    omittedReason != null -> "Omitted: $omittedReason"
    this == null -> "-"
    JsonPretty.looksLikeJson(contentType) -> JsonPretty.pretty(this)
    else -> this
}
