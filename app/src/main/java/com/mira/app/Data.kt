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

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Product(
    val id: Int, val name: String, val ref: String, val category: String,
    val volume: String, val buyPrice: Double, val sellPrice: Double,
    val stock: Int, val imageUri: String? = null
)

data class SaleLine(val productName: String, val unitPrice: Double, val qty: Int)

data class Sale(
    val id: String, val date: String, val lines: List<SaleLine>,
    val payment: String, val paid: Boolean = true
) {
    val total: Double get() = lines.sumOf { it.unitPrice * it.qty }
}

fun money(v: Double): String =
    String.format(Locale.US, "%,.3f", v).replace(',', ' ').replace('.', ',') + " DT"

fun num(d: Double): String = if (d % 1.0 == 0.0) d.toLong().toString() else d.toString()

const val LOW_STOCK = 5
val CATEGORIES = listOf("Parfums", "Soins", "Maquillage")

/** Stockage en mémoire (démo). Remplaçable par Room + ViewModel. */
object Repo {
    val products = mutableStateListOf(
        Product(1, "Dior Sauvage", "DIOR-SAV-100", "Parfums", "Eau de parfum · 100 ml", 240.0, 320.0, 18),
        Product(2, "Chanel N°5", "CHA-N5-50", "Parfums", "Eau de parfum · 50 ml", 330.0, 450.0, 68),
        Product(3, "YSL Libre", "YSL-LIB-90", "Parfums", "Eau de parfum · 90 ml", 280.0, 380.0, 4),
        Product(4, "Crème visage", "CRM-VIS-50", "Soins", "Soin hydratant · 50 ml", 60.0, 85.0, 2),
        Product(5, "Rouge à lèvres", "ROU-LEV-01", "Maquillage", "Mat longue tenue", 35.0, 55.0, 30)
    )
    val sales = mutableStateListOf(
        Sale("V-0248", "30 nov. 2026, 14:32", listOf(SaleLine("Dior Sauvage", 320.0, 1), SaleLine("Chanel N°5", 450.0, 1)), "Espèces"),
        Sale("V-0247", "30 nov. 2026, 11:15", listOf(SaleLine("Chanel N°5", 450.0, 1)), "Carte bancaire"),
        Sale("V-0246", "29 nov. 2026, 17:40", listOf(SaleLine("Crème visage", 85.0, 1), SaleLine("Rouge à lèvres", 55.0, 1)), "Espèces", paid = false)
    )
    private var nextProduct = 100
    private var nextSale = 249

    fun find(id: Int) = products.firstOrNull { it.id == id }
    fun add(p: Product) { products.add(0, p.copy(id = nextProduct++)) }
    fun update(p: Product) {
        val i = products.indexOfFirst { it.id == p.id }
        if (i >= 0) products[i] = p
    }
    fun delete(id: Int) { products.removeAll { it.id == id } }

    /** Enregistre la vente ET diminue le stock. */
    fun registerSale(cart: Map<Int, Int>, payment: String): Sale {
        val lines = cart.mapNotNull { (id, q) -> find(id)?.let { SaleLine(it.name, it.sellPrice, q) } }
        cart.forEach { (id, q) -> find(id)?.let { update(it.copy(stock = (it.stock - q).coerceAtLeast(0))) } }
        val date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.FRENCH).format(Date())
        val sale = Sale("V-%04d".format(nextSale++), date, lines, payment)
        sales.add(0, sale)
        return sale
    }
}
