package com.example.ucp_2.viewmodel.hewan

import com.example.ucp_2.viewmodel.ambilPesanError
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ucp_2.modeldata.DetailHewan
import com.example.ucp_2.modeldata.UIStateHewan
import com.example.ucp_2.modeldata.cekInput
import com.example.ucp_2.modeldata.toHewanRequest
import com.example.ucp_2.repositori.hewan.RepositoryHewan

class EntryViewModel(private val repositoryHewan: RepositoryHewan) : ViewModel() {
    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(detailHewan = detailHewan)
    }

    // Mengembalikan true jika berhasil disimpan
    suspend fun addHewan(): Boolean {
        val kesalahan = uiStateHewan.detailHewan.cekInput()
        if (kesalahan != null) {
            uiStateHewan = uiStateHewan.copy(pesanError = kesalahan)
            return false
        }

        return try {
            repositoryHewan.tambahHewan(uiStateHewan.detailHewan.toHewanRequest())
            true
        } catch (e: Exception) {
            uiStateHewan = uiStateHewan.copy(pesanError = ambilPesanError(e))
            false
        }
    }
}
