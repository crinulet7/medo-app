package com.example.medo.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.medo.viewmodel.ClinicaViewModel

private data class DestinatieTabs(
    val titlu: String,
    val iconActiv: ImageVector,
    val iconInactiv: ImageVector
)

private val tabs = listOf(
    DestinatieTabs("Acasă",       Icons.Filled.Home,          Icons.Outlined.Home),
    DestinatieTabs("Clinici",     Icons.Filled.LocalHospital,  Icons.Outlined.LocalHospital),
    DestinatieTabs("Programări",  Icons.Filled.CalendarMonth,  Icons.Outlined.CalendarMonth),
    DestinatieTabs("Profil",      Icons.Filled.Person,         Icons.Outlined.Person)
)

@Composable
fun EcranPrincipal(
    navController: NavController,
    userNume: String,
    onLogout: () -> Unit
) {
    var tabSelectat by rememberSaveable { mutableIntStateOf(0) }
    val clinicaVm: ClinicaViewModel = viewModel()

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, dest ->
                    NavigationBarItem(
                        selected  = tabSelectat == index,
                        onClick   = { tabSelectat = index },
                        icon      = {
                            Icon(
                                if (tabSelectat == index) dest.iconActiv else dest.iconInactiv,
                                contentDescription = dest.titlu
                            )
                        },
                        label     = { Text(dest.titlu) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (tabSelectat) {
                0 -> EcranAcasa(
                    userNume      = userNume,
                    navController = navController,
                    onSpecialtyClick = { spec ->
                        clinicaVm.setSpecialtyFilter(spec)
                        tabSelectat = 1
                    }
                )
                1 -> EcranClinici(navController = navController, vm = clinicaVm)
                2 -> EcranProgramarile()
                3 -> EcranProfil(onLogout = onLogout)
            }
        }
    }
}
