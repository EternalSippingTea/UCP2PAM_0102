package com.example.ucp_2.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp_2.repositori.auth.RepositoryAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Memantau token di DataStore untuk menentukan halaman awal:
 * null  = masih membaca DataStore
 * true  = token ada  -> tampilkan halaman Home
 * false = token kosong -> tampilkan halaman Login
 * Saat login / logout, token berubah sehingga halaman otomatis berpindah.
 */
class SessionViewModel(repositoryAuth: RepositoryAuth) : ViewModel() {
    val sudahLogin: StateFlow<Boolean?> = repositoryAuth.token
        .map { it.isNotBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )
}
