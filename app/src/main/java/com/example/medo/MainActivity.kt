package com.example.medo

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.medo.ui.screens.*
import com.example.medo.ui.theme.MedoTheme
import com.example.medo.utils.SessionManager
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null
    private val isDark = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        lightSensor   = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        val sessionManager = SessionManager(applicationContext)

        setContent {
            MedoTheme(darkTheme = isDark.value) {
                val navController = rememberNavController()

                var userNume  by remember { mutableStateOf("") }
                var userEmail by remember { mutableStateOf("") }

                // Destinație de start: dacă utilizatorul e deja logat, sări peste splash
                val startDestination = if (sessionManager.isLoggedIn()) {
                    userNume  = sessionManager.getNume()
                    userEmail = sessionManager.getEmail()
                    "principal"
                } else {
                    "splash"
                }

                NavHost(navController = navController, startDestination = startDestination) {

                    // ── Splash ──────────────────────────────────────────────────────
                    composable("splash") {
                        EcranSplash(onTimeout = {
                            navController.navigate("autentificare") {
                                popUpTo("splash") { inclusive = true }
                            }
                        })
                    }

                    // ── Autentificare ───────────────────────────────────────────────
                    composable("autentificare") {
                        EcranAutentificare(
                            onSuccess = { nume, email ->
                                userNume  = nume
                                userEmail = email
                                sessionManager.saveSession(1, nume, email)
                                navController.navigate("principal") {
                                    popUpTo("autentificare") { inclusive = true }
                                }
                            },
                            onNavigateToRegister = { navController.navigate("inregistrare") }
                        )
                    }

                    // ── Înregistrare ────────────────────────────────────────────────
                    composable("inregistrare") {
                        EcranInregistrare(
                            onSuccess = { nume, email ->
                                userNume  = nume
                                userEmail = email
                                sessionManager.saveSession(1, nume, email)
                                navController.navigate("principal") {
                                    popUpTo("autentificare") { inclusive = true }
                                }
                            },
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // ── Principal (bottom nav) ───────────────────────────────────────
                    composable("principal") {
                        EcranPrincipal(
                            navController = navController,
                            userNume      = userNume,
                            onLogout      = {
                                sessionManager.clearSession()
                                userNume  = ""
                                userEmail = ""
                                navController.navigate("autentificare") {
                                    popUpTo("principal") { inclusive = true }
                                }
                            }
                        )
                    }

                    // ── Detalii clinică ─────────────────────────────────────────────
                    composable(
                        route     = "detalii_clinica/{clinicaId}",
                        arguments = listOf(navArgument("clinicaId") { type = NavType.IntType })
                    ) { back ->
                        EcranDetaliiClinica(
                            clinicaId     = back.arguments!!.getInt("clinicaId"),
                            navController = navController
                        )
                    }

                    // ── Detalii medic ───────────────────────────────────────────────
                    composable(
                        route     = "detalii_medic/{medicId}",
                        arguments = listOf(navArgument("medicId") { type = NavType.IntType })
                    ) { back ->
                        EcranDetaliiMedic(
                            medicId       = back.arguments!!.getInt("medicId"),
                            navController = navController
                        )
                    }

                    // ── Programare ──────────────────────────────────────────────────
                    composable(
                        route = "programare/{medicId}/{numeMedic}/{specializare}",
                        arguments = listOf(
                            navArgument("medicId")     { type = NavType.IntType },
                            navArgument("numeMedic")   { type = NavType.StringType },
                            navArgument("specializare"){ type = NavType.StringType }
                        )
                    ) { back ->
                        val numeMedic   = URLDecoder.decode(back.arguments!!.getString("numeMedic")!!, StandardCharsets.UTF_8.name())
                        val specializare = URLDecoder.decode(back.arguments!!.getString("specializare")!!, StandardCharsets.UTF_8.name())
                        EcranProgramare(
                            medicId      = back.arguments!!.getInt("medicId"),
                            numeMedic    = numeMedic,
                            specializare = specializare,
                            userNume     = userNume,
                            navController = navController
                        )
                    }
                }
            }
        }
    }

    // ── Senzor de lumină ──────────────────────────────────────────────────────────
    override fun onResume() {
        super.onResume()
        lightSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
            isDark.value = event.values[0] < 10f
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
