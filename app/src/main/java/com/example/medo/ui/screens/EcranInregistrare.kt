package com.example.medo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.medo.viewmodel.InregistrareViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranInregistrare(
    onSuccess: (String, String) -> Unit,
    onNavigateBack: () -> Unit,
    vm: InregistrareViewModel = viewModel()
) {
    val nume      by vm.nume.collectAsStateWithLifecycle()
    val email     by vm.email.collectAsStateWithLifecycle()
    val parola    by vm.parola.collectAsStateWithLifecycle()
    val eroare    by vm.eroare.collectAsStateWithLifecycle()
    val isLoading by vm.isLoading.collectAsStateWithLifecycle()

    var parolaVizibila by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cont nou") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isLoading) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Înapoi")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text  = "Creează un cont",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text      = "Înregistrează-te pentru a face programări",
                style     = MaterialTheme.typography.bodyMedium,
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value         = nume,
                onValueChange = vm::setNume,
                label         = { Text("Nume complet") },
                leadingIcon   = { Icon(Icons.Default.Person, null) },
                singleLine    = true,
                enabled       = !isLoading,
                modifier      = Modifier.fillMaxWidth(),
                shape         = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value           = email,
                onValueChange   = vm::setEmail,
                label           = { Text("Email") },
                leadingIcon     = { Icon(Icons.Default.Email, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine      = true,
                enabled         = !isLoading,
                modifier        = Modifier.fillMaxWidth(),
                shape           = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value                = parola,
                onValueChange        = vm::setParola,
                label                = { Text("Parolă") },
                leadingIcon          = { Icon(Icons.Default.Lock, null) },
                trailingIcon         = {
                    IconButton(onClick = { parolaVizibila = !parolaVizibila }) {
                        Icon(
                            if (parolaVizibila) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null
                        )
                    }
                },
                visualTransformation = if (parolaVizibila) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions      = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine           = true,
                enabled              = !isLoading,
                modifier             = Modifier.fillMaxWidth(),
                shape                = MaterialTheme.shapes.medium
            )

            if (eroare != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text      = eroare!!,
                    color     = MaterialTheme.colorScheme.error,
                    style     = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick  = { if (!isLoading) vm.inregistreaza(onSuccess) },
                enabled  = !isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = MaterialTheme.shapes.medium
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color       = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Creează cont", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ai deja cont?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onNavigateBack, enabled = !isLoading) {
                    Text("Intră în cont", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
