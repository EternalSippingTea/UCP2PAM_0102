package com.example.ucp_2.viewmodel.hewan

import com.example.ucp_2.viewmodel.ambilPesanError
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp_2.modeldata.DataHewan
import com.example.ucp_2.repositori.hewan.RepositoryHewan
import com.example.ucp_2.uicontroller.route.hewan.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data class Success(val hewan: DataHewan) : StatusUiDetail
    data class Error(val pesan: String) : StatusUiDetail
    object Loading : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    var pesanErrorHapus by mutableStateOf<String?>(null)
        private set

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetail.Loading
            statusUiDetail = try {
                StatusUiDetail.Success(repositoryHewan.getSatuHewan(idHewan))
            } catch (e: Exception) {
                StatusUiDetail.Error(ambilPesanError(e))
            }
        }
    }

    // Mengembalikan true jika berhasil dihapus
    suspend fun hapusHewan(): Boolean {
        return try {
            repositoryHewan.hapusHewan(idHewan)
            true
        } catch (e: Exception) {
            pesanErrorHapus = ambilPesanError(e)
            false
        }
    }
}
