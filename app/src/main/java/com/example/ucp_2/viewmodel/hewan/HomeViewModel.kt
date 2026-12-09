package com.example.ucp_2.viewmodel.hewan

import com.example.ucp_2.viewmodel.ambilPesanError
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp_2.modeldata.DataHewan
import com.example.ucp_2.repositori.auth.RepositoryAuth
import com.example.ucp_2.repositori.hewan.RepositoryHewan
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = listOf()) : StatusUiHewan
    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var kataKunci by mutableStateOf("")
        private set

    val username: StateFlow<String> = repositoryAuth.username
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        )

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            statusUiHewan = try {
                StatusUiHewan.Success(repositoryHewan.getSemuaHewan())
            } catch (e: Exception) {
                StatusUiHewan.Error(ambilPesanError(e))
            }
        }
    }

    fun updateKataKunci(kata: String) {
        kataKunci = kata
    }

    // Search: cari berdasarkan nama atau jenis hewan
    fun cariHewan(daftar: List<DataHewan>): List<DataHewan> {
        return daftar.filter {
            it.nama.contains(kataKunci, ignoreCase = true) ||
                it.jenis.contains(kataKunci, ignoreCase = true)
        }
    }

    // Token dihapus -> aplikasi otomatis kembali ke halaman Login
    suspend fun logout() {
        repositoryAuth.logout()
    }
}
