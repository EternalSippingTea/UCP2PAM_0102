package com.example.ucp_2.apiservice

import com.example.ucp_2.modeldata.LoginRequest
import com.example.ucp_2.modeldata.LoginResponse
import com.example.ucp_2.modeldata.RegisterRequest
import com.example.ucp_2.modeldata.RegisterResponse
import com.example.ucp_2.modeldata.HewanRequest
import com.example.ucp_2.modeldata.ResponseDaftarHewan
import com.example.ucp_2.modeldata.ResponsePesan
import com.example.ucp_2.modeldata.ResponseSatuHewan
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Base URL: http://localhost:3000/api/v1/
interface ServiceApiTernak {

    // ===== Auth (tanpa token) =====
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    // ===== Hewan (wajib token JWT -> "Bearer <token>") =====
    @GET("hewan")
    suspend fun getSemuaHewan(
        @Header("Authorization") token: String
    ): ResponseDaftarHewan

    @GET("hewan/{id}")
    suspend fun getSatuHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): ResponseSatuHewan

    @POST("hewan")
    suspend fun tambahHewan(
        @Header("Authorization") token: String,
        @Body body: HewanRequest
    ): ResponseSatuHewan

    @PUT("hewan/{id}")
    suspend fun editHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body body: HewanRequest
    ): ResponseSatuHewan

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): ResponsePesan
}
