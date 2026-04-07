package com.example.medo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medo.repository.MedoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class InregistrareViewModel : ViewModel() {

    private val repository = MedoRepository()

    private val _nume      = MutableStateFlow("")
    val nume: StateFlow<String> = _nume

    private val _email     = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _parola    = MutableStateFlow("")
    val parola: StateFlow<String> = _parola

    private val _eroare    = MutableStateFlow<String?>(null)
    val eroare: StateFlow<String?> = _eroare

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun setNume(v: String)   { _nume.value   = v }
    fun setEmail(v: String)  { _email.value  = v }
    fun setParola(v: String) { _parola.value = v }

    fun inregistreaza(onSuccess: (String, String) -> Unit) {
        when {
            _nume.value.trim().length < 3 -> { _eroare.value = "Numele trebuie să aibă cel puțin 3 caractere"; return }
            !_email.value.contains("@")   -> { _eroare.value = "Adresă de email invalidă"; return }
            _parola.value.length < 6      -> { _eroare.value = "Parola trebuie să aibă cel puțin 6 caractere"; return }
        }
        viewModelScope.launch {
            _isLoading.value = true
            _eroare.value    = null
            try {
                val pacient = repository.register(_nume.value.trim(), _email.value.trim(), _parola.value)
                if (pacient != null) {
                    onSuccess(pacient.nume, pacient.email)
                } else {
                    _eroare.value = "Înregistrarea a eșuat. Emailul poate fi deja folosit."
                }
            } catch (e: Exception) {
                _eroare.value = "Eroare de conectare. Verificați conexiunea la internet."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
