package com.example.ucp_2.viewmodel.auth

import com.example.ucp_2.viewmodel.ambilPesanError
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ucp_2.modeldata.UIStateLogin
import com.example.ucp_2.repositori.auth.RepositoryAuth

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiState by mutableStateOf(UIStateLogin())
        private set

    fun updateEmail(email: String) {
        uiState = uiState.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiState = uiState.copy(password = password, pesanError = null)
    }

    // Mengembalikan pesan kesalahan input, atau null jika input sudah benar
    private fun cekInput(): String? = when {
        uiState.email.isBlank() -> "Email wajib diisi"
        !uiState.email.contains("@") -> "Format email salah, contoh: nama@gmail.com"
        uiState.password.isBlank() -> "Password wajib diisi"
        else -> null
    }

    // Jika berhasil, token tersimpan di DataStore dan aplikasi otomatis pindah ke Home
    suspend fun login() {
        val kesalahan = cekInput()
        if (kesalahan != null) {
            uiState = uiState.copy(pesanError = kesalahan)
            return
        }

        try {
            repositoryAuth.login(uiState.email.trim(), uiState.password)
        } catch (e: Exception) {
            // contoh pesan dari backend: "User tidak ditemukan", "Password salah"
            uiState = uiState.copy(pesanError = ambilPesanError(e))
        }
    }
}
