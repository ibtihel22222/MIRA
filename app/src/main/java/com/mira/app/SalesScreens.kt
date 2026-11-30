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
fun SalesScreen(onNew: () -> Unit, onOpen: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val list = Repo.sales.filter { it.id.contains(query, ignoreCase = true) }
    val revenue = Repo.sales.filter { it.paid }.sumOf { it.total }
    Column(Modifier.fillMaxSize()) {
        MiraTopBar("Gestion des ventes", "Suivez et gérez toutes vos ventes") { RoundAction(Icons.Outlined.Add, onNew) }
        Column(Modifier.padding(horizontal = 16.dp)) {
            MiraCard(Modifier.fillMaxWidth(), color = PinkLight) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Chiffre d'affaires hebdomadaire", fontSize = 11.sp, color = Pink)
                        Text(money(revenue), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Pink)
                    }
                    Icon(Icons.Outlined.TrendingUp, null, tint = Pink)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Historique des ventes", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Button(onClick = onNew, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Pink),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Icon(Icons.Outlined.Add, null, Modifier.size(16.dp)); Text(" Nouvelle vente", fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            MiraField("", query, { query = it }, "Rechercher une vente...", Icons.Outlined.Search)
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list, key = { it.id }) { s ->
                MiraCard(Modifier.fillMaxWidth().clickable { onOpen(s.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(PinkLight), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Receipt, null, tint = Pink)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Vente #${s.id}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(s.date, fontSize = 10.sp, color = Gray)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(money(s.total), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            if (s.paid) Chip("Payée", GreenBg, Green) else Chip("En attente", OrangeBg, Orange)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewSaleScreen(onBack: () -> Unit, onDone: (String) -> Unit) {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("Espèces") }
    val cart = remember { mutableStateMapOf<Int, Int>() }
    val total = cart.entries.sumOf { (id, q) -> (Repo.find(id)?.sellPrice ?: 0.0) * q }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        MiraTopBar("MIRA", "PARFUMERIE & BEAUTÉ", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("Nouvelle vente", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("Ajoutez les produits à la vente", fontSize = 12.sp, color = Gray)
            Spacer(Modifier.height(10.dp))
            MiraField("", query, { query = it }, "Rechercher un produit...", Icons.Outlined.Search)
            if (query.isNotBlank()) {
                Repo.products.filter { it.name.contains(query, true) && it.stock > 0 }.take(4).forEach { p ->
                    Row(Modifier.fillMaxWidth().clickable {
                        cart[p.id] = ((cart[p.id] ?: 0) + 1).coerceAtMost(p.stock); query = ""
                    }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProductThumb(p.imageUri, p.category, 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(p.name, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text(money(p.sellPrice), fontSize = 12.sp, color = Pink)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Produits sélectionnés", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            cart.keys.toList().forEach { id ->
                val p = Repo.find(id) ?: return@forEach
                val q = cart[id] ?: 1
                MiraCard(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProductThumb(p.imageUri, p.category, 44.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("${p.category} · ${money(p.sellPrice)}", fontSize = 10.sp, color = Gray)
                            Text("Stock : ${p.stock} unités", fontSize = 10.sp, color = Gray)
                        }
                        RoundAction(Icons.Outlined.Remove) { if (q <= 1) cart.remove(id) else cart[id] = q - 1 }
                        Text("$q", Modifier.padding(horizontal = 10.dp), fontWeight = FontWeight.Bold)
                        Box(Modifier.size(36.dp).clip(CircleShape).background(Pink).clickable { if (q < p.stock) cart[id] = q + 1 }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            if (cart.isEmpty()) Text("Aucun produit sélectionné.", fontSize = 12.sp, color = Gray)
            Spacer(Modifier.height(12.dp))
            Text("Mode de paiement", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Espèces" to Icons.Outlined.Payments, "Carte bancaire" to Icons.Outlined.CreditCard).forEach { (label, icon) ->
                    val sel = payment == label
                    Row(Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (sel) PinkLight else Color.White)
                        .border(1.dp, if (sel) Pink else Border, RoundedCornerShape(12.dp))
                        .clickable { payment = label }.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = if (sel) Pink else Gray, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(label, fontSize = 12.sp, color = if (sel) Pink else TextDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            MiraCard(Modifier.fillMaxWidth(), color = Bg) {
                SummaryRow("Sous-total", money(total))
                SummaryRow("Remise", money(0.0))
                Divider(Modifier.padding(vertical = 8.dp), color = Border)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Total à payer", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(money(total), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Pink)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PrimaryButton("Valider la vente", {
                if (cart.isEmpty()) Toast.makeText(ctx, "Ajoutez au moins un produit", Toast.LENGTH_SHORT).show()
                else onDone(Repo.registerSale(cart.toMap(), payment).id)
            })
            Spacer(Modifier.height(6.dp))
            Text("Vérifiez les articles et le montant avant validation", fontSize = 10.sp, color = Gray)
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String) {
    Row(Modifier.padding(vertical = 2.dp)) {
        Text(label, fontSize = 12.sp, color = Gray, modifier = Modifier.weight(1f))
        Text(value, fontSize = 12.sp)
    }
}

@Composable
fun SaleDetailScreen(id: String, onBack: () -> Unit, onNew: () -> Unit) {
    val ctx = LocalContext.current
    val s = Repo.sales.firstOrNull { it.id == id }
    if (s == null) { LaunchedEffect(Unit) { onBack() }; return }
    Column(Modifier.fillMaxSize().background(Color.White)) {
        MiraTopBar("MIRA", "PARFUMERIE & BEAUTÉ", onBack) { RoundAction(Icons.Outlined.Add, onNew) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("Détails de la vente", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("Consultez le récapitulatif de votre transaction", fontSize = 12.sp, color = Gray)
            Spacer(Modifier.height(12.dp))
            MiraCard(Modifier.fillMaxWidth(), color = PinkLight) {
                Row {
                    Text("NUMÉRO DE VENTE", fontSize = 10.sp, color = Gray, modifier = Modifier.weight(1f))
                    if (s.paid) Chip("Payée", GreenBg, Green) else Chip("En attente", OrangeBg, Orange)
                }
                Text("#${s.id}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(s.date, fontSize = 11.sp, color = Gray)
            }
            Spacer(Modifier.height(16.dp))
            Text("Produits vendus", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            s.lines.forEach { l ->
                MiraCard(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(PinkLight), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.LocalFlorist, null, tint = Pink)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(l.productName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("${money(l.unitPrice)} × ${l.qty}", fontSize = 10.sp, color = Gray)
                        }
                        Text(money(l.unitPrice * l.qty), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Informations de paiement", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            MiraCard(Modifier.fillMaxWidth(), color = Bg) {
                Text("Mode de paiement", fontSize = 10.sp, color = Gray)
                Text(s.payment, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(10.dp))
            MiraCard(Modifier.fillMaxWidth(), color = Bg) {
                SummaryRow("Sous-total", money(s.total))
                SummaryRow("Remise", money(0.0))
                Divider(Modifier.padding(vertical = 8.dp), color = Border)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Total payé", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(money(s.total), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Pink)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Box(Modifier.padding(16.dp)) {
            PrimaryButton("Imprimer le reçu", { Toast.makeText(ctx, "Impression du reçu…", Toast.LENGTH_SHORT).show() }, icon = Icons.Outlined.Print)
        }
    }
}
