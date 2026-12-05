package com.funderla.ui.screens.settings

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.funderla.data.models.AppState
import com.funderla.ui.components.CategoryIcon
import com.funderla.ui.components.FunderlaCard
import com.funderla.ui.components.PrimaryButton
import com.funderla.ui.components.SettingToggleRow
import com.funderla.ui.components.VerifiedAvatar
import com.funderla.ui.theme.FunderlaRadius
import com.funderla.ui.theme.FunderlaTheme
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: AppState,
    onOpenProfileSetup: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleBiometric: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onUpdateUserName: (String) -> Unit,
    onUpdateProfilePhotoPath: (String?) -> Unit,
    onConfirmLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showEditProfileSheet by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = copyProfileImageToInternalStorage(context, uri, state.settings.profilePhotoPath)
            if (savedPath != null) {
                onUpdateProfilePhotoPath(savedPath)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Dark purple profile card (tap to edit name/photo)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(FunderlaRadius.Card))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.primary, colors.primaryDark)
                            )
                        )
                        .clickable { showEditProfileSheet = true }
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VerifiedAvatar(
                            size = 64.dp,
                            showBadge = true,
                            photoPath = state.settings.profilePhotoPath
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.settings.userName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Terverifikasi",
                                    tint = colors.lightBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Akun Terverifikasi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        IconButton(
                            onClick = { showEditProfileSheet = true },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit nama dan foto profil",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Edit Nama & Foto Profil row
            item {
                FunderlaCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    onClick = { showEditProfileSheet = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryIcon(
                            icon = Icons.Rounded.PhotoLibrary,
                            backgroundColor = colors.primarySoft.copy(alpha = 0.6f),
                            contentDescription = "Edit Nama & Foto Profil",
                            size = 40.dp,
                            isCircle = true,
                            iconTint = if (colors.isDark) colors.textPrimary else colors.primaryDark
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Edit Nama & Foto Profil",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Ubah nama tampilan atau pilih foto dari perangkat",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Edit profil",
                            tint = colors.textSecondary
                        )
                    }
                }
            }

            // 2. Settings toggles & language
            item {
                SettingToggleRow(
                    title = "Notifikasi Instan",
                    icon = Icons.Rounded.Notifications,
                    checked = state.settings.instantNotifications,
                    onCheckedChange = { onToggleNotifications() }
                )
            }

            item {
                SettingToggleRow(
                    title = "Keamanan & Biometrik / FaceID",
                    icon = Icons.Rounded.Fingerprint,
                    checked = state.settings.biometricEnabled,
                    onCheckedChange = { onToggleBiometric() }
                )
            }

            item {
                SettingToggleRow(
                    title = "Mode Gelap",
                    icon = Icons.Rounded.DarkMode,
                    checked = state.settings.darkMode,
                    onCheckedChange = { onToggleDarkMode() }
                )
            }

            item {
                FunderlaCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 2.dp,
                    onClick = { showLanguageDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryIcon(
                            icon = Icons.Rounded.Language,
                            backgroundColor = colors.primarySoft.copy(alpha = 0.6f),
                            contentDescription = "Bahasa",
                            size = 40.dp,
                            isCircle = true,
                            iconTint = if (colors.isDark) colors.textPrimary else colors.primaryDark
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bahasa",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = colors.textPrimary
                            )
                            Text(
                                text = state.settings.language,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Pilih bahasa",
                            tint = colors.textSecondary
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }

        // 3. Logout icon button at bottom right
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp),
            shape = CircleShape,
            color = colors.surface,
            shadowElevation = 4.dp
        ) {
            IconButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = "Keluar akun",
                    tint = colors.textPrimary
                )
            }
        }
    }

    // Bottom sheet: Edit Nama & Foto Profil
    if (showEditProfileSheet) {
        var nameInput by remember(state.settings.userName) { mutableStateOf(state.settings.userName) }
        var nameError by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showEditProfileSheet = false },
            containerColor = colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Edit Profil",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))

                VerifiedAvatar(
                    size = 88.dp,
                    showBadge = true,
                    photoPath = state.settings.profilePhotoPath
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(FunderlaRadius.Button),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pilih Foto", style = MaterialTheme.typography.labelLarge)
                    }

                    if (!state.settings.profilePhotoPath.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                deleteStoredProfileImage(state.settings.profilePhotoPath)
                                onUpdateProfilePhotoPath(null)
                            },
                            shape = RoundedCornerShape(FunderlaRadius.Button),
                            modifier = Modifier.defaultMinSize(minHeight = 46.dp)
                        ) {
                            Text("Hapus Foto", color = colors.danger, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        nameError = null
                    },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.divider
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (nameError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = nameError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(
                    text = "Simpan Perubahan",
                    trailingIcon = null,
                    onClick = {
                        if (nameInput.trim().isEmpty()) {
                            nameError = "Nama tidak boleh kosong"
                        } else {
                            onUpdateUserName(nameInput)
                            showEditProfileSheet = false
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        showEditProfileSheet = false
                        onOpenProfileSetup()
                    }
                ) {
                    Text(
                        text = "Buka Lengkapi Profil & Minat (${state.profileCompletion}%)",
                        color = colors.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    if (showLanguageDialog) {
        val options = listOf("Bahasa Indonesia", "English (Versi Beta)")
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Pilih Bahasa",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = state.settings.language == lang,
                                onClick = {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lang,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Tutup", color = colors.primary)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Keluar dari Akun?",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Data simulasi transaksi akan diatur ulang ke kondisi awal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    }
                ) {
                    Text("Keluar", color = colors.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = colors.textSecondary)
                }
            }
        )
    }
}

private fun copyProfileImageToInternalStorage(
    context: Context,
    sourceUri: Uri,
    oldPath: String?
): String? {
    return runCatching {
        deleteStoredProfileImage(oldPath)
        val outFile = File(context.filesDir, "funderla_avatar_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        if (outFile.exists() && outFile.length() > 0L) outFile.absolutePath else null
    }.getOrNull()
}

private fun deleteStoredProfileImage(path: String?) {
    if (!path.isNullOrBlank()) {
        runCatching { File(path).delete() }
    }
}
