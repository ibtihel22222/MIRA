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

@Composable
fun MiraLogo(modifier: Modifier = Modifier, scale: Float = 1f) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("MIRA", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Light,
            fontSize = (40 * scale).sp, letterSpacing = (4 * scale).sp, color = TextDark)
        Box(Modifier.width((96 * scale).dp).height(2.dp).background(Pink))
        Spacer(Modifier.height(4.dp))
        Text("PARFUMERIE & BEAUTÉ", fontSize = (7 * scale).sp, letterSpacing = 1.sp, color = TextDark)
    }
}

@Composable
fun PrimaryButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    icon: ImageVector? = null, soft: Boolean = false
) {
    Button(
        onClick = onClick, modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (soft) PinkLight else Pink,
            contentColor = if (soft) Pink else Color.White
        )
    ) {
        if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 0.5.sp)
    }
}

@Composable
fun MiraField(
    label: String, value: String, onChange: (String) -> Unit, placeholder: String = "",
    icon: ImageVector? = null, password: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text, modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    Column(modifier) {
        if (label.isNotEmpty()) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
        }
        OutlinedTextField(
            value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(),
            singleLine = true, shape = RoundedCornerShape(12.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            placeholder = { Text(placeholder, fontSize = 13.sp, color = Gray) },
            leadingIcon = if (icon != null) { { Icon(icon, null, tint = Gray, modifier = Modifier.size(18.dp)) } } else null,
            trailingIcon = if (password) {
                {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null, tint = Gray)
                    }
                }
            } else null,
            visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboard),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Pink, unfocusedBorderColor = Border,
                focusedContainerColor = Color.White, unfocusedContainerColor = Color(0xFFFAFAFB)
            )
        )
    }
}

@Composable
fun MiraTopBar(
    title: String, subtitle: String? = null, onBack: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(PinkLight).clickable { onBack() }, contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Pink, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = Gray)
        }
        trailing()
    }
}

@Composable
fun RoundAction(icon: ImageVector, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clip(CircleShape).background(PinkLight).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Pink, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun MiraCard(modifier: Modifier = Modifier, color: Color = Color.White, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier, shape = RoundedCornerShape(16.dp), color = color, border = BorderStroke(1.dp, Border)) {
        Column(Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun Chip(text: String, bg: Color, fg: Color) {
    Box(Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 8.dp, vertical = 3.dp)) {
        Text(text, fontSize = 10.sp, color = fg, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun StockChip(stock: Int) {
    if (stock > LOW_STOCK) Chip("En stock: $stock", GreenBg, Green) else Chip("Stock: $stock", RedBg, Red)
}

fun categoryIcon(c: String) = when (c) {
    "Soins" -> Icons.Outlined.WaterDrop
    "Maquillage" -> Icons.Outlined.Brush
    else -> Icons.Outlined.LocalFlorist
}

@Composable
fun UriImage(uri: String, modifier: Modifier) {
    val ctx = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) {
            try {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                ctx.contentResolver.openInputStream(Uri.parse(uri))?.use {
                    BitmapFactory.decodeStream(it, null, opts)?.asImageBitmap()
                }
            } catch (e: Exception) { null }
        }
    }
    bmp?.let { Image(it, null, modifier, contentScale = ContentScale.Crop) }
}

@Composable
fun ProductThumb(imageUri: String?, category: String, size: Dp = 52.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(PinkLight), contentAlignment = Alignment.Center) {
        if (imageUri != null) UriImage(imageUri, Modifier.fillMaxSize())
        else Icon(categoryIcon(category), null, tint = Pink, modifier = Modifier.size(size / 2))
    }
}

@Composable
fun MiraBottomBar(current: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        Triple("home", "Accueil", Icons.Outlined.Home),
        Triple("products", "Produits", Icons.Outlined.Inventory2),
        Triple("sales", "Ventes", Icons.Outlined.BarChart),
        Triple("profile", "Profil", Icons.Outlined.Person)
    )
    NavigationBar(containerColor = Color.White) {
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = current == route, onClick = { onNavigate(route) },
                icon = { Icon(icon, label) }, label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Pink, selectedTextColor = Pink, indicatorColor = PinkLight,
                    unselectedIconColor = Gray, unselectedTextColor = Gray
                )
            )
        }
    }
}
