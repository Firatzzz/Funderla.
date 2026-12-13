package com.funderla.ui.screens.stats

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.funderla.data.MockRepository
import com.funderla.data.models.AppState
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.dailySpendingBars
import com.funderla.data.models.dayOfMonth
import com.funderla.data.models.formatRupiah
import com.funderla.data.models.occurredAtMillis
import com.funderla.export.PdfExportHelper
import com.funderla.ui.components.FunderlaCard
import com.funderla.ui.components.FunderlaTopBar
import com.funderla.ui.components.TransactionRow
import com.funderla.ui.components.pressScaleEffect
import com.funderla.ui.theme.FunderlaRadius
import com.funderla.ui.theme.FunderlaTheme
import com.funderla.ui.theme.appStrings
import java.util.Locale
import kotlin.math.roundToInt

private data class StatsCategoryFilter(
    val category: TransactionCategory,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun StatsScreen(
    state: AppState,
    onBack: () -> Unit,
    onSelectMonth: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    val strings = appStrings
    val context = LocalContext.current
    var monthMenuExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<TransactionCategory?>(null) }
    var selectedBarIndex by remember(state.selectedMonth) { mutableIntStateOf(0) }
    var chartAnimated by remember { mutableStateOf(false) }

    val monthTransactions = remember(state.transactions, state.selectedMonth) {
        state.transactions
            .filter { it.month == state.selectedMonth }
            .sortedByDescending { it.occurredAtMillis() }
    }

    val chartTransactions = remember(monthTransactions, selectedCategory) {
        if (selectedCategory == null) {
            monthTransactions
        } else {
            monthTransactions.filter { it.category == selectedCategory }
        }
    }

    val monthlyTotal = remember(monthTransactions) {
        monthTransactions.filter { it.isExpense }.sumOf { it.amount }
    }

    val bars = remember(chartTransactions, state.selectedMonth, strings.isEnglish) {
        dailySpendingBars(chartTransactions, state.selectedMonth, english = strings.isEnglish)
    }

    val activeSpendingDayCount = remember(chartTransactions, state.selectedMonth) {
        chartTransactions
            .filter { it.month == state.selectedMonth && it.isExpense && it.amount > 0L }
            .map { it.dayOfMonth() }
            .distinct()
            .size
    }
    val isChartTruncated = activeSpendingDayCount > bars.size

    val filteredTransactions = remember(monthTransactions, selectedCategory) {
        monthTransactions.filter { tx -> selectedCategory == null || tx.category == selectedCategory }
    }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            val ok = PdfExportHelper.writeTransactionsPdf(
                context = context,
                outputUri = uri,
                userName = state.settings.userName,
                balance = state.balance,
                selectedMonth = state.selectedMonth,
                monthlySpending = filteredTransactions.filter { it.isExpense }.sumOf { it.amount },
                transactions = filteredTransactions,
                language = state.settings.language
            )
            onShowMessage(if (ok) strings.exportPdfSuccess else strings.exportPdfError)
        }
    }

    LaunchedEffect(state.selectedMonth, bars) {
        selectedBarIndex = bars.lastIndex.coerceAtLeast(0)
        chartAnimated = false
        chartAnimated = true
    }

    val chartReveal by animateFloatAsState(
        targetValue = if (chartAnimated) 1f else 0f,
        animationSpec = tween(durationMillis = 750),
        label = "chart_reveal"
    )

    val categoryFilters = listOf(
        StatsCategoryFilter(TransactionCategory.BELANJA, Icons.Rounded.ShoppingBag, colors.pink),
        StatsCategoryFilter(TransactionCategory.EDUKASI, Icons.Rounded.School, colors.yellow),
        StatsCategoryFilter(TransactionCategory.HIBURAN, Icons.Rounded.Celebration, colors.teal),
        StatsCategoryFilter(TransactionCategory.INVESTASI, Icons.Rounded.TrendingUp, colors.lightBlue)
    )

    val hasAnySpendingData = bars.any { it.amount > 0L }
    val maxBarAmount = (bars.maxOfOrNull { it.amount } ?: 1L).coerceAtLeast(1L)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        FunderlaTopBar(
            title = strings.statsTitle,
            onBackClick = onBack,
            trailingContent = {
                FilledTonalButton(
                    onClick = {
                        val fileName = "Funderla_Transaksi_${state.selectedMonth}.pdf"
                        pdfExportLauncher.launch(fileName)
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = strings.exportPdfButton,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.exportPdfButton,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 2. Dark purple spending card with month dropdown
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(FunderlaRadius.Card))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.primaryDark, colors.primary)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.monthlySpendingLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.86f)
                            )

                            Box {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.glassOverlay,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clip(CircleShape)
                                        .clickable { monthMenuExpanded = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = strings.monthDisplay(state.selectedMonth),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = strings.monthDisplay(state.selectedMonth),
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = monthMenuExpanded,
                                    onDismissRequest = { monthMenuExpanded = false }
                                ) {
                                    MockRepository.availableMonths.forEach { month ->
                                        DropdownMenuItem(
                                            text = { Text(strings.monthDisplay(month)) },
                                            onClick = {
                                                monthMenuExpanded = false
                                                onSelectMonth(month)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = formatRupiah(monthlyTotal),
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3. 4 Category round filter icons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    categoryFilters.forEach { item ->
                        val isSelected = selectedCategory == item.category
                        val interaction = remember { MutableInteractionSource() }
                        val label = strings.categoryLabel(item.category)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .pressScaleEffect(interaction)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null
                                ) {
                                    selectedCategory = if (isSelected) null else item.category
                                }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .border(2.5.dp, colors.primary, CircleShape)
                                                .padding(3.dp)
                                        } else Modifier
                                    )
                                    .clip(CircleShape)
                                    .background(item.color),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = label,
                                    tint = Color(0xFF1E1233),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isSelected) colors.primary else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // 4. Daily spending bar chart, grouped by real transaction days
            item {
                FunderlaCard(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        val selectedBar = bars.getOrNull(selectedBarIndex)
                        Text(
                            text = strings.spendingChartTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = buildString {
                                append(strings.chartDailyHint)
                                if (isChartTruncated) {
                                    append(" · ")
                                    append(strings.chartTruncatedNote(bars.size))
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )

                        if (hasAnySpendingData && selectedBar != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = colors.primarySoft.copy(alpha = if (colors.isDark) 0.35f else 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (selectedBar.weekdayLabel.isBlank()) {
                                                "${strings.chartDayPrefix} ${selectedBar.dateLabel}"
                                            } else {
                                                "${selectedBar.weekdayLabel}, ${selectedBar.dateLabel}"
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (colors.isDark) colors.textPrimary else colors.primaryDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = strings.chartDayTotalLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formatRupiah(selectedBar.amount),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (colors.isDark) colors.textPrimary else colors.primaryDark,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (!hasAnySpendingData) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (selectedCategory != null) {
                                        "${strings.emptySpendingMonth} ${strings.monthDisplay(state.selectedMonth)} (${strings.categoryLabel(selectedCategory!!)})."
                                    } else {
                                        "${strings.emptySpendingMonth} ${strings.monthDisplay(state.selectedMonth)}."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(172.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(46.dp)
                                        .fillMaxHeight(),
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = compactRupiah(maxBarAmount, strings.isEnglish),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = colors.textSecondary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = compactRupiah((maxBarAmount / 2L).coerceAtLeast(1L), strings.isEnglish),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = colors.textSecondary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "0",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = colors.textSecondary,
                                        maxLines = 1
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val chartWidth = size.width
                                        val chartHeight = size.height
                                        val verticalInset = 12.dp.toPx()
                                        val usableHeight = (chartHeight - verticalInset * 2f).coerceAtLeast(1f)
                                        val segmentWidth = chartWidth / bars.size.coerceAtLeast(1)

                                        fun pointFor(index: Int, amount: Long): Offset {
                                            val fraction = (amount.toFloat() / maxBarAmount.toFloat()).coerceIn(0f, 1f)
                                            return Offset(
                                                x = segmentWidth * (index + 0.5f),
                                                y = verticalInset + usableHeight * (1f - fraction)
                                            )
                                        }

                                        val points = bars.mapIndexed { index, point ->
                                            pointFor(index, point.amount)
                                        }

                                        // Subtle guides at 0%, 50%, and 100% of the maximum.
                                        repeat(3) { lineIndex ->
                                            val guideY = verticalInset + usableHeight * (lineIndex / 2f)
                                            drawLine(
                                                color = colors.divider,
                                                start = Offset(0f, guideY),
                                                end = Offset(chartWidth, guideY),
                                                strokeWidth = 1.dp.toPx()
                                            )
                                        }

                                        if (points.isNotEmpty()) {
                                            val linePath = Path()
                                            if (points.size == 1) {
                                                linePath.moveTo(0f, points.first().y)
                                                linePath.lineTo(chartWidth, points.first().y)
                                            } else {
                                                linePath.moveTo(points.first().x, points.first().y)
                                                for (index in 1 until points.size) {
                                                    val previous = points[index - 1]
                                                    val current = points[index]
                                                    val middleX = (previous.x + current.x) / 2f
                                                    linePath.cubicTo(
                                                        middleX,
                                                        previous.y,
                                                        middleX,
                                                        current.y,
                                                        current.x,
                                                        current.y
                                                    )
                                                }
                                            }

                                            val areaPath = Path().apply {
                                                if (points.size == 1) {
                                                    moveTo(0f, points.first().y)
                                                    lineTo(chartWidth, points.first().y)
                                                    lineTo(chartWidth, chartHeight)
                                                    lineTo(0f, chartHeight)
                                                } else {
                                                    addPath(linePath)
                                                    lineTo(points.last().x, chartHeight)
                                                    lineTo(points.first().x, chartHeight)
                                                }
                                                close()
                                            }

                                            clipRect(right = chartWidth * chartReveal) {
                                                drawPath(
                                                    path = areaPath,
                                                    brush = Brush.verticalGradient(
                                                        colors = listOf(
                                                            colors.primary.copy(alpha = 0.30f),
                                                            colors.primary.copy(alpha = 0.02f)
                                                        ),
                                                        startY = verticalInset,
                                                        endY = chartHeight
                                                    )
                                                )
                                                drawPath(
                                                    path = linePath,
                                                    color = if (colors.isDark) colors.primarySoft else colors.primary,
                                                    style = Stroke(
                                                        width = 2.5.dp.toPx(),
                                                        cap = StrokeCap.Round
                                                    )
                                                )

                                                points.forEachIndexed { index, point ->
                                                    val isActive = index == selectedBarIndex
                                                    if (isActive) {
                                                        drawLine(
                                                            color = colors.primary.copy(alpha = 0.25f),
                                                            start = Offset(point.x, point.y),
                                                            end = Offset(point.x, chartHeight),
                                                            strokeWidth = 1.dp.toPx()
                                                        )
                                                        drawCircle(
                                                            color = colors.surface,
                                                            radius = 6.5.dp.toPx(),
                                                            center = point
                                                        )
                                                        drawCircle(
                                                            color = if (colors.isDark) colors.primarySoft else colors.primaryDark,
                                                            radius = 4.5.dp.toPx(),
                                                            center = point
                                                        )
                                                    } else {
                                                        drawCircle(
                                                            color = colors.surface,
                                                            radius = 4.5.dp.toPx(),
                                                            center = point
                                                        )
                                                        drawCircle(
                                                            color = if (colors.isDark) colors.primarySoft else colors.primary,
                                                            radius = 3.dp.toPx(),
                                                            center = point
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Equal-width transparent tap targets aligned with each point.
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        bars.forEachIndexed { index, _ ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clickable { selectedBarIndex = index }
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.width(54.dp))
                                bars.forEachIndexed { index, point ->
                                    val isActive = index == selectedBarIndex
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedBarIndex = index },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = point.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 10.sp
                                            ),
                                            color = if (isActive) colors.primary else colors.textPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = point.weekdayLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                            color = colors.textSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Recent transactions list
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory != null) {
                            "${strings.transactionsFilterPrefix} ${strings.categoryLabel(selectedCategory!!)}"
                        } else {
                            strings.recentTransactionsTitle
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    if (selectedCategory != null) {
                        Text(
                            text = strings.showAll,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedCategory = null }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (filteredTransactions.isEmpty()) {
                item {
                    FunderlaCard(modifier = Modifier.fillMaxWidth(), elevation = 1.dp) {
                        Text(
                            text = strings.emptyTransactions,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(filteredTransactions, key = { it.id }) { tx ->
                    val (icon, bg) = categoryStyle(tx.category)
                    TransactionRow(
                        transaction = tx,
                        icon = icon,
                        iconBackground = bg
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun categoryStyle(category: TransactionCategory): Pair<ImageVector, Color> {
    val colors = FunderlaTheme.colors
    return when (category) {
        TransactionCategory.BELANJA -> Icons.Rounded.ShoppingBag to colors.pink
        TransactionCategory.EDUKASI -> Icons.Rounded.School to colors.yellow
        TransactionCategory.HIBURAN -> Icons.Rounded.Celebration to colors.teal
        TransactionCategory.INVESTASI -> Icons.Rounded.TrendingUp to colors.lightBlue
        TransactionCategory.TRANSPORT -> Icons.Rounded.DirectionsCar to colors.teal
        TransactionCategory.TAGIHAN -> Icons.Rounded.ReceiptLong to colors.lightBlue
        TransactionCategory.TRANSFER -> Icons.Rounded.SwapHoriz to colors.yellow
        TransactionCategory.TOP_UP -> Icons.Rounded.AddCard to colors.teal
    }
}

/** Short currency label for the chart, e.g. 9500 -> "9,5rb", 165500 -> "166rb". */
private fun compactRupiah(amount: Long, english: Boolean): String {
    val abs = kotlin.math.abs(amount)
    if (abs < 1_000L) return abs.toString()

    val locale = if (english) Locale.US else Locale("id", "ID")
    fun trimDecimal(value: String): String = value.trimEnd('0').trimEnd('.', ',')

    return if (abs < 1_000_000L) {
        val thousands = abs / 1_000.0
        val text = if (thousands >= 100.0) {
            thousands.roundToInt().toString()
        } else {
            trimDecimal(String.format(locale, "%.1f", thousands))
        }
        if (english) "${text}k" else "${text}rb"
    } else {
        val millions = abs / 1_000_000.0
        val text = if (millions >= 10.0) {
            millions.roundToInt().toString()
        } else {
            trimDecimal(String.format(locale, "%.1f", millions))
        }
        if (english) "${text}M" else "${text}jt"
    }
}
