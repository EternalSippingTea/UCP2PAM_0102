package com.example.ucp_2.viewmodel.hewan

import com.example.ucp_2.viewmodel.ambilPesanError
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp_2.modeldata.DetailHewan
import com.example.ucp_2.modeldata.UIStateHewan
import com.example.ucp_2.modeldata.cekInput
import com.example.ucp_2.modeldata.toHewanRequest
import com.example.ucp_2.modeldata.toUiStateHewan
import com.example.ucp_2.repositori.hewan.RepositoryHewan
import com.example.ucp_2.uicontroller.route.hewan.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                uiStateHewan = repositoryHewan.getSatuHewan(idHewan).toUiStateHewan()
            } catch (e: Exception) {
                uiStateHewan = uiStateHewan.copy(pesanError = ambilPesanError(e))
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(detailHewan = detailHewan)
    }

    // Mengembalikan true jika berhasil diupdate
    suspend fun editHewan(): Boolean {
        val kesalahan = uiStateHewan.detailHewan.cekInput()
        if (kesalahan != null) {
            uiStateHewan = uiStateHewan.copy(pesanError = kesalahan)
            return false
        }

        return try {
            repositoryHewan.editHewan(idHewan, uiStateHewan.detailHewan.toHewanRequest())
            true
        } catch (e: Exception) {
            uiStateHewan = uiStateHewan.copy(pesanError = ambilPesanError(e))
            false
        }
    }
}
