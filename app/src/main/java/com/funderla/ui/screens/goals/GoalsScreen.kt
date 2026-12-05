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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.funderla.data.models.AppState
import com.funderla.data.models.Goal
import com.funderla.data.models.GoalColor
import com.funderla.data.models.formatRupiah
import com.funderla.ui.components.FunderlaCard
import com.funderla.ui.components.FunderlaTopBar
import com.funderla.ui.components.GoalProgressRow
import com.funderla.ui.components.PrimaryButton
import com.funderla.ui.theme.FunderlaRadius
import com.funderla.ui.theme.FunderlaTheme
import com.funderla.ui.theme.appStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalsScreen(
    state: AppState,
    onAddFundToGoal: (goalId: String, amount: Long) -> Boolean,
    onAddNewGoal: (title: String, targetAmount: Long, isShared: Boolean, color: GoalColor) -> Boolean,
    onDeleteGoal: (goalId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    val strings = appStrings
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAllGoals by remember { mutableStateOf(false) }
    var selectedGoalForTopUp by remember { mutableStateOf<Goal?>(null) }
    var goalToDelete by remember { mutableStateOf<Goal?>(null) }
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
        FunderlaTopBar(title = strings.goalsTitle)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 2. Scrollable top chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val tabs = listOf(strings.tabSavingsGoals, strings.tabSharedGoals)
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
                                text = strings.emptyGoalsText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = strings.emptyGoalsSubtext,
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
                        goal.title.contains("Darurat", ignoreCase = true) ||
                            goal.title.contains("Emergency", ignoreCase = true) -> Icons.Rounded.Shield
                        goal.title.contains("Liburan", ignoreCase = true) ||
                            goal.title.contains("Holiday", ignoreCase = true) ||
                            goal.title.contains("Vacation", ignoreCase = true) -> Icons.Rounded.FlightTakeoff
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

            // Add Target button
            item {
                PrimaryButton(
                    text = strings.addNewGoalButton,
                    trailingIcon = Icons.Rounded.Add,
                    onClick = { showAddGoalSheet = true }
                )
            }

            // Secondary button
            item {
                OutlinedButton(
                    onClick = { showAllGoals = !showAllGoals },
                    shape = RoundedCornerShape(FunderlaRadius.Button),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = if (showAllGoals) strings.showByCategoryButton else strings.showAllGoalsButton,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    goalToDelete?.let { goal ->
        AlertDialog(
            onDismissRequest = { goalToDelete = null },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = strings.deleteGoalDialogTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = strings.deleteGoalDialogMessage(goal.title),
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
                    Text(strings.delete, color = colors.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToDelete = null }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        )
    }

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
                    text = "${strings.addGoalFundTitlePrefix} ${goal.title}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.goalProgressSummary(
                        formatRupiah(goal.savedAmount),
                        formatRupiah(goal.targetAmount),
                        formatRupiah(state.balance)
                    ),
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
                    label = { Text(strings.additionalAmountLabel) },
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
                    text = strings.addGoalFundButton,
                    onClick = {
                        val amount = amountText.toLongOrNull() ?: 0L
                        if (amount <= 0L) {
                            errorText = strings.enterValidAmount
                        } else if (onAddFundToGoal(goal.id, amount)) {
                            selectedGoalForTopUp = null
                        } else if (amount > state.balance) {
                            errorText = strings.insufficientBalance
                        }
                    }
                )
            }
        }
    }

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
                    text = strings.createGoalTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isSharedTarget,
                        onClick = { isSharedTarget = false },
                        label = { Text(strings.tabSavingsGoals) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = isSharedTarget,
                        onClick = { isSharedTarget = true },
                        label = { Text(strings.tabSharedGoals) },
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
                    label = { Text(strings.goalNameLabel) },
                    placeholder = { Text(strings.goalNamePlaceholder) },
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
                    label = { Text(strings.goalTargetLabel) },
                    placeholder = { Text(strings.goalTargetPlaceholder) },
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
                        GoalColor.PINK to strings.colorPink,
                        GoalColor.YELLOW to strings.colorYellow,
                        GoalColor.LIGHT_BLUE to strings.colorLightBlue,
                        GoalColor.TEAL to strings.colorTeal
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
                    text = strings.saveGoalButton,
                    onClick = {
                        val target = targetText.toLongOrNull() ?: 0L
                        if (title.isBlank() || target <= 0L) {
                            errorText = strings.goalValidationError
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
