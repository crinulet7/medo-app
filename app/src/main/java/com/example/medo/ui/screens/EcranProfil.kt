package com.example.medo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.medo.viewmodel.ProfilViewModel

@Composable
fun EcranProfil(
    onLogout: () -> Unit,
    vm: ProfilViewModel = viewModel()
) {
    val userNume  by vm.nume.collectAsStateWithLifecycle()
    val userEmail by vm.email.collectAsStateWithLifecycle()

    var showConfirmLogout by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header profil
        Surface(color = MaterialTheme.colorScheme.primary) {
            Column(
                modifier            = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape    = RoundedCornerShape(50),
                    color    = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                    modifier = Modifier.size(88.dp)
                ) {
                    Icon(
                        Icons.Default.Person,
                        null,
                        tint     = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text  = userNume.ifBlank { "Utilizator" },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text  = userEmail.ifBlank { "—" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Secțiune cont
        Text(
            text     = "Contul meu",
            style    = MaterialTheme.typography.labelLarge,
            color    = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier  = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape     = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column {
                ProfilRand(icon = Icons.Default.Person, titlu = "Nume",    valoare = userNume.ifBlank { "—" })
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                ProfilRand(icon = Icons.Default.Email,  titlu = "Email",   valoare = userEmail.ifBlank { "—" })
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                ProfilRand(icon = Icons.Default.Phone,  titlu = "Telefon", valoare = "Necompletat")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Secțiune app
        Text(
            text     = "Aplicație",
            style    = MaterialTheme.typography.labelLarge,
            color    = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier  = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape     = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column {
                ProfilRand(icon = Icons.Default.Notifications, titlu = "Notificări", valoare = "Activate")
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                ProfilRand(icon = Icons.Default.Language,      titlu = "Limbă",      valoare = "Română")
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                ProfilRand(icon = Icons.Default.Info,          titlu = "Versiune",   valoare = "1.0.0")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Buton logout
        OutlinedButton(
            onClick  = { showConfirmLogout = true },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
            shape    = MaterialTheme.shapes.medium,
            colors   = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.Logout, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Deconectare", style = MaterialTheme.typography.titleSmall)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Dialog confirmare logout
    if (showConfirmLogout) {
        AlertDialog(
            onDismissRequest = { showConfirmLogout = false },
            title   = { Text("Deconectare") },
            text    = { Text("Ești sigur că vrei să te deconectezi?") },
            confirmButton = {
                TextButton(onClick = { showConfirmLogout = false; onLogout() }) {
                    Text("Da, deconectează-mă", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmLogout = false }) {
                    Text("Anulează")
                }
            }
        )
    }
}

@Composable
private fun ProfilRand(icon: ImageVector, titlu: String, valoare: String) {
    Row(
        modifier          = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(titlu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valoare, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}
