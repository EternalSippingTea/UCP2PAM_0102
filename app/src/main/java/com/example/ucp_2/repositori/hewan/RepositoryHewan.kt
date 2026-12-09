package com.example.ucp_2.repositori.hewan

import com.example.ucp_2.repositori.auth.TokenManager
import com.example.ucp_2.apiservice.ServiceApiTernak
import com.example.ucp_2.modeldata.DataHewan
import com.example.ucp_2.modeldata.HewanRequest
import com.example.ucp_2.modeldata.ResponsePesan
import com.example.ucp_2.modeldata.ResponseSatuHewan
import kotlinx.coroutines.flow.first

interface RepositoryHewan {
    suspend fun getSemuaHewan(): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun tambahHewan(hewan: HewanRequest): ResponseSatuHewan
    suspend fun editHewan(id: Int, hewan: HewanRequest): ResponseSatuHewan
    suspend fun hapusHewan(id: Int): ResponsePesan
}

class JaringanRepositoryHewan(
    private val serviceApi: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryHewan {

    // Authorization: ambil token yang tersimpan lalu jadikan format "Bearer <token>"
    private suspend fun bearer(): String = "Bearer ${tokenManager.token.first()}"

    override suspend fun getSemuaHewan(): List<DataHewan> =
        serviceApi.getSemuaHewan(bearer()).data

    override suspend fun getSatuHewan(id: Int): DataHewan =
        serviceApi.getSatuHewan(bearer(), id).data ?: throw Exception("Hewan tidak ditemukan")

    override suspend fun tambahHewan(hewan: HewanRequest): ResponseSatuHewan =
        serviceApi.tambahHewan(bearer(), hewan)

    override suspend fun editHewan(id: Int, hewan: HewanRequest): ResponseSatuHewan =
        serviceApi.editHewan(bearer(), id, hewan)

    override suspend fun hapusHewan(id: Int): ResponsePesan =
        serviceApi.hapusHewan(bearer(), id)
}
