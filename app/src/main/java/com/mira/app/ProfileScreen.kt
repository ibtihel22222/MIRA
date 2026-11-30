package com.mira.app

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

@Composable
private fun IconBubble(icon: ImageVector) {
    Box(Modifier.size(30.dp).clip(CircleShape).background(PinkLight), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Pink, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBubble(icon)
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 12.sp, color = TextDark, modifier = Modifier.weight(1f))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.End)
    }
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, subtitle: String, trailing: @Composable () -> Unit, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBubble(icon)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 10.sp, color = Gray)
        }
        trailing()
    }
}

@Composable
fun ProfileScreen(onBack: () -> Unit, onLogout: () -> Unit) {
    val ctx = LocalContext.current
    fun soon(t: String) = Toast.makeText(ctx, "$t : bientôt disponible", Toast.LENGTH_SHORT).show()

    var editing by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("Ibtihel Loueti") }
    var email by remember { mutableStateOf("ibtihel.loueti@gmail.com") }
    var phone by remember { mutableStateOf("+216 98 765 432") }
    var address by remember { mutableStateOf("Tunis, Tunisie") }
    var birth by remember { mutableStateOf("14/04/2003") }
    var darkMode by remember { mutableStateOf(true) }

    Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState())) {
        // Barre du haut : retour · logo · notifications
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundAction(Icons.Outlined.ArrowBack, onBack)
            Spacer(Modifier.weight(1f))
            MiraLogo(scale = 0.6f)
            Spacer(Modifier.weight(1f))
            RoundAction(Icons.Outlined.Notifications) { soon("Notifications") }
        }

        // Carte profil
        MiraCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = PinkLight) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Box(Modifier.size(72.dp).clip(CircleShape).background(Color.White).border(2.dp, Pink, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Person, null, tint = Pink, modifier = Modifier.size(40.dp))
                    }
                    Box(Modifier.align(Alignment.BottomEnd).size(24.dp).clip(CircleShape).background(Pink)
                        .clickable { soon("Changer la photo") }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Edit, null, tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(email, fontSize = 12.sp, color = Gray)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WorkspacePremium, null, tint = Pink, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Membre Premium", fontSize = 10.sp, color = Pink, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Informations personnelles
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Informations personnelles", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Row(Modifier.clickable { editing = !editing }.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (editing) Icons.Outlined.Check else Icons.Outlined.Edit, null, tint = Pink, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (editing) "Enregistrer" else "Modifier", fontSize = 12.sp, color = Pink, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(8.dp))
            MiraCard(Modifier.fillMaxWidth()) {
                if (editing) {
                    MiraField("Nom complet", name, { name = it }, icon = Icons.Outlined.Person)
                    Spacer(Modifier.height(8.dp))
                    MiraField("Email", email, { email = it }, icon = Icons.Outlined.Email, keyboard = KeyboardType.Email)
                    Spacer(Modifier.height(8.dp))
                    MiraField("Numéro de téléphone", phone, { phone = it }, icon = Icons.Outlined.Phone, keyboard = KeyboardType.Phone)
                    Spacer(Modifier.height(8.dp))
                    MiraField("Adresse", address, { address = it }, icon = Icons.Outlined.LocationOn)
                    Spacer(Modifier.height(8.dp))
                    MiraField("Date de naissance", birth, { birth = it }, icon = Icons.Outlined.CalendarMonth)
                } else {
                    InfoRow(Icons.Outlined.Person, "Nom complet", name)
                    InfoRow(Icons.Outlined.Email, "Email", email)
                    InfoRow(Icons.Outlined.Phone, "Numéro de téléphone", phone)
                    InfoRow(Icons.Outlined.LocationOn, "Adresse", address)
                    InfoRow(Icons.Outlined.CalendarMonth, "Date de naissance", birth)
                }
            }

            // Paramètres
            Spacer(Modifier.height(20.dp))
            Text("Paramètres", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val chevron: @Composable () -> Unit = { Icon(Icons.Outlined.ChevronRight, null, tint = Gray) }
            MiraCard(Modifier.fillMaxWidth()) {
                SettingRow(Icons.Outlined.Notifications, "Notifications", "Gérez vos notifications", chevron) { soon("Notifications") }
                SettingRow(Icons.Outlined.Shield, "Sécurité", "Mot de passe et sécurité du compte", chevron) { soon("Sécurité") }
                SettingRow(Icons.Outlined.Language, "Langue", "Français", chevron) { soon("Langue") }
                SettingRow(Icons.Outlined.DarkMode, "Apparence", "Mode clair", {
                    Switch(darkMode, { darkMode = it }, colors = SwitchDefaults.colors(checkedTrackColor = Pink))
                })
                SettingRow(Icons.Outlined.Info, "Aide & Support", "FAQ, contactez-nous", chevron) { soon("Aide & Support") }
            }

            Spacer(Modifier.height(20.dp))
            PrimaryButton("Se déconnecter", onLogout, icon = Icons.Outlined.PowerSettingsNew, soft = true)
        }
    }
}
