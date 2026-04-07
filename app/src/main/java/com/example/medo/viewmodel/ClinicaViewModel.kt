package com.example.medo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medo.model.Clinica
import com.example.medo.model.Medic
import com.example.medo.repository.MedoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class SortOrder { RECOMANDATE, RATING, NUME }

class ClinicaViewModel : ViewModel() {

    private val repository = MedoRepository()

    private val _toateClinicile   = MutableStateFlow<List<Clinica>>(emptyList())
    private val _cliniciFiltrate  = MutableStateFlow<List<Clinica>>(emptyList())
    val cliniciFiltrate: StateFlow<List<Clinica>> = _cliniciFiltrate

    private val _searchQuery      = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedSpecialty = MutableStateFlow<String?>(null)
    val selectedSpecialty: StateFlow<String?> = _selectedSpecialty

    private val _sortOrder        = MutableStateFlow(SortOrder.RECOMANDATE)
    val sortOrder: StateFlow<SortOrder> = _sortOrder

    private val _clinicaSelectata = MutableStateFlow<Clinica?>(null)
    val clinicaSelectata: StateFlow<Clinica?> = _clinicaSelectata

    private val _medici           = MutableStateFlow<List<Medic>>(emptyList())
    val medici: StateFlow<List<Medic>> = _medici

    private val _medicSelectat    = MutableStateFlow<Medic?>(null)
    val medicSelectat: StateFlow<Medic?> = _medicSelectat

    private val _isLoading        = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage     = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _toateClinicile.value = repository.getClinici()
                applyFilters()
            } catch (e: Exception) {
                _errorMessage.value = "Eroare la încărcarea clinicilor"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
        applyFilters()
    }

    fun setSpecialtyFilter(spec: String?) {
        _selectedSpecialty.value = spec
        _searchQuery.value = ""
        applyFilters()
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
        applyFilters()
    }

    private fun applyFilters() {
        val q    = _searchQuery.value
        val spec = _selectedSpecialty.value

        var result = _toateClinicile.value
        if (spec != null)    result = result.filter { it.specialitati.contains(spec) }
        if (q.isNotBlank())  result = result.filter {
            it.nume.contains(q, ignoreCase = true) || it.adresa.contains(q, ignoreCase = true)
        }
        _cliniciFiltrate.value = when (_sortOrder.value) {
            SortOrder.RECOMANDATE -> result
            SortOrder.RATING      -> result.sortedByDescending { it.rating }
            SortOrder.NUME        -> result.sortedBy { it.nume }
        }
    }

    fun selecteazaClinica(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val clinica = _toateClinicile.value.find { it.id == id }
                    ?: repository.getClinicaById(id)
                _clinicaSelectata.value = clinica
                _medici.value           = repository.getMediciByClinica(id)
            } catch (e: Exception) {
                _errorMessage.value = "Eroare la încărcarea clinicii"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selecteazaMedic(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _medicSelectat.value = _medici.value.find { it.id == id }
                    ?: repository.getMedicById(id)
            } catch (e: Exception) {
                _errorMessage.value = "Eroare la încărcarea medicului"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
