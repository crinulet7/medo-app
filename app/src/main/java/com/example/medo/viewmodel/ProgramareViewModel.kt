package com.example.medo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.medo.model.NouaProgramare
import com.example.medo.model.Programare
import com.example.medo.repository.MedoRepository
import com.example.medo.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Triplet: (eticheta zi scurtă, nr zi, data ISO) */
data class ZiDisponibila(val eticheta: String, val numarZi: String, val dataIso: String)

class ProgramareViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = MedoRepository()
    private val session    = SessionManager(app)

    private val _programari   = MutableStateFlow<List<Programare>>(emptyList())
    val programari: StateFlow<List<Programare>> = _programari

    private val _ziSelectata  = MutableStateFlow<ZiDisponibila?>(null)
    val ziSelectata: StateFlow<ZiDisponibila?> = _ziSelectata

    private val _oraSelectata = MutableStateFlow<String?>(null)
    val oraSelectata: StateFlow<String?> = _oraSelectata

    private val _confirmat    = MutableStateFlow(false)
    val confirmat: StateFlow<Boolean> = _confirmat

    private val _isLoading    = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    val zileDisponibile: List<ZiDisponibila> = generaZile()

    val oreDisponibile: List<String> = listOf(
        "08:00", "08:30", "09:00", "09:30",
        "10:00", "10:30", "11:00", "11:30",
        "13:00", "13:30", "14:00", "14:30",
        "15:00", "15:30", "16:00", "16:30"
    )

    init {
        if (zileDisponibile.isNotEmpty()) _ziSelectata.value = zileDisponibile.first()
    }

    fun incarcaProgramari() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _programari.value = repository.getProgramari(session.getPacientId())
            } catch (e: Exception) {
                _errorMessage.value = "Eroare la încărcarea programărilor"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selecteazaZiua(zi: ZiDisponibila)  { _ziSelectata.value  = zi; _oraSelectata.value = null }
    fun selecteazaOra(ora: String)         { _oraSelectata.value = ora }

    fun confirmaBooking(medicId: Int) {
        val zi  = _ziSelectata.value  ?: return
        val ora = _oraSelectata.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val medic    = repository.getMedicById(medicId)
                val programare = NouaProgramare(
                    patientId = session.getPacientId(),
                    doctorId  = medicId,
                    clinicId  = medic.clinicaId,
                    data      = zi.dataIso,
                    ora       = ora
                )
                val ok = repository.addProgramare(programare)
                if (ok) {
                    _confirmat.value = true
                } else {
                    _errorMessage.value = "Eroare la salvarea programării. Reîncercați."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Eroare de conectare. Verificați internetul."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetConfirmare()    { _confirmat.value    = false }
    fun clearErrorMessage()  { _errorMessage.value = null  }

    private fun generaZile(): List<ZiDisponibila> {
        val roLocale = Locale("ro", "RO")
        val dayFmt   = SimpleDateFormat("EEE", roLocale)
        val numFmt   = SimpleDateFormat("dd", Locale.getDefault())
        val isoFmt   = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return (0..6).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            ZiDisponibila(
                eticheta = dayFmt.format(cal.time).uppercase(roLocale),
                numarZi  = numFmt.format(cal.time),
                dataIso  = isoFmt.format(cal.time)
            )
        }
    }
}
