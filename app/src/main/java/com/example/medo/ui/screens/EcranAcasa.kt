package com.example.medo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.medo.model.Clinica
import com.example.medo.model.Specializare
import com.example.medo.ui.theme.StatusConfirmat
import com.example.medo.viewmodel.AcasaViewModel
import com.example.medo.viewmodel.RezultatCautare

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranAcasa(
    userNume: String,
    navController: NavController,
    onSpecialtyClick: (String) -> Unit,
    vm: AcasaViewModel = viewModel()
) {
    val clinici       by vm.cliniciRecomandate.collectAsStateWithLifecycle()
    val specializari  by vm.specializari.collectAsStateWithLifecycle()
    val searchQuery   by vm.searchQuery.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Surface(color = MaterialTheme.colorScheme.primary) {
            Column(modifier = Modifier.padding(20.dp).padding(top = 16.dp)) {
                Text(
                    text  = "Bună ziua, $userNume!",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text  = "Cum te simți astăzi?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value         = searchQuery,
                    onValueChange = vm::setSearchQuery,
                    placeholder   = { Text("Caută clinici sau medici...", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)) },
                    leadingIcon   = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onPrimary) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(28.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = MaterialTheme.colorScheme.onPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                        focusedTextColor     = MaterialTheme.colorScheme.onPrimary,
                        unfocusedTextColor   = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        if (searchQuery.isNotBlank()) {
            // Search results view
            if (searchResults.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text  = "Niciun rezultat pentru \"$searchQuery\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(searchResults) { result ->
                        when (result) {
                            is RezultatCautare.ClinicaResult -> {
                                val c = result.clinica
                                ListItem(
                                    headlineContent   = { Text(c.nume, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)) },
                                    supportingContent = { Text(c.adresa, style = MaterialTheme.typography.bodySmall) },
                                    leadingContent    = {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(Icons.Default.LocalHospital, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp))
                                        }
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { navController.navigate("detalii_clinica/${c.id}") }
                                )
                            }
                            is RezultatCautare.MedicResult -> {
                                val m = result.medic
                                ListItem(
                                    headlineContent   = { Text(m.nume, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)) },
                                    supportingContent = { Text(m.specializare, style = MaterialTheme.typography.bodySmall) },
                                    leadingContent    = {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(8.dp))
                                        }
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { navController.navigate("detalii_medic/${m.id}") }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Normal home content
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text     = "Clinici recomandate",
                    style    = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(clinici) { clinica ->
                        CardClinicaMica(clinica = clinica, onClick = {
                            navController.navigate("detalii_clinica/${clinica.id}")
                        })
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text     = "Specialități",
                    style    = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns       = GridCells.Fixed(3),
                    modifier      = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(220.dp),
                    verticalArrangement   = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    userScrollEnabled     = false
                ) {
                    items(specializari) { spec ->
                        CardSpecializare(
                            specializare = spec,
                            onClick      = { onSpecialtyClick(spec.nume) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CardClinicaMica(clinica: Clinica, onClick: () -> Unit) {
    Card(
        modifier  = Modifier
            .width(200.dp)
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector        = Icons.Default.LocalHospital,
                contentDescription = null,
                tint               = MaterialTheme.colorScheme.primary,
                modifier           = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text     = clinica.nume,
                style    = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, null, tint = StatusConfirmat, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "${clinica.rating}", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text     = clinica.adresa,
                style    = MaterialTheme.typography.bodySmall,
                color    = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun CardSpecializare(specializare: Specializare, onClick: () -> Unit) {
    val icon = when (specializare.nume) {
        "Cardiologie"  -> Icons.Default.Favorite
        "Dermatologie" -> Icons.Default.Face
        "Pediatrie"    -> Icons.Default.ChildCare
        "Ortopedie"    -> Icons.Default.AccessibilityNew
        "Neurologie"   -> Icons.Default.Psychology
        "Oftalmologie" -> Icons.Default.RemoveRedEye
        else           -> Icons.Default.MedicalServices
    }
    Surface(
        shape    = RoundedCornerShape(12.dp),
        color    = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier            = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text      = specializare.nume,
                style     = MaterialTheme.typography.labelSmall,
                color     = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines  = 2
            )
        }
    }
}
