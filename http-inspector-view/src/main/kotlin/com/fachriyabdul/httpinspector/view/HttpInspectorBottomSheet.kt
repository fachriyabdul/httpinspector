package com.fachriyabdul.httpinspector.view

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.setPadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fachriyabdul.httpinspector.core.HttpInspector
import com.fachriyabdul.httpinspector.core.model.HttpHeader
import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import com.fachriyabdul.httpinspector.core.presentation.HttpInspectorFormatting
import com.fachriyabdul.httpinspector.core.presentation.HttpStatusCategory
import com.fachriyabdul.httpinspector.core.presentation.JsonPretty
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

internal class HttpInspectorBottomSheet : BottomSheetDialogFragment() {
    private var inspector: HttpInspector? = null
    private var root: LinearLayout? = null
    private var latestTransactions: List<HttpTransaction> = emptyList()
    private var selectedId: Long? = null

    override fun getTheme(): Int = R.style.InspectorBottomSheetDialogTheme

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp)
            root = this
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val currentInspector = requireNotNull(inspector)
        renderList(emptyList())
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                currentInspector.observeTransactions().collect { transactions ->
                    latestTransactions = transactions
                    val selected = selectedId?.let { id -> transactions.firstOrNull { it.id == id } }
                    if (selected == null) {
                        selectedId = null
                        renderList(transactions)
                    } else {
                        renderDetail(selected)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        root = null
        super.onDestroyView()
    }

    private fun renderList(transactions: List<HttpTransaction>) {
        val container = root ?: return
        container.removeAllViews()
        container.addView(headerRow(showBack = false))

        if (transactions.isEmpty()) {
            container.addView(
                TextView(requireContext()).apply {
                    text = getString(R.string.http_inspector_empty)
                    textSize = 16f
                    setTextColor(Color.DKGRAY)
                    setPadding(0, 48.dp, 0, 48.dp)
                    textAlignment = View.TEXT_ALIGNMENT_CENTER
                },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
            )
            return
        }

        container.addView(
            RecyclerView(requireContext()).apply {
                layoutManager = LinearLayoutManager(requireContext())
                adapter = TransactionAdapter(transactions) { transaction ->
                    selectedId = transaction.id
                    renderDetail(transaction)
                }
            },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 480.dp),
        )
    }

    private fun renderDetail(transaction: HttpTransaction) {
        val container = root ?: return
        container.removeAllViews()
        container.addView(headerRow(showBack = true))
        container.addView(
            ScrollView(requireContext()).apply {
                addView(
                    LinearLayout(requireContext()).apply {
                        orientation = LinearLayout.VERTICAL
                        addSection("Overview", transaction.overviewText())
                        addSection("Request headers", transaction.requestHeaders.formatHeaders())
                        addSection("Request body", transaction.requestBody.formatBody(transaction.requestContentType, transaction.requestBodyOmittedReason))
                        addSection("Response headers", transaction.responseHeaders.formatHeaders())
                        addSection("Response body", transaction.responseBody.formatBody(transaction.responseContentType, transaction.responseBodyOmittedReason))
                        transaction.error?.let { error ->
                            addSection("Error", error)
                        }
                    },
                )
            },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 520.dp),
        )
    }

    private fun headerRow(showBack: Boolean): View =
        LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            if (showBack) {
                addView(
                    MaterialButton(requireContext()).apply {
                        text = getString(R.string.http_inspector_back)
                        setOnClickListener {
                            selectedId = null
                            renderList(latestTransactions)
                        }
                    },
                )
            }
            addView(
                TextView(requireContext()).apply {
                    text = getString(R.string.http_inspector_title)
                    textSize = 20f
                    typeface = Typeface.DEFAULT_BOLD
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
            )
            addView(
                MaterialButton(requireContext()).apply {
                    text = getString(R.string.http_inspector_clear)
                    setOnClickListener {
                        viewLifecycleOwner.lifecycleScope.launch {
                            inspector?.clear()
                            selectedId = null
                        }
                    }
                },
            )
        }

    private fun LinearLayout.addSection(title: String, value: String) {
        addView(
            TextView(requireContext()).apply {
                text = title
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, 16.dp, 0, 4.dp)
            },
        )
        addView(
            TextView(requireContext()).apply {
                text = value
                textSize = 13f
                setTextIsSelectable(true)
            },
        )
    }

    private fun HttpTransaction.overviewText(): String =
        buildString {
            append(method).append(' ').append(url).append('\n')
            append("Status: ").append(statusCode?.toString() ?: if (error == null) "Pending" else "Failed").append('\n')
            append("Duration: ").append(HttpInspectorFormatting.formatDuration(durationMs)).append('\n')
            append("Started: ").append(HttpInspectorFormatting.formatTimestamp(requestStartedAt))
        }

    private fun List<HttpHeader>.formatHeaders(): String =
        if (isEmpty()) "-" else joinToString(separator = "\n") { "${it.name}: ${it.value}" }

    private fun String?.formatBody(contentType: String?, omittedReason: String?): String = when {
        omittedReason != null -> "Omitted: $omittedReason"
        this == null -> "-"
        JsonPretty.looksLikeJson(contentType) -> JsonPretty.pretty(this)
        else -> this
    }

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()

    companion object {
        const val TAG = "http_inspector"

        fun newInstance(inspector: HttpInspector): HttpInspectorBottomSheet =
            HttpInspectorBottomSheet().apply {
                this.inspector = inspector
            }
    }
}

private class TransactionAdapter(
    private val transactions: List<HttpTransaction>,
    private val onClick: (HttpTransaction) -> Unit,
) : RecyclerView.Adapter<TransactionViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder =
        TransactionViewHolder(parent)

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(transactions[position], onClick)
    }

    override fun getItemCount(): Int = transactions.size
}

private class TransactionViewHolder(parent: ViewGroup) : RecyclerView.ViewHolder(
    LinearLayout(parent.context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = android.view.Gravity.CENTER_VERTICAL
        setPadding(parent.context.dp(12))
    },
) {
    private val status = TextView(itemView.context).apply {
        textSize = 12f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        setPadding(context.dp(8), context.dp(4), context.dp(8), context.dp(4))
    }
    private val summary = TextView(itemView.context).apply {
        textSize = 14f
        setSingleLine(false)
    }

    init {
        val row = itemView as LinearLayout
        row.addView(status)
        row.addView(summary, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            leftMargin = itemView.context.dp(12)
        })
    }

    fun bind(transaction: HttpTransaction, onClick: (HttpTransaction) -> Unit) {
        val category = HttpStatusCategory.from(transaction.statusCode, transaction.error != null)
        status.text = transaction.statusCode?.toString() ?: if (transaction.error == null) "..." else "ERR"
        status.background = GradientDrawable().apply {
            cornerRadius = itemView.context.dp(6).toFloat()
            setColor(category.colorInt())
        }
        summary.text = buildString {
            append(transaction.method).append(' ').append(transaction.url).append('\n')
            append(HttpInspectorFormatting.formatDuration(transaction.durationMs))
            append("  ")
            append(HttpInspectorFormatting.formatTimestamp(transaction.requestStartedAt))
        }
        itemView.setOnClickListener { onClick(transaction) }
    }

    private fun HttpStatusCategory.colorInt(): Int = when (this) {
        HttpStatusCategory.SUCCESS -> Color.rgb(27, 135, 63)
        HttpStatusCategory.REDIRECT -> Color.rgb(21, 101, 192)
        HttpStatusCategory.CLIENT_ERROR -> Color.rgb(198, 40, 40)
        HttpStatusCategory.SERVER_ERROR -> Color.rgb(142, 36, 170)
        HttpStatusCategory.FAILED -> Color.rgb(109, 76, 65)
        HttpStatusCategory.PENDING -> Color.rgb(117, 117, 117)
    }
}

private fun android.content.Context.dp(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()
