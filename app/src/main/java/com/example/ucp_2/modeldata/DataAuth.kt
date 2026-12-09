package com.example.ucp_2.modeldata

import kotlinx.serialization.Serializable

// ===== Request (dikirim ke backend) =====

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// ===== Response (diterima dari backend) =====

// POST /auth/login -> { message, token, user: { id, username } }
@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: DataUser? = null
)

@Serializable
data class DataUser(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)

// POST /auth/register -> { message, data: { id, username, email } }
@Serializable
data class RegisterResponse(
    val message: String = "",
    val data: DataUser? = null
)

// Body saat backend mengembalikan error:
// - { message: "Email sudah digunakan" }
// - { success: false, errors: [ { msg: "Password minimal 8 karakter" } ] }
@Serializable
data class ErrorResponse(
    val message: String? = null,
    val errors: List<ValidationError> = listOf()
)

@Serializable
data class ValidationError(
    val msg: String = ""
)

// ===== Model untuk UI (form login & register) =====

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val pesanError: String? = null
)

data class UIStateRegister(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val pesanError: String? = null,
    val berhasil: Boolean = false
)
