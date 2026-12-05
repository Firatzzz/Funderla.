package com.funderla.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.funderla.data.models.QuickActionType
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.formatRupiah
import com.funderla.ui.theme.FunderlaTheme
import com.funderla.ui.theme.appStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickActionBottomSheet(
    actionType: QuickActionType,
    initialTitle: String = "",
    initialCategory: TransactionCategory = TransactionCategory.TRANSFER,
    currentBalance: Long,
    onDismiss: () -> Unit,
    onSubmitTransferOrPay: (title: String, amount: Long, category: TransactionCategory) -> Boolean,
    onSubmitTopUp: (amount: Long, source: String) -> Boolean,
    onSubmitRequest: (fromName: String, amount: Long, note: String) -> Boolean
) {
    val colors = FunderlaTheme.colors
    val strings = appStrings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var titleOrRecipient by remember { mutableStateOf(initialTitle) }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedTopUpSource by remember { mutableStateOf("BCA Virtual Account") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val quickAmounts = listOf(50_000L, 100_000L, 250_000L, 500_000L)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = when (actionType) {
                    QuickActionType.TRANSFER -> strings.sheetTransferTitle
                    QuickActionType.TOP_UP -> strings.sheetTopUpTitle
                    QuickActionType.BAYAR -> strings.sheetPayTitle
                    QuickActionType.MINTA -> strings.sheetRequestTitle
                },
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${strings.currentBalancePrefix} ${formatRupiah(currentBalance)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (actionType) {
                QuickActionType.TOP_UP -> {
                    Text(
                        text = strings.sourceFundLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val sources = if (strings.isEnglish) {
                            listOf("BCA Virtual Account", "Mandiri VA", "Debit Card")
                        } else {
                            listOf("BCA Virtual Account", "Mandiri VA", "Kartu Debit")
                        }
                        sources.forEach { source ->
                            FilterChip(
                                selected = selectedTopUpSource == source,
                                onClick = { selectedTopUpSource = source },
                                label = { Text(source, style = MaterialTheme.typography.bodySmall) },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
                QuickActionType.TRANSFER, QuickActionType.BAYAR, QuickActionType.MINTA -> {
                    val fieldLabel = when (actionType) {
                        QuickActionType.TRANSFER -> strings.recipientLabel
                        QuickActionType.BAYAR -> strings.merchantLabel
                        QuickActionType.MINTA -> strings.requestFromLabel
                        QuickActionType.TOP_UP -> ""
                    }
                    OutlinedTextField(
                        value = titleOrRecipient,
                        onValueChange = {
                            titleOrRecipient = it
                            errorText = null
                        },
                        label = { Text(fieldLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.divider
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (actionType == QuickActionType.BAYAR) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                TransactionCategory.BELANJA,
                                TransactionCategory.HIBURAN,
                                TransactionCategory.EDUKASI,
                                TransactionCategory.INVESTASI,
                                TransactionCategory.TRANSPORT
                            ).forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(strings.categoryLabel(cat), style = MaterialTheme.typography.bodySmall) },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.primary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() }.take(10)
                    errorText = null
                },
                label = { Text(strings.amountLabel) },
                placeholder = { Text(strings.amountPlaceholder) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.divider
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickAmounts.forEach { preset ->
                    FilterChip(
                        selected = amountText == preset.toString(),
                        onClick = {
                            amountText = preset.toString()
                            errorText = null
                        },
                        label = {
                            Text(
                                formatRupiah(preset),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primarySoft,
                            selectedLabelColor = colors.primaryDark
                        )
                    )
                }
            }

            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.danger
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            PrimaryButton(
                text = when (actionType) {
                    QuickActionType.TRANSFER -> strings.sendNow
                    QuickActionType.TOP_UP -> strings.confirmTopUp
                    QuickActionType.BAYAR -> strings.payNow
                    QuickActionType.MINTA -> strings.sendRequest
                },
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    if (amount <= 0L) {
                        errorText = strings.enterValidAmount
                        return@PrimaryButton
                    }
                    val success = when (actionType) {
                        QuickActionType.TRANSFER -> {
                            val title = if (titleOrRecipient.isBlank()) {
                                strings.sheetTransferTitle
                            } else {
                                if (strings.isEnglish) "Transfer to $titleOrRecipient" else "Transfer ke $titleOrRecipient"
                            }
                            onSubmitTransferOrPay(title, amount, TransactionCategory.TRANSFER)
                        }
                        QuickActionType.BAYAR -> {
                            val title = titleOrRecipient.ifBlank { strings.categoryLabel(selectedCategory) }
                            onSubmitTransferOrPay(title, amount, selectedCategory)
                        }
                        QuickActionType.TOP_UP -> {
                            onSubmitTopUp(amount, selectedTopUpSource)
                        }
                        QuickActionType.MINTA -> {
                            onSubmitRequest(titleOrRecipient, amount, if (strings.isEnglish) "Fund request" else "Permintaan dana")
                        }
                    }
                    if (success) {
                        onDismiss()
                    } else if (actionType != QuickActionType.TOP_UP && actionType != QuickActionType.MINTA && amount > currentBalance) {
                        errorText = strings.insufficientBalance
                    }
                }
            )
        }
    }
}
