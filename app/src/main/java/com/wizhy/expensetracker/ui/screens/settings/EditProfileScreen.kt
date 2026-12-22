package com.wizhy.expensetracker.ui.screens.settings

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.data.preferences.UserPreferences
import com.wizhy.expensetracker.ui.components.WizhyCircularBackButton
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.components.calculateInSampleSize
import com.wizhy.expensetracker.ui.components.rememberLocalAvatarBitmap
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun EditProfileScreen(
    preferences: UserPreferences,
    onSave: (firstName: String, lastName: String, email: String, avatarPath: String?, updateAvatar: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var firstName by remember(preferences.firstName) { mutableStateOf(preferences.firstName) }
    var lastName by remember(preferences.lastName) { mutableStateOf(preferences.lastName) }
    var email by remember(preferences.email) { mutableStateOf(preferences.email) }
    var localAvatarPath by remember(preferences.avatarPath) { mutableStateOf(preferences.avatarPath) }
    var avatarChanged by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    runCatching {
                        val targetDecodeSize = 512
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream, null, bounds)
                        } ?: return@runCatching null
                        val decodeOpts = BitmapFactory.Options().apply {
                            inSampleSize = calculateInSampleSize(bounds, targetDecodeSize, targetDecodeSize)
                        }
                        val original = context.contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream, null, decodeOpts)
                        } ?: return@runCatching null

                        val size = 256
                        val side = minOf(original.width, original.height)
                        val x = (original.width - side) / 2
                        val y = (original.height - side) / 2
                        val cropped = Bitmap.createBitmap(original, x, y, side, side)
                        if (cropped != original) original.recycle()
                        val scaled = Bitmap.createScaledBitmap(cropped, size, size, true)
                        if (scaled != cropped) cropped.recycle()

                        val outFile = File(context.filesDir, "profile_avatar.webp")
                        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            Bitmap.CompressFormat.WEBP_LOSSY
                        } else {
                            @Suppress("DEPRECATION")
                            Bitmap.CompressFormat.WEBP
                        }
                        FileOutputStream(outFile).use { fos -> scaled.compress(format, 86, fos) }
                        scaled.recycle()
                        outFile.absolutePath
                    }.getOrNull()
                }
                if (savedPath != null) {
                    localAvatarPath = savedPath
                    avatarChanged = true
                }
            }
        }
    }

    val avatarBitmap = rememberLocalAvatarBitmap(localAvatarPath)
    val initials = remember(firstName, lastName) {
        listOf(firstName, lastName)
            .mapNotNull { it.trim().firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifEmpty { "W" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to colors.heroGradientStart.copy(alpha = 0.65f),
                        0.28f to colors.heroGradientEnd.copy(alpha = 0.5f),
                        0.55f to colors.backgroundPrimary,
                        1.0f to colors.backgroundPrimary,
                    ),
                ),
            )
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.xl),
    ) {
        // Header: <- Edit profile
        Box(modifier = Modifier.fillMaxWidth()) {
            WizhyCircularBackButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Text(
                text = "Edit profile",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        // Large Avatar with Floating Purple Camera Badge
        Box(
            modifier = Modifier
                .size(116.dp)
                .clickable {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
        ) {
            Surface(
                modifier = Modifier.size(108.dp).align(Alignment.Center),
                shape = CircleShape,
                color = colors.surfaceCard,
                border = BorderStroke(3.dp, Color.White),
                shadowElevation = 4.dp,
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().background(colors.accentSoftBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.accentPrimary,
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(36.dp),
                shape = CircleShape,
                color = colors.accentPrimary,
                border = BorderStroke(2.dp, Color.White),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = "Pick photo",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Form Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.surfaceCard,
            border = BorderStroke(1.dp, colors.borderSubtle),
        ) {
            Column(
                modifier = Modifier.padding(WizhySpacing.lg),
                verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
                ) {
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text("First name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        label = { Text("Last name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (optional, local only)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Text(
            text = "Stored 100% locally on your device. No account or cloud upload.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(WizhySpacing.sm))

        WizhyPrimaryButton(
            text = "Save Changes",
            onClick = {
                onSave(firstName, lastName, email, localAvatarPath, avatarChanged)
                onBack()
            },
        )
    }
}
