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

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun ProductListScreen(onAdd: () -> Unit, onOpen: (Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Tout") }
    val list = Repo.products.filter {
        (filter == "Tout" || it.category == filter) && it.name.contains(query, ignoreCase = true)
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            MiraTopBar("Nos produits", "Gérez votre catalogue MIRA") { RoundAction(Icons.Outlined.Add, onAdd) }
            MiraField("", query, { query = it }, "Rechercher un produit...", Icons.Outlined.Search, modifier = Modifier.padding(horizontal = 16.dp))
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tout", "Parfums", "Soins", "Maquillage").forEach { c ->
                    FilterChip(
                        selected = filter == c, onClick = { filter = c },
                        label = { Text(c, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Pink, selectedLabelColor = Color.White)
                    )
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Tous les produits", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${list.size} articles", fontSize = 11.sp, color = Gray)
            }
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 88.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(list, key = { it.id }) { p ->
                    MiraCard(Modifier.fillMaxWidth().clickable { onOpen(p.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProductThumb(p.imageUri, p.category)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(p.volume, fontSize = 11.sp, color = Gray)
                                Text(money(p.sellPrice), fontSize = 13.sp, color = Pink, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                StockChip(p.stock)
                            }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onAdd, containerColor = Pink, contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Outlined.Add, null); Spacer(Modifier.width(6.dp)); Text("Ajouter") }
    }
}

@Composable
fun ProductFormScreen(id: Int?, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val existing = id?.let { Repo.find(it) }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var ref by remember { mutableStateOf(existing?.ref ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var buy by remember { mutableStateOf(existing?.let { num(it.buyPrice) } ?: "") }
    var sell by remember { mutableStateOf(existing?.let { num(it.sellPrice) } ?: "") }
    var qty by remember { mutableStateOf(existing?.stock?.toString() ?: "") }
    var image by remember { mutableStateOf(existing?.imageUri) }
    var menu by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) image = uri.toString()
    }
    val editing = existing != null

    Column(Modifier.fillMaxSize().background(Bg)) {
        MiraTopBar(if (editing) "Modifier un produit" else "Ajouter un produit",
            if (editing) "Mettez à jour les informations" else "Complétez les informations du produit", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MiraCard(Modifier.fillMaxWidth()) {
                Text("Photo du produit", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp)).background(PinkLight)
                    .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.Center) {
                    val img = image
                    if (img != null) UriImage(img, Modifier.fillMaxSize())
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (img == null) Icon(Icons.Outlined.AddAPhoto, null, tint = Pink)
                        Text(if (img == null) "Ajouter une photo" else "Changer la photo", fontSize = 12.sp, color = Pink, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            MiraCard(Modifier.fillMaxWidth()) {
                Text("Informations générales", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                MiraField("Nom du produit *", name, { name = it }, "Ex : Dior Sauvage")
                Spacer(Modifier.height(10.dp))
                MiraField("Référence / Code produit", ref, { ref = it }, "Ex : DIOR-SAV-100")
                Spacer(Modifier.height(10.dp))
                Text("Catégorie *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Box {
                    Row(Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, Border, RoundedCornerShape(12.dp))
                        .clickable { menu = true }.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(category.ifEmpty { "Sélectionnez une catégorie" }, fontSize = 13.sp, color = if (category.isEmpty()) Gray else TextDark, modifier = Modifier.weight(1f))
                        Icon(Icons.Outlined.KeyboardArrowDown, null, tint = Gray)
                    }
                    DropdownMenu(menu, { menu = false }) {
                        CATEGORIES.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { category = c; menu = false }) }
                    }
                }
            }
            MiraCard(Modifier.fillMaxWidth()) {
                Text("Prix et stock", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiraField("Prix d'achat (DT) *", buy, { buy = it }, "0,00", keyboard = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                    MiraField("Prix de vente (DT) *", sell, { sell = it }, "0,00", keyboard = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                MiraField("Quantité en stock *", qty, { qty = it }, "Saisissez la quantité", keyboard = KeyboardType.Number)
            }
            Spacer(Modifier.height(4.dp))
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Text("Annuler", color = TextDark)
            }
            PrimaryButton(if (editing) "Enregistrer les modifications" else "Enregistrer le produit", {
                val b = buy.replace(',', '.').toDoubleOrNull()
                val s = sell.replace(',', '.').toDoubleOrNull()
                val q = qty.toIntOrNull()
                if (name.isBlank() || category.isEmpty() || b == null || s == null || q == null) {
                    Toast.makeText(ctx, "Veuillez remplir tous les champs obligatoires", Toast.LENGTH_SHORT).show()
                } else {
                    val volume = existing?.volume ?: ""
                    val p = Product(existing?.id ?: 0, name.trim(), ref.trim(), category, volume, b, s, q, image)
                    if (editing) Repo.update(p) else Repo.add(p)
                    onBack()
                }
            }, modifier = Modifier.weight(2f), icon = Icons.Outlined.Check)
        }
    }
}

@Composable
fun ProductDetailScreen(id: Int, onBack: () -> Unit, onEdit: () -> Unit) {
    val p = Repo.find(id)
    var confirm by remember { mutableStateOf(false) }
    if (p == null) { LaunchedEffect(Unit) { onBack() }; return }
    Column(Modifier.fillMaxSize().background(Bg)) {
        MiraTopBar("Détails du produit", onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)).background(PinkLight), contentAlignment = Alignment.Center) {
                if (p.imageUri != null) UriImage(p.imageUri, Modifier.fillMaxSize())
                else Icon(categoryIcon(p.category), null, tint = Pink, modifier = Modifier.size(72.dp))
                Box(Modifier.align(Alignment.TopStart).padding(10.dp)) { Chip(if (p.stock > 0) "Disponible" else "Rupture", GreenBg, Green) }
            }
            Column {
                Text(p.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(p.volume, fontSize = 12.sp, color = Gray)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Chip(p.category, PinkLight, Pink)
                    Spacer(Modifier.weight(1f))
                    if (p.ref.isNotEmpty()) Text("Réf. ${p.ref}", fontSize = 10.sp, color = Gray)
                }
            }
            MiraCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Quantité en stock", fontSize = 11.sp, color = Gray)
                        Text("${p.stock} unités disponibles", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    StockChip(p.stock)
                }
            }
            Text("Informations tarifaires", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiraCard(Modifier.weight(1f)) { Text("Prix d'achat", fontSize = 11.sp, color = Gray); Text(money(p.buyPrice), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                MiraCard(Modifier.weight(1f)) { Text("Prix de vente", fontSize = 11.sp, color = Gray); Text(money(p.sellPrice), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            }
            MiraCard(Modifier.fillMaxWidth(), color = PinkLight) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Marge bénéficiaire", fontSize = 12.sp, color = Pink, modifier = Modifier.weight(1f))
                    Text(money(p.sellPrice - p.buyPrice), fontSize = 16.sp, color = Pink, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton("Modifier", onEdit, Modifier.weight(1f), Icons.Outlined.Edit)
            OutlinedButton(onClick = { confirm = true }, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Pink)) {
                Icon(Icons.Outlined.Delete, null, tint = Pink, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                Text("Supprimer", color = Pink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Supprimer ce produit ?") },
        text = { Text("« ${p.name} » sera retiré du catalogue.") },
        confirmButton = { TextButton({ Repo.delete(p.id); confirm = false; onBack() }) { Text("Supprimer", color = Red) } },
        dismissButton = { TextButton({ confirm = false }) { Text("Annuler") } }
    )
}
