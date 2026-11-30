package com.mira.app

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val Pink = Color(0xFFEE1457)
val PinkLight = Color(0xFFFDE4EC)
val Bg = Color(0xFFF7F7F8)
val TextDark = Color(0xFF1A1A1A)
val Gray = Color(0xFF8A8A8E)
val Border = Color(0xFFE5E5E8)
val Green = Color(0xFF16A34A)
val GreenBg = Color(0xFFDCFCE7)
val RedBg = Color(0xFFFEE2E2)
val Red = Color(0xFFDC2626)
val OrangeBg = Color(0xFFFFEDD5)
val Orange = Color(0xFFEA580C)
val PurpleBg = Color(0xFFEDE9FE)
val Purple = Color(0xFF7C3AED)

@Composable
fun MiraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Pink, onPrimary = Color.White,
            background = Bg, surface = Color.White, onSurface = TextDark, outline = Border
        ),
        content = content
    )
}
