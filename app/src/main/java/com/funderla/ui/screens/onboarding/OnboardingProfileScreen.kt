package com.funderla.ui.screens.onboarding

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.funderla.R
import com.funderla.ui.components.FunderlaCard
import com.funderla.ui.components.PrimaryButton
import com.funderla.ui.components.ProfileImageUtils
import com.funderla.ui.components.VerifiedAvatar
import com.funderla.ui.theme.FunderlaRadius
import com.funderla.ui.theme.FunderlaTheme

@Composable
fun OnboardingProfileScreen(
    initialPhotoPath: String?,
    onCompleteOnboarding: (name: String, photoPath: String?, pin: String?) -> Boolean,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    val context = LocalContext.current

    var nameInput by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf(initialPhotoPath) }
    var pinInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = ProfileImageUtils.copyProfileImageToInternalStorage(context, uri, photoPath)
            if (savedPath != null) {
                photoPath = savedPath
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.funderla_logo),
            contentDescription = "Logo Funderla",
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Selamat Datang di Funderla",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Atur nama, foto profil, dan PIN keamananmu sebelum memulai.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        FunderlaCard(modifier = Modifier.fillMaxWidth(), elevation = 3.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VerifiedAvatar(
                    size = 92.dp,
                    showBadge = true,
                    photoPath = photoPath
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(FunderlaRadius.Button),
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (photoPath == null) "Pilih Foto Profil" else "Ganti Foto",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (photoPath != null) {
                        OutlinedButton(
                            onClick = {
                                ProfileImageUtils.deleteStoredProfileImage(photoPath)
                                photoPath = null
                            },
                            shape = RoundedCornerShape(FunderlaRadius.Button),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                        ) {
                            Text("Hapus", color = colors.danger, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        errorText = null
                    },
                    label = { Text("Nama Lengkap") },
                    placeholder = { Text("Contoh: Ahmad Fauzi") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = colors.primary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.divider
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it.filter { c -> c.isDigit() }.take(6)
                        errorText = null
                    },
                    label = { Text("PIN Keamanan 6 Digit (Opsional)") },
                    placeholder = { Text("Contoh: 123456") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.primary
                        )
                    },
                    supportingText = {
                        Text(
                            text = "Isi 6 angka untuk mengaktifkan kunci PIN, atau kosongkan untuk diatur nanti.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.divider
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                PrimaryButton(
                    text = "Mulai Gunakan Funderla",
                    onClick = {
                        when {
                            nameInput.trim().isEmpty() -> {
                                errorText = "Nama lengkap wajib diisi"
                            }
                            pinInput.isNotEmpty() && pinInput.length != 6 -> {
                                errorText = "PIN harus terdiri dari 6 angka atau dikosongkan"
                            }
                            else -> {
                                onCompleteOnboarding(
                                    nameInput,
                                    photoPath,
                                    pinInput.ifEmpty { null }
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}
