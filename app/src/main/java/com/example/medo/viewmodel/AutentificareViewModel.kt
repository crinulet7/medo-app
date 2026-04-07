package com.example.medo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medo.repository.MedoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AutentificareViewModel : ViewModel() {

    private val repository = MedoRepository()

    private val _email    = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _parola   = MutableStateFlow("")
    val parola: StateFlow<String> = _parola

    private val _eroare   = MutableStateFlow<String?>(null)
    val eroare: StateFlow<String?> = _eroare

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun setEmail(v: String)  { _email.value  = v }
    fun setParola(v: String) { _parola.value = v }

    fun autentifica(onSuccess: (String, String) -> Unit) {
        when {
            !_email.value.contains("@") -> { _eroare.value = "Adresă de email invalidă"; return }
            _parola.value.length < 4    -> { _eroare.value = "Parola trebuie să aibă cel puțin 4 caractere"; return }
        }
        viewModelScope.launch {
            _isLoading.value = true
            _eroare.value    = null
            try {
                val pacient = repository.login(_email.value, _parola.value)
                if (pacient != null) {
                    onSuccess(pacient.nume, pacient.email)
                } else {
                    _eroare.value = "Email sau parolă incorectă"
                }
            } catch (e: Exception) {
                _eroare.value = "Eroare de conectare. Verificați conexiunea la internet."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
