package com.example.medo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.medo.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProfilViewModel(app: Application) : AndroidViewModel(app) {

    private val session = SessionManager(app)

    private val _nume  = MutableStateFlow(session.getNume())
    val nume: StateFlow<String> = _nume

    private val _email = MutableStateFlow(session.getEmail())
    val email: StateFlow<String> = _email

    fun refresh() {
        _nume.value  = session.getNume()
        _email.value = session.getEmail()
    }
}
