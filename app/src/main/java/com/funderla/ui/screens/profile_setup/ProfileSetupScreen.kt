package com.funderla.ui.screens.profile_setup

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.funderla.data.models.AppState
import com.funderla.ui.components.CategoryChip
import com.funderla.ui.components.FunderlaCard
import com.funderla.ui.components.FunderlaTopBar
import com.funderla.ui.components.PrimaryButton
import com.funderla.ui.components.VerifiedAvatar
import com.funderla.ui.theme.FunderlaRadius
import com.funderla.ui.theme.FunderlaTheme
import com.funderla.ui.theme.appStrings

private data class InterestItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val pastelColor: Color
)

@Composable
fun ProfileSetupScreen(
    state: AppState,
    onBack: () -> Unit,
    onToggleInterest: (String) -> Unit,
    onSaveAndContinue: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    val strings = appStrings
    var searchQuery by remember { mutableStateOf("") }
    var primaryPaymentEnabled by remember(state.primaryPaymentEnabled) {
        mutableStateOf(state.primaryPaymentEnabled)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (state.profileCompletion / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400),
        label = "profileProgress"
    )

    val interests = listOf(
        InterestItem("Belanja", if (strings.isEnglish) "Shopping" else "Belanja", Icons.Rounded.ShoppingBag, colors.pink),
        InterestItem("Edukasi", if (strings.isEnglish) "Education" else "Edukasi", Icons.Rounded.School, colors.yellow),
        InterestItem("Hiburan", if (strings.isEnglish) "Entertainment" else "Hiburan", Icons.Rounded.Celebration, colors.teal),
        InterestItem("Investasi", if (strings.isEnglish) "Investment" else "Investasi", Icons.Rounded.TrendingUp, colors.lightBlue),
        InterestItem("Makanan", if (strings.isEnglish) "Food" else "Makanan", Icons.Rounded.Restaurant, Color(0xFFFFC1A6)),
        InterestItem("Tumbuhan", if (strings.isEnglish) "Green" else "Tumbuhan", Icons.Rounded.Eco, colors.teal),
        InterestItem("Pengaturan", if (strings.isEnglish) "Settings" else "Pengaturan", Icons.Rounded.Tune, colors.primarySoft),
        InterestItem("Lainnya", if (strings.isEnglish) "Others" else "Lainnya", Icons.Rounded.MoreHoriz, colors.lightBlue.copy(alpha = 0.7f))
    )

    val filteredInterests = remember(searchQuery, interests) {
        if (searchQuery.isBlank()) interests
        else interests.filter {
            it.label.contains(searchQuery.trim(), ignoreCase = true) ||
                it.key.contains(searchQuery.trim(), ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        FunderlaTopBar(
            title = "${strings.completeYourProfileTitle} (${state.profileCompletion}%)",
            onBackClick = onBack
        )

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp)
                .clip(CircleShape),
            color = colors.primary,
            trackColor = colors.primarySoft.copy(alpha = 0.45f),
            strokeCap = StrokeCap.Round
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 2. Large round avatar with blue badge
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    VerifiedAvatar(
                        size = 92.dp,
                        showBadge = true,
                        photoPath = state.settings.profilePhotoPath
                    )
                }
            }

            // 3. Search field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = strings.searchServiceOrFeature,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = strings.searchServiceOrFeature,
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
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 4. Trust & Security card
            item {
                FunderlaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = colors.primarySoft.copy(alpha = 0.65f),
                    elevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = strings.safeTrustedTitle,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.safeTrustedTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = strings.safeTrustedSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // 5. Kategori Hobi/Minat (4 cols x 2 rows)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.hobbyInterestSection,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val rows = filteredInterests.chunked(4)
                    if (rows.isEmpty()) {
                        Text(
                            text = strings.categoryNotFound,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        CategoryChip(
                                            label = item.label,
                                            icon = item.icon,
                                            pastelColor = item.pastelColor,
                                            selected = state.selectedInterests.contains(item.key),
                                            onClick = { onToggleInterest(item.key) },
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
            }

            // 6. Metode Pembayaran Utama (Glass overlay style)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(FunderlaRadius.Card),
                    color = colors.surface.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, colors.glassBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.primaryPaymentTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.primaryPaymentSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = primaryPaymentEnabled,
                            onCheckedChange = { primaryPaymentEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.primary
                            )
                        )
                    }
                }
            }

            // 7. Simpan & Lanjutkan
            item {
                PrimaryButton(
                    text = strings.saveAndContinue,
                    trailingIcon = null,
                    onClick = { onSaveAndContinue(primaryPaymentEnabled) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
