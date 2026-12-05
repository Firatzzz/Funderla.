package com.funderla.ui.screens.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.funderla.data.models.AppState
import com.funderla.data.models.Bill
import com.funderla.data.models.QuickActionType
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.formatRupiah
import com.funderla.ui.components.BillRow
import com.funderla.ui.components.FunderlaCard
import com.funderla.ui.components.PrimaryButton
import com.funderla.ui.components.PromoPhoneCoinIllustration
import com.funderla.ui.components.QuickActionBottomSheet
import com.funderla.ui.components.ServiceGridItem
import com.funderla.ui.theme.FunderlaTheme

private data class ServiceItem(
    val label: String,
    val icon: ImageVector,
    val pastelColor: Color,
    val category: TransactionCategory
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    state: AppState,
    onAddBill: (title: String, dueDate: String, amount: Long, serviceName: String) -> Boolean,
    onDeleteBill: (String) -> Unit,
    onPayBill: (String) -> Boolean,
    onTransferOrPay: (String, Long, TransactionCategory) -> Boolean,
    onTopUp: (Long, String) -> Boolean,
    onRequestMoney: (String, Long, String) -> Boolean,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var onlyUnpaidBills by remember { mutableStateOf(false) }
    var billToConfirm by remember { mutableStateOf<Bill?>(null) }
    var billToDelete by remember { mutableStateOf<Bill?>(null) }
    var showAddBillSheet by remember { mutableStateOf(false) }
    var showNewTransactionSheet by remember { mutableStateOf(false) }
    var prefilledServiceTitle by remember { mutableStateOf("") }
    var prefilledServiceCategory by remember { mutableStateOf(TransactionCategory.BELANJA) }

    val services = listOf(
        ServiceItem("Listrik", Icons.Rounded.Bolt, colors.yellow, TransactionCategory.TAGIHAN),
        ServiceItem("Pulsa", Icons.Rounded.Smartphone, colors.lightBlue, TransactionCategory.TAGIHAN),
        ServiceItem("Air", Icons.Rounded.WaterDrop, colors.teal, TransactionCategory.TAGIHAN),
        ServiceItem("Makanan", Icons.Rounded.Restaurant, colors.pink, TransactionCategory.BELANJA),
        ServiceItem("Hiburan", Icons.Rounded.Movie, colors.primarySoft, TransactionCategory.HIBURAN),
        ServiceItem("BPJS", Icons.Rounded.HealthAndSafety, colors.teal, TransactionCategory.TAGIHAN),
        ServiceItem("Internet", Icons.Rounded.Wifi, colors.lightBlue, TransactionCategory.TAGIHAN),
        ServiceItem("Lainnya", Icons.Rounded.GridView, colors.yellow.copy(alpha = 0.8f), TransactionCategory.BELANJA)
    )

    val filteredServices = remember(searchQuery, services) {
        if (searchQuery.isBlank()) services
        else services.filter { it.label.contains(searchQuery.trim(), ignoreCase = true) }
    }

    val filteredBills = remember(state.bills, searchQuery, onlyUnpaidBills) {
        state.bills.filter { bill ->
            val queryMatch = searchQuery.isBlank() || bill.title.contains(searchQuery.trim(), ignoreCase = true)
            val statusMatch = !onlyUnpaidBills || !bill.isPaid
            queryMatch && statusMatch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Search bar with filter button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Pencarian Kategori",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Cari kategori",
                            tint = colors.textSecondary
                        )
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface,
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.divider
                    ),
                    modifier = Modifier.weight(1f)
                )

                FilledTonalIconButton(
                    onClick = { onlyUnpaidBills = !onlyUnpaidBills },
                    modifier = Modifier.size(50.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (onlyUnpaidBills) colors.primary else colors.surface,
                        contentColor = if (onlyUnpaidBills) Color.White else colors.textPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterList,
                        contentDescription = "Filter tagihan belum dibayar"
                    )
                }
            }
        }

        // 2. Promo banner
        item {
            FunderlaCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = colors.primarySoft,
                elevation = 1.dp,
                onClick = {
                    prefilledServiceTitle = "Promo Transaksi Pertama"
                    prefilledServiceCategory = TransactionCategory.BELANJA
                    showNewTransactionSheet = true
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hemat 20% untuk transaksi pertamamu!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (colors.isDark) colors.textPrimary else colors.primaryDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Berlaku untuk pembayaran tagihan & layanan pilihan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (colors.isDark) colors.textSecondary else colors.primaryDark.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    PromoPhoneCoinIllustration(modifier = Modifier.size(68.dp))
                }
            }
        }

        // 3. Service Grid 4x2
        item {
            FunderlaCard(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val rows = filteredServices.chunked(4)
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { svc ->
                                ServiceGridItem(
                                    label = svc.label,
                                    icon = svc.icon,
                                    pastelColor = svc.pastelColor,
                                    onClick = {
                                        prefilledServiceTitle = "Bayar ${svc.label}"
                                        prefilledServiceCategory = svc.category
                                        showNewTransactionSheet = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 4. Active Bills header + Add Bill button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daftar Tagihan Aktif",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    if (onlyUnpaidBills) {
                        Text(
                            text = "Filter: Belum Dibayar",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary
                        )
                    }
                }
                FilledTonalButton(
                    onClick = { showAddBillSheet = true },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tambah Tagihan",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        if (filteredBills.isEmpty()) {
            item {
                FunderlaCard(modifier = Modifier.fillMaxWidth(), elevation = 1.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Belum ada tagihan aktif.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        TextButton(onClick = { showAddBillSheet = true }) {
                            Text(
                                text = "+ Tambah Tagihan Baru",
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        } else {
            items(filteredBills, key = { it.id }) { bill ->
                val (icon, bg) = when (bill.serviceName) {
                    "Listrik" -> Icons.Rounded.Bolt to colors.yellow
                    "Air" -> Icons.Rounded.WaterDrop to colors.teal
                    "BPJS" -> Icons.Rounded.HealthAndSafety to colors.teal
                    "Internet" -> Icons.Rounded.Wifi to colors.lightBlue
                    "Pulsa" -> Icons.Rounded.Smartphone to colors.lightBlue
                    else -> Icons.Rounded.ReceiptLong to colors.primarySoft
                }
                BillRow(
                    bill = bill,
                    icon = icon,
                    iconBackground = bg,
                    onClick = {
                        if (bill.isPaid) {
                            onPayBill(bill.id)
                        } else {
                            billToConfirm = bill
                        }
                    },
                    onDeleteClick = { billToDelete = bill }
                )
            }
        }

        // 5. Bottom button "Tambah Transaksi Baru"
        item {
            PrimaryButton(
                text = "Tambah Transaksi Baru",
                onClick = {
                    prefilledServiceTitle = ""
                    prefilledServiceCategory = TransactionCategory.BELANJA
                    showNewTransactionSheet = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    billToConfirm?.let { bill ->
        AlertDialog(
            onDismissRequest = { billToConfirm = null },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Bayar ${bill.title}?",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Nominal sebesar ${formatRupiah(bill.amount)} akan dipotong dari saldo Anda (${formatRupiah(state.balance)}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onPayBill(bill.id)
                        billToConfirm = null
                    }
                ) {
                    Text("Bayar Sekarang", color = colors.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { billToConfirm = null }) {
                    Text("Batal", color = colors.textSecondary)
                }
            }
        )
    }

    billToDelete?.let { bill ->
        AlertDialog(
            onDismissRequest = { billToDelete = null },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Hapus Tagihan?",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Tagihan \"${bill.title}\" akan dihapus dari daftar tagihan aktif.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteBill(bill.id)
                        billToDelete = null
                    }
                ) {
                    Text("Hapus", color = colors.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { billToDelete = null }) {
                    Text("Batal", color = colors.textSecondary)
                }
            }
        )
    }

    if (showAddBillSheet) {
        var billTitle by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf("25 Des 2026") }
        var amountText by remember { mutableStateOf("") }
        var selectedService by remember { mutableStateOf("Listrik") }
        var errorText by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showAddBillSheet = false },
            containerColor = colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "Tambah Tagihan Aktif",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Listrik", "Air", "BPJS", "Internet", "Pulsa", "Tagihan").forEach { svc ->
                        FilterChip(
                            selected = selectedService == svc,
                            onClick = {
                                selectedService = svc
                                if (billTitle.isBlank()) {
                                    billTitle = "Tagihan $svc"
                                }
                            },
                            label = { Text(svc, style = MaterialTheme.typography.bodySmall) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = billTitle,
                    onValueChange = {
                        billTitle = it
                        errorText = null
                    },
                    label = { Text("Nama Tagihan") },
                    placeholder = { Text("Contoh: Tagihan Listrik") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Tanggal Tenggat") },
                    placeholder = { Text("Contoh: 10 Des 2026") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { ch -> ch.isDigit() }.take(10)
                        errorText = null
                    },
                    label = { Text("Nominal Tagihan (Rp)") },
                    placeholder = { Text("Contoh: 120000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                PrimaryButton(
                    text = "Simpan Tagihan",
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (billTitle.isBlank() || amt <= 0L) {
                            errorText = "Isi nama tagihan dan nominal yang valid"
                        } else if (onAddBill(billTitle, dueDate, amt, selectedService)) {
                            showAddBillSheet = false
                        }
                    }
                )
            }
        }
    }

    if (showNewTransactionSheet) {
        QuickActionBottomSheet(
            actionType = QuickActionType.BAYAR,
            initialTitle = prefilledServiceTitle,
            initialCategory = prefilledServiceCategory,
            currentBalance = state.balance,
            onDismiss = { showNewTransactionSheet = false },
            onSubmitTransferOrPay = onTransferOrPay,
            onSubmitTopUp = onTopUp,
            onSubmitRequest = onRequestMoney
        )
    }
}
