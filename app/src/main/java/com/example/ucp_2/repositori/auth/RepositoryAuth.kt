package com.example.ucp_2.repositori.auth

import com.example.ucp_2.apiservice.ServiceApiTernak
import com.example.ucp_2.modeldata.LoginRequest
import com.example.ucp_2.modeldata.LoginResponse
import com.example.ucp_2.modeldata.RegisterRequest
import com.example.ucp_2.modeldata.RegisterResponse
import kotlinx.coroutines.flow.Flow

interface RepositoryAuth {
    val token: Flow<String>
    val username: Flow<String>
    suspend fun login(email: String, password: String): LoginResponse
    suspend fun register(username: String, email: String, password: String): RegisterResponse
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override val token: Flow<String> = tokenManager.token

    override val username: Flow<String> = tokenManager.username

    // Authentication: kirim email & password, simpan token JWT dari backend
    override suspend fun login(email: String, password: String): LoginResponse {
        val response = serviceApi.login(LoginRequest(email, password))
        tokenManager.simpanSesi(response.token, response.user?.username ?: "")
        return response
    }

    override suspend fun register(username: String, email: String, password: String): RegisterResponse =
        serviceApi.register(RegisterRequest(username, email, password))

    override suspend fun logout() {
        tokenManager.hapusSesi()
    }
}
