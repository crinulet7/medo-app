package com.example.medo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.medo.model.Clinica
import com.example.medo.ui.theme.StatusConfirmat
import com.example.medo.viewmodel.ClinicaViewModel
import com.example.medo.viewmodel.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranClinici(
    navController: NavController,
    vm: ClinicaViewModel = viewModel()
) {
    val clinici           by vm.cliniciFiltrate.collectAsStateWithLifecycle()
    val searchQuery       by vm.searchQuery.collectAsStateWithLifecycle()
    val sortOrder         by vm.sortOrder.collectAsStateWithLifecycle()
    val selectedSpecialty by vm.selectedSpecialty.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar + search
        Surface(shadowElevation = 2.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text  = "Clinici",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value         = searchQuery,
                    onValueChange = vm::setSearchQuery,
                    placeholder   = { Text("Caută după nume sau adresă...") },
                    leadingIcon   = { Icon(Icons.Default.Search, null) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(28.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Specialty filter badge
                if (selectedSpecialty != null) {
                    FilterChip(
                        selected = true,
                        onClick  = { vm.setSpecialtyFilter(null) },
                        label    = { Text(selectedSpecialty!!) },
                        trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Șterge filtrul", modifier = Modifier.size(16.dp)) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Sort chips
                Row(
                    modifier              = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SortOrder.values().forEach { order ->
                        val label = when (order) {
                            SortOrder.RECOMANDATE -> "Recomandate"
                            SortOrder.RATING      -> "Rating"
                            SortOrder.NUME        -> "Nume"
                        }
                        FilterChip(
                            selected = sortOrder == order,
                            onClick  = { vm.setSortOrder(order) },
                            label    = { Text(label) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding        = PaddingValues(16.dp),
            verticalArrangement   = Arrangement.spacedBy(12.dp)
        ) {
            items(clinici, key = { it.id }) { clinica ->
                CardClinica(clinica = clinica, onClick = {
                    navController.navigate("detalii_clinica/${clinica.id}")
                })
            }
        }
    }
}

@Composable
fun CardClinica(clinica: Clinica, onClick: () -> Unit) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape    = RoundedCornerShape(12.dp),
                color    = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector        = Icons.Default.LocalHospital,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.primary,
                    modifier           = Modifier.padding(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = clinica.nume,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        null,
                        tint     = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text  = clinica.adresa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                RatingBar(rating = clinica.rating)
            }
            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RatingBar(rating: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { i ->
            Icon(
                imageVector        = if (i < rating.toInt()) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = null,
                tint               = StatusConfirmat,
                modifier           = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text  = "$rating",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
