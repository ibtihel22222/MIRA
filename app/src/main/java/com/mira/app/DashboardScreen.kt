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
fun StatCard(icon: ImageVector, tint: Color, bg: Color, label: String, value: String, sub: String, modifier: Modifier) {
    MiraCard(modifier) {
        Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(bg), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 11.sp, color = Gray)
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(sub, fontSize = 10.sp, color = tint)
    }
}

@Composable
fun CategoryTile(icon: ImageVector, label: String, bg: Color, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(bg).clickable { onClick() }.padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = tint)
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun DashboardScreen(onProducts: () -> Unit, onOpenProduct: (Int) -> Unit) {
    val low = Repo.products.count { it.stock <= LOW_STOCK }
    val revenue = Repo.sales.filter { it.paid }.sumOf { it.total }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiraLogo(scale = 0.6f)
            Spacer(Modifier.weight(1f))
            RoundAction(Icons.Outlined.ShoppingBag) {}
        }
        Spacer(Modifier.height(16.dp))
        Text("Bonjour, Maha !", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Voici un aperçu de votre boutique aujourd'hui.", fontSize = 12.sp, color = Gray)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Icons.Outlined.Inventory2, Pink, PinkLight, "Produits", "${Repo.products.size}", "références", Modifier.weight(1f))
            StatCard(Icons.Outlined.ShoppingCart, Pink, PinkLight, "Ventes du jour", "${Repo.sales.size}", "transactions", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Icons.Outlined.TrendingUp, Green, GreenBg, "Chiffre d'affaires", money(revenue), "ventes payées", Modifier.weight(1f))
            StatCard(Icons.Outlined.Warning, Orange, OrangeBg, "Stock faible", "%02d".format(low), "à réapprovisionner", Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("Catégories", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CategoryTile(Icons.Outlined.LocalFlorist, "Parfums", PinkLight, Pink, Modifier.weight(1f), onProducts)
            CategoryTile(Icons.Outlined.WaterDrop, "Soins", PurpleBg, Purple, Modifier.weight(1f), onProducts)
            CategoryTile(Icons.Outlined.Brush, "Maquillage", OrangeBg, Orange, Modifier.weight(1f), onProducts)
        }
        Spacer(Modifier.height(20.dp))
        Text("Produits populaires", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Repo.products.take(2).forEach { p ->
                MiraCard(Modifier.weight(1f).clickable { onOpenProduct(p.id) }) {
                    Box(Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(10.dp)).background(PinkLight), contentAlignment = Alignment.Center) {
                        if (p.imageUri != null) UriImage(p.imageUri, Modifier.fillMaxSize())
                        else Icon(categoryIcon(p.category), null, tint = Pink, modifier = Modifier.size(40.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(p.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(money(p.sellPrice), fontSize = 12.sp, color = Pink, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
