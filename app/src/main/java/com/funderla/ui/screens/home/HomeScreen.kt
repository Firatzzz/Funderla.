package com.funderla.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.funderla.data.models.AppState
import com.funderla.data.models.QuickActionType
import com.funderla.data.models.TransactionCategory
import com.funderla.ui.components.CategoryIcon
import com.funderla.ui.components.ClayBillsIllustration
import com.funderla.ui.components.ClayInvestmentIllustration
import com.funderla.ui.components.ClaySavingsIllustration
import com.funderla.ui.components.FunderlaCard
import com.funderla.ui.components.GradientBalanceCard
import com.funderla.ui.components.PinSetupBottomSheet
import com.funderla.ui.components.PinVerifyBottomSheet
import com.funderla.ui.components.PrimaryButton
import com.funderla.ui.components.QuickActionBottomSheet
import com.funderla.ui.components.QuickActionButton
import com.funderla.ui.components.SettingToggleRow
import com.funderla.ui.components.VerifiedAvatar
import com.funderla.ui.components.pressScaleEffect
import com.funderla.ui.theme.FunderlaRadius
import com.funderla.ui.theme.FunderlaTheme
import com.funderla.ui.theme.appStrings
import java.util.Calendar

private data class HomeFeatureCard(
    val title: String,
    val subtitle: String,
    val tint: Color,
    val targetTabRoute: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: AppState,
    onToggleBalanceHidden: () -> Unit,
    onOpenProfileSetup: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    onTransferOrPay: (String, Long, TransactionCategory) -> Boolean,
    onTopUp: (Long, String) -> Boolean,
    onRequestMoney: (String, Long, String) -> Boolean,
    onMarkNotificationsRead: () -> Unit,
    onToggleNotifications: () -> Unit,
    onSavePin: (String) -> Boolean,
    onVerifyPin: (String) -> Boolean,
    onDisablePin: () -> Unit,
    onToggleDarkMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    val strings = appStrings
    var activeQuickAction by remember { mutableStateOf<QuickActionType?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showSettingsMenuSheet by remember { mutableStateOf(false) }
    var showPinSetupSheet by remember { mutableStateOf(false) }
    var showPinDisableVerifySheet by remember { mutableStateOf(false) }

    val firstName = remember(state.settings.userName, strings.userFallbackName) {
        state.settings.userName.trim().substringBefore(" ").ifBlank { strings.userFallbackName }
    }

    val greeting = remember(firstName, strings.isEnglish) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val prefix = when (hour) {
            in 4..10 -> strings.greetingMorning
            in 11..14 -> strings.greetingAfternoon
            in 15..17 -> strings.greetingEvening
            else -> strings.greetingNight
        }
        "$prefix, $firstName"
    }

    val unreadCount = state.notifications.count { it.isUnread }

    val featureCards = listOf(
        HomeFeatureCard(
            title = strings.cardStatsTitle,
            subtitle = "${state.transactions.size} ${strings.txCountSuffix}",
            tint = colors.primarySoft.copy(alpha = 0.45f),
            targetTabRoute = "statistik"
        ),
        HomeFeatureCard(
            title = strings.cardSavingsTitle,
            subtitle = "${state.goals.size} ${strings.activeGoalsSuffix}",
            tint = colors.teal.copy(alpha = 0.28f),
            targetTabRoute = "target"
        ),
        HomeFeatureCard(
            title = strings.cardBillsTitle,
            subtitle = "${state.bills.count { !it.isPaid }} ${strings.unpaidBillsSuffix}",
            tint = colors.lightBlue.copy(alpha = 0.28f),
            targetTabRoute = "eksplorasi"
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showSettingsMenuSheet = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = strings.settingsMenuTitle,
                        tint = colors.textPrimary
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                VerifiedAvatar(
                    size = 36.dp,
                    showBadge = false,
                    photoPath = state.settings.profilePhotoPath,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onNavigateToTab("profil") }
                )

                IconButton(
                    onClick = { onNavigateToTab("profil") },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = strings.navProfile,
                        tint = colors.textPrimary
                    )
                }

                IconButton(
                    onClick = {
                        showNotificationsSheet = true
                        onMarkNotificationsRead()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge(
                                    containerColor = colors.primary,
                                    contentColor = Color.White
                                ) {
                                    Text(text = unreadCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = strings.notificationsTitle,
                            tint = colors.textPrimary
                        )
                    }
                }
            }
        }

        // 2. Balance Card (Gradient)
        item {
            GradientBalanceCard(
                balance = state.balance,
                balanceHidden = state.balanceHidden,
                onToggleHidden = onToggleBalanceHidden
            )
        }

        // 3. Quick Actions (4 buttons)
        item {
            FunderlaCard(modifier = Modifier.fillMaxWidth(), elevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QuickActionButton(
                        label = strings.actionTransfer,
                        icon = Icons.Rounded.SwapHoriz,
                        backgroundColor = colors.yellow,
                        onClick = { activeQuickAction = QuickActionType.TRANSFER },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = strings.actionTopUp,
                        icon = Icons.Rounded.AddCard,
                        backgroundColor = colors.teal,
                        onClick = { activeQuickAction = QuickActionType.TOP_UP },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = strings.actionPay,
                        icon = Icons.Rounded.Payments,
                        backgroundColor = colors.pink,
                        onClick = { activeQuickAction = QuickActionType.BAYAR },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = strings.actionRequest,
                        icon = Icons.Rounded.RequestQuote,
                        backgroundColor = colors.lightBlue,
                        onClick = { activeQuickAction = QuickActionType.MINTA },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Feature Cards Row (Statistik, Tabungan, Tagihan) without 3-dot indicator
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                featureCards.forEachIndexed { index, card ->
                    val interaction = remember { MutableInteractionSource() }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 132.dp)
                            .pressScaleEffect(interaction)
                            .clip(RoundedCornerShape(FunderlaRadius.Card))
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) { onNavigateToTab(card.targetTabRoute) },
                        shape = RoundedCornerShape(FunderlaRadius.Card),
                        color = colors.surface,
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(card.tint),
                                contentAlignment = Alignment.Center
                            ) {
                                when (index) {
                                    0 -> ClayInvestmentIllustration(modifier = Modifier.size(46.dp))
                                    1 -> ClaySavingsIllustration(modifier = Modifier.size(46.dp))
                                    else -> ClayBillsIllustration(modifier = Modifier.size(46.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = card.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // 5. CTA Button -> Layar 2 (Lengkapi Profil)
        item {
            PrimaryButton(
                text = strings.startAdventureCta,
                onClick = onOpenProfileSetup
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    activeQuickAction?.let { actionType ->
        QuickActionBottomSheet(
            actionType = actionType,
            currentBalance = state.balance,
            onDismiss = { activeQuickAction = null },
            onSubmitTransferOrPay = onTransferOrPay,
            onSubmitTopUp = onTopUp,
            onSubmitRequest = onRequestMoney
        )
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.notificationsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                state.notifications.forEach { notif ->
                    FunderlaCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = colors.surfaceVariant,
                        elevation = 0.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = notif.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = notif.timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = notif.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    // Settings Menu triggered by top-left 3-line menu icon
    if (showSettingsMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsMenuSheet = false },
            containerColor = colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.settingsMenuTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )

                FunderlaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = colors.surfaceVariant,
                    elevation = 0.dp,
                    onClick = {
                        showSettingsMenuSheet = false
                        onNavigateToTab("profil")
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VerifiedAvatar(
                            size = 44.dp,
                            showBadge = true,
                            photoPath = state.settings.profilePhotoPath
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.settings.userName.ifBlank { strings.userFallbackName },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = strings.editNamePhotoSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textSecondary
                        )
                    }
                }

                SettingToggleRow(
                    title = strings.instantNotificationsTitle,
                    icon = Icons.Rounded.Notifications,
                    checked = state.settings.instantNotifications,
                    onCheckedChange = { onToggleNotifications() }
                )

                SettingToggleRow(
                    title = strings.pinSecurityTitle,
                    subtitle = if (state.settings.pinEnabled) strings.pinActiveSubtitle else strings.pinSetupHintSubtitle,
                    icon = Icons.Rounded.Lock,
                    checked = state.settings.pinEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            showPinSetupSheet = true
                        } else {
                            if (state.settings.securityPin.isNullOrBlank()) {
                                onDisablePin()
                            } else {
                                showPinDisableVerifySheet = true
                            }
                        }
                    }
                )

                SettingToggleRow(
                    title = strings.darkModeTitle,
                    icon = Icons.Rounded.DarkMode,
                    checked = state.settings.darkMode,
                    onCheckedChange = { onToggleDarkMode() }
                )

                FunderlaCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    onClick = {
                        showSettingsMenuSheet = false
                        onOpenProfileSetup()
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryIcon(
                            icon = Icons.Rounded.ManageAccounts,
                            backgroundColor = colors.primarySoft.copy(alpha = 0.6f),
                            contentDescription = strings.completeProfileMenuPrefix,
                            size = 40.dp,
                            isCircle = true,
                            iconTint = if (colors.isDark) colors.textPrimary else colors.primaryDark
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "${strings.completeProfileMenuPrefix} (${state.profileCompletion}%)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                PrimaryButton(
                    text = strings.openSettingsButton,
                    trailingIcon = Icons.Rounded.Person,
                    onClick = {
                        showSettingsMenuSheet = false
                        onNavigateToTab("profil")
                    }
                )
            }
        }
    }

    if (showPinSetupSheet) {
        PinSetupBottomSheet(
            hasExistingPin = !state.settings.securityPin.isNullOrBlank(),
            onDismiss = { showPinSetupSheet = false },
            onSavePin = onSavePin
        )
    }

    if (showPinDisableVerifySheet) {
        PinVerifyBottomSheet(
            title = strings.disablePinTitle,
            subtitle = strings.disablePinSubtitle,
            onDismiss = { showPinDisableVerifySheet = false },
            onVerify = onVerifyPin,
            onSuccess = onDisablePin
        )
    }
}
