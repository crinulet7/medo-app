package com.example.medo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medo.model.Clinica
import com.example.medo.model.Medic
import com.example.medo.model.Specializare
import com.example.medo.repository.MedoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class RezultatCautare {
    data class ClinicaResult(val clinica: Clinica) : RezultatCautare()
    data class MedicResult(val medic: Medic)       : RezultatCautare()
}

class AcasaViewModel : ViewModel() {

    private val repository = MedoRepository()

    private val _cliniciRecomandate = MutableStateFlow<List<Clinica>>(emptyList())
    val cliniciRecomandate: StateFlow<List<Clinica>> = _cliniciRecomandate

    private val _specializari = MutableStateFlow<List<Specializare>>(emptyList())
    val specializari: StateFlow<List<Specializare>> = _specializari

    private val _searchQuery  = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchResults = MutableStateFlow<List<RezultatCautare>>(emptyList())
    val searchResults: StateFlow<List<RezultatCautare>> = _searchResults

    private val _isLoading    = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private var toateClinicile: List<Clinica> = emptyList()
    private var totiMedicii:    List<Medic>   = emptyList()

    init {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                toateClinicile             = repository.getClinici()
                totiMedicii                = repository.getAllMedici()
                _cliniciRecomandate.value  = toateClinicile.sortedByDescending { it.rating }.take(4)
                _specializari.value        = repository.getSpecializari()
            } catch (e: Exception) {
                _errorMessage.value = "Eroare la încărcarea datelor"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
        if (q.isBlank()) { _searchResults.value = emptyList(); return }

        val cliniciGasite = toateClinicile
            .filter { it.nume.contains(q, ignoreCase = true) || it.adresa.contains(q, ignoreCase = true) }
            .map { RezultatCautare.ClinicaResult(it) }
        val mediciGasiti = totiMedicii
            .filter { it.nume.contains(q, ignoreCase = true) || it.specializare.contains(q, ignoreCase = true) }
            .map { RezultatCautare.MedicResult(it) }
        _searchResults.value = cliniciGasite + mediciGasiti
    }
}
