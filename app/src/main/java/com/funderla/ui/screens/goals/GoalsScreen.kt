package com.funderla.ui.screens.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.funderla.data.models.AppState
import com.funderla.data.models.Goal
import com.funderla.data.models.GoalColor
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.formatRupiah
import com.funderla.ui.components.FunderlaCard
import com.funderla.ui.components.FunderlaTopBar
import com.funderla.ui.components.GoalProgressRow
import com.funderla.ui.components.PrimaryButton
import com.funderla.ui.theme.FunderlaRadius
import com.funderla.ui.theme.FunderlaTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalsScreen(
    state: AppState,
    onAddFundToGoal: (goalId: String, amount: Long) -> Boolean,
    onAddNewGoal: (title: String, targetAmount: Long, isShared: Boolean, color: GoalColor) -> Boolean,
    onDeleteGoal: (goalId: String) -> Unit,
    onInvestMutualFund: (title: String, amount: Long, category: TransactionCategory) -> Boolean,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Target Tabungan, 1 = Tabungan Bersama
    var showAllGoals by remember { mutableStateOf(false) }
    var selectedGoalForTopUp by remember { mutableStateOf<Goal?>(null) }
    var goalToDelete by remember { mutableStateOf<Goal?>(null) }
    var showInvestSheet by remember { mutableStateOf(false) }
    var showAddGoalSheet by remember { mutableStateOf(false) }

    val displayedGoals = when {
        showAllGoals -> state.goals + state.sharedGoals
        selectedTab == 0 -> state.goals
        else -> state.sharedGoals
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        FunderlaTopBar(title = "Target Finansial")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 2. Scrollable top chips: Target Tabungan & Tabungan Bersama
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val tabs = listOf("Target Tabungan", "Tabungan Bersama")
                    tabs.forEachIndexed { idx, label ->
                        val active = !showAllGoals && selectedTab == idx
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(CircleShape)
                                .clickable {
                                    selectedTab = idx
                                    showAllGoals = false
                                },
                            shape = CircleShape,
                            color = if (active) colors.primary else colors.surface,
                            shadowElevation = if (active) 2.dp else 1.dp
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 3. Goals list or empty state
            if (displayedGoals.isEmpty()) {
                item {
                    FunderlaCard(modifier = Modifier.fillMaxWidth(), elevation = 1.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Belum ada riwayat target finansial.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Tekan \"Tambah Target Baru\" di bawah untuk memulai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(displayedGoals, key = { it.id }) { goal ->
                    val icon = when {
                        goal.title.contains("Laptop", ignoreCase = true) -> Icons.Rounded.Laptop
                        goal.title.contains("Darurat", ignoreCase = true) -> Icons.Rounded.Shield
                        goal.title.contains("Liburan", ignoreCase = true) -> Icons.Rounded.FlightTakeoff
                        goal.isShared -> Icons.Rounded.Group
                        else -> Icons.Rounded.Savings
                    }
                    GoalProgressRow(
                        goal = goal,
                        icon = icon,
                        onClick = { selectedGoalForTopUp = goal },
                        onDeleteClick = { goalToDelete = goal }
                    )
                }
            }

            // Always available Add Target button
            item {
                PrimaryButton(
                    text = "Tambah Target Baru",
                    trailingIcon = Icons.Rounded.Add,
                    onClick = { showAddGoalSheet = true }
                )
            }

            // 4. Dark green Reksa Dana card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(FunderlaRadius.Card))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.greenInvest, colors.greenInvestDark)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Investasi Masa Depan – Reksa Dana",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pertumbuhan aset +12,5% per tahun",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "+12,5% / thn",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Button(
                                onClick = { showInvestSheet = true },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = colors.greenInvestDark
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                            ) {
                                Text(
                                    text = "Mulai Sekarang",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Secondary button "Lihat Semua Target"
            item {
                OutlinedButton(
                    onClick = { showAllGoals = !showAllGoals },
                    shape = RoundedCornerShape(FunderlaRadius.Button),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = if (showAllGoals) "Tampilkan Per Kategori" else "Lihat Semua Target",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Delete goal confirmation dialog
    goalToDelete?.let { goal ->
        AlertDialog(
            onDismissRequest = { goalToDelete = null },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Hapus Target?",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Target \"${goal.title}\" akan dihapus dari daftar target finansial.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteGoal(goal.id)
                        goalToDelete = null
                    }
                ) {
                    Text("Hapus", color = colors.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToDelete = null }) {
                    Text("Batal", color = colors.textSecondary)
                }
            }
        )
    }

    // Bottom sheet: Tambah Dana Target
    selectedGoalForTopUp?.let { goal ->
        var amountText by remember { mutableStateOf("250000") }
        var errorText by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { selectedGoalForTopUp = null },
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
                    text = "Tambah Dana: ${goal.title}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Terkumpul ${formatRupiah(goal.savedAmount)} dari ${formatRupiah(goal.targetAmount)} · Saldo: ${formatRupiah(state.balance)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { ch -> ch.isDigit() }.take(10)
                        errorText = null
                    },
                    label = { Text("Nominal Tambahan (Rp)") },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(100_000L, 250_000L, 500_000L).forEach { preset ->
                        FilterChip(
                            selected = amountText == preset.toString(),
                            onClick = {
                                amountText = preset.toString()
                                errorText = null
                            },
                            label = { Text(formatRupiah(preset), style = MaterialTheme.typography.bodySmall) },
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
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                PrimaryButton(
                    text = "Tambah Dana Target",
                    onClick = {
                        val amount = amountText.toLongOrNull() ?: 0L
                        if (amount <= 0L) {
                            errorText = "Masukkan nominal valid"
                        } else if (onAddFundToGoal(goal.id, amount)) {
                            selectedGoalForTopUp = null
                        } else if (amount > state.balance) {
                            errorText = "Saldo tidak cukup"
                        }
                    }
                )
            }
        }
    }

    // Bottom sheet: Mulai Investasi Reksa Dana
    if (showInvestSheet) {
        var investAmount by remember { mutableStateOf("500000") }
        var errorText by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showInvestSheet = false },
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
                    text = "Investasi Reksa Dana",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Estimasi imbal hasil +12,5% per tahun · Saldo: ${formatRupiah(state.balance)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = investAmount,
                    onValueChange = {
                        investAmount = it.filter { c -> c.isDigit() }.take(10)
                        errorText = null
                    },
                    label = { Text("Nominal Investasi (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = errorText!!, style = MaterialTheme.typography.bodySmall, color = colors.danger)
                }
                Spacer(modifier = Modifier.height(16.dp))
                PrimaryButton(
                    text = "Investasi Sekarang",
                    containerColor = colors.greenInvest,
                    onClick = {
                        val amt = investAmount.toLongOrNull() ?: 0L
                        if (amt <= 0L) {
                            errorText = "Masukkan nominal valid"
                        } else if (onInvestMutualFund("Investasi Reksa Dana", amt, TransactionCategory.INVESTASI)) {
                            showInvestSheet = false
                        } else if (amt > state.balance) {
                            errorText = "Saldo tidak cukup"
                        }
                    }
                )
            }
        }
    }

    // Bottom sheet: Buat Target Baru
    if (showAddGoalSheet) {
        var title by remember { mutableStateOf("") }
        var targetText by remember { mutableStateOf("") }
        var isSharedTarget by remember { mutableStateOf(selectedTab == 1) }
        var selectedColor by remember { mutableStateOf(GoalColor.PINK) }
        var errorText by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showAddGoalSheet = false },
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
                    text = "Buat Target Baru",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isSharedTarget,
                        onClick = { isSharedTarget = false },
                        label = { Text("Target Tabungan") },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = isSharedTarget,
                        onClick = { isSharedTarget = true },
                        label = { Text("Tabungan Bersama") },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorText = null
                    },
                    label = { Text("Nama Target") },
                    placeholder = { Text("Contoh: Beli Laptop Baru") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = targetText,
                    onValueChange = {
                        targetText = it.filter { c -> c.isDigit() }.take(10)
                        errorText = null
                    },
                    label = { Text("Nominal Target (Rp)") },
                    placeholder = { Text("Contoh: 5000000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        GoalColor.PINK to "Merah Muda",
                        GoalColor.YELLOW to "Kuning",
                        GoalColor.LIGHT_BLUE to "Biru Muda",
                        GoalColor.TEAL to "Toska"
                    ).forEach { (gColor, label) ->
                        FilterChip(
                            selected = selectedColor == gColor,
                            onClick = { selectedColor = gColor },
                            label = { Text(label, style = MaterialTheme.typography.bodySmall) },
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
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                PrimaryButton(
                    text = "Simpan Target",
                    onClick = {
                        val target = targetText.toLongOrNull() ?: 0L
                        if (title.isBlank() || target <= 0L) {
                            errorText = "Isi nama target dan nominal yang valid"
                        } else if (onAddNewGoal(title, target, isSharedTarget, selectedColor)) {
                            selectedTab = if (isSharedTarget) 1 else 0
                            showAllGoals = false
                            showAddGoalSheet = false
                        }
                    }
                )
            }
        }
    }
}
