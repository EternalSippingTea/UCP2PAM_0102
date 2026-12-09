package com.example.ucp_2.viewmodel.auth

import com.example.ucp_2.viewmodel.ambilPesanError
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ucp_2.modeldata.UIStateRegister
import com.example.ucp_2.repositori.auth.RepositoryAuth

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiState by mutableStateOf(UIStateRegister())
        private set

    fun updateUsername(username: String) {
        uiState = uiState.copy(username = username, pesanError = null)
    }

    fun updateEmail(email: String) {
        uiState = uiState.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiState = uiState.copy(password = password, pesanError = null)
    }

    // Aturan sama dengan validasi register di backend
    private fun cekInput(): String? = when {
        uiState.username.isBlank() -> "Username wajib diisi"
        uiState.username.trim().length < 3 -> "Username minimal 3 karakter"
        uiState.username.trim().contains(" ") -> "Username tidak boleh mengandung spasi"
        uiState.email.isBlank() -> "Email wajib diisi"
        !uiState.email.contains("@") -> "Format email salah, contoh: nama@gmail.com"
        uiState.password.length < 8 -> "Password minimal 8 karakter"
        else -> null
    }

    suspend fun register() {
        val kesalahan = cekInput()
        if (kesalahan != null) {
            uiState = uiState.copy(pesanError = kesalahan)
            return
        }

        try {
            repositoryAuth.register(uiState.username.trim(), uiState.email.trim(), uiState.password)
            uiState = uiState.copy(berhasil = true)
        } catch (e: Exception) {
            // contoh pesan dari backend: "Email sudah digunakan", "Username sudah digunakan"
            uiState = uiState.copy(pesanError = ambilPesanError(e))
        }
    }
}
