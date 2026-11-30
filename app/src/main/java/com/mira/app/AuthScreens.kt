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
fun WelcomeScreen(onLogin: () -> Unit, onRegister: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.White).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        MiraLogo(scale = 1.5f)
        Spacer(Modifier.height(48.dp))
        Text("Bienvenue chez MIRA", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Découvrez un univers de parfums, de beauté et d'élégance.", fontSize = 13.sp, color = Gray, textAlign = TextAlign.Center)
        Spacer(Modifier.weight(1f))
        PrimaryButton("SE CONNECTER", onLogin)
        Spacer(Modifier.height(12.dp))
        PrimaryButton("CRÉER UN COMPTE", onRegister, soft = true)
        Spacer(Modifier.height(16.dp))
        Text("Votre beauté, notre passion.", fontSize = 11.sp, color = Gray)
    }
}

@Composable
fun LoginScreen(onBack: () -> Unit, onSuccess: () -> Unit, onRegister: () -> Unit) {
    val ctx = LocalContext.current
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState())) {
        MiraTopBar("", onBack = onBack)
        Column(Modifier.padding(horizontal = 24.dp)) {
            MiraLogo(Modifier.fillMaxWidth(), scale = 0.9f)
            Spacer(Modifier.height(24.dp))
            Text("Bon retour !", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Connectez-vous à votre espace MIRA.", fontSize = 13.sp, color = Gray)
            Spacer(Modifier.height(24.dp))
            MiraField("Adresse e-mail", email, { email = it }, "exemple@email.com", Icons.Outlined.Email, keyboard = KeyboardType.Email)
            Spacer(Modifier.height(16.dp))
            MiraField("Mot de passe", pass, { pass = it }, "••••••••", Icons.Outlined.Lock, password = true)
            Text("Mot de passe oublié ?", fontSize = 11.sp, color = Pink, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.End).padding(top = 8.dp))
            Spacer(Modifier.height(24.dp))
            PrimaryButton("SE CONNECTER", {
                if (email.isBlank() || pass.isBlank()) Toast.makeText(ctx, "Renseignez e-mail et mot de passe", Toast.LENGTH_SHORT).show()
                else onSuccess()
            })
            Spacer(Modifier.height(20.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Vous n'avez pas encore de compte ?", fontSize = 11.sp, color = Gray)
                Text("Créer un compte", fontSize = 12.sp, color = Pink, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onRegister() }.padding(4.dp))
            }
        }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit, onSuccess: () -> Unit, onLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var terms by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState())) {
        MiraTopBar("", onBack = onBack)
        Column(Modifier.padding(horizontal = 24.dp)) {
            MiraLogo(Modifier.fillMaxWidth(), scale = 0.7f)
            Spacer(Modifier.height(12.dp))
            Text("Créer un compte", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Rejoignez l'univers MIRA en quelques étapes.", fontSize = 13.sp, color = Gray)
            Spacer(Modifier.height(16.dp))
            MiraField("Nom complet", name, { name = it }, "Votre nom et prénom", Icons.Outlined.Person)
            Spacer(Modifier.height(12.dp))
            MiraField("Adresse e-mail", email, { email = it }, "exemple@email.com", Icons.Outlined.Email, keyboard = KeyboardType.Email)
            Spacer(Modifier.height(12.dp))
            MiraField("Numéro de téléphone", phone, { phone = it }, "+216 XX XXX XXX", Icons.Outlined.Phone, keyboard = KeyboardType.Phone)
            Spacer(Modifier.height(12.dp))
            MiraField("Mot de passe", pass, { pass = it }, "••••••••", Icons.Outlined.Lock, password = true)
            Spacer(Modifier.height(12.dp))
            MiraField("Confirmer le mot de passe", confirm, { confirm = it }, "••••••••", Icons.Outlined.Lock, password = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(terms, { terms = it }, colors = CheckboxDefaults.colors(checkedColor = Pink))
                Text("J'accepte les ", fontSize = 11.sp, color = Gray)
                Text("conditions d'utilisation", fontSize = 11.sp, color = Pink, fontWeight = FontWeight.SemiBold)
            }
            error?.let { Text(it, color = Red, fontSize = 12.sp) }
            Spacer(Modifier.height(8.dp))
            PrimaryButton("CRÉER MON COMPTE", {
                error = when {
                    name.isBlank() || email.isBlank() || pass.isBlank() -> "Veuillez remplir tous les champs."
                    pass != confirm -> "Les mots de passe ne correspondent pas."
                    !terms -> "Acceptez les conditions d'utilisation."
                    else -> null
                }
                if (error == null) onSuccess()
            })
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Déjà membre ?", fontSize = 11.sp, color = Gray)
                Text("Se connecter", fontSize = 12.sp, color = Pink, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onLogin() }.padding(4.dp))
            }
        }
    }
}
