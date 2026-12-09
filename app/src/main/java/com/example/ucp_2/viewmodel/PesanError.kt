package com.example.ucp_2.viewmodel

import com.example.ucp_2.modeldata.ErrorResponse
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

private val json = Json { ignoreUnknownKeys = true }

/**
 * Mengambil pesan error yang jelas untuk ditampilkan ke pengguna.
 * - HttpException : backend membalas error, ambil pesan dari body JSON-nya
 * - IOException   : HP tidak bisa terhubung ke server
 */
fun ambilPesanError(e: Exception): String {
    return when (e) {
        is HttpException -> {
            try {
                val body = e.response()?.errorBody()?.string() ?: ""
                val error = json.decodeFromString<ErrorResponse>(body)
                error.message ?: error.errors.firstOrNull()?.msg ?: "Terjadi kesalahan (${e.code()})"
            } catch (ex: Exception) {
                "Terjadi kesalahan (${e.code()})"
            }
        }
        is IOException -> "Tidak dapat terhubung ke server, pastikan backend berjalan"
        else -> e.message ?: "Terjadi kesalahan"
    }
}
