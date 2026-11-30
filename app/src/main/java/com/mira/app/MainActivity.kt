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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavHostController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MiraTheme { MiraApp() } }
    }
}

private val TABS = listOf("home", "products", "sales", "profile")

private fun NavHostController.goTab(route: String) = navigate(route) {
    popUpTo("home") { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun MiraApp() {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    Scaffold(
        containerColor = Bg,
        bottomBar = { if (route != null && route in TABS) MiraBottomBar(route) { nav.goTab(it) } }
    ) { pad ->
        NavHost(nav, startDestination = "welcome", modifier = Modifier.padding(pad)) {
            composable("welcome") { WelcomeScreen({ nav.navigate("login") }, { nav.navigate("register") }) }
            composable("login") {
                LoginScreen({ nav.popBackStack() }, { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } }, { nav.navigate("register") })
            }
            composable("register") {
                RegisterScreen({ nav.popBackStack() }, { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } }, { nav.navigate("login") })
            }
            composable("home") { DashboardScreen({ nav.goTab("products") }, { nav.navigate("product/$it") }) }
            composable("products") { ProductListScreen({ nav.navigate("product_add") }, { nav.navigate("product/$it") }) }
            composable("product_add") { ProductFormScreen(null) { nav.popBackStack() } }
            composable("product/{id}", listOf(navArgument("id") { type = NavType.IntType })) {
                val id = it.arguments!!.getInt("id")
                ProductDetailScreen(id, { nav.popBackStack() }, { nav.navigate("product_edit/$id") })
            }
            composable("product_edit/{id}", listOf(navArgument("id") { type = NavType.IntType })) {
                ProductFormScreen(it.arguments!!.getInt("id")) { nav.popBackStack() }
            }
            composable("sales") { SalesScreen({ nav.navigate("sale_new") }, { nav.navigate("sale/$it") }) }
            composable("sale_new") {
                NewSaleScreen({ nav.popBackStack() }) { id -> nav.navigate("sale/$id") { popUpTo("sales") } }
            }
            composable("sale/{id}", listOf(navArgument("id") { type = NavType.StringType })) {
                SaleDetailScreen(it.arguments!!.getString("id")!!, { nav.popBackStack() }, { nav.navigate("sale_new") })
            }
            composable("profile") {
                ProfileScreen(
                    onBack = { nav.goTab("home") },
                    onLogout = { nav.navigate("welcome") { popUpTo("home") { inclusive = true } } }
                )
            }
        }
    }
}
