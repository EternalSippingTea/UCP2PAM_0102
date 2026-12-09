    package com.example.ucp_2.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ===== Model dari backend (tabel Hewans) =====

@Serializable
data class DataHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

// Body untuk POST /hewan dan PUT /hewan/:id
@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

// GET /hewan -> { success, message, data: [ ... ] }
@Serializable
data class ResponseDaftarHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: List<DataHewan> = listOf()
)

// GET /hewan/:id, POST, PUT -> { success, message, data: { ... } }
@Serializable
data class ResponseSatuHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: DataHewan? = null
)

// DELETE /hewan/:id -> { success, message }
@Serializable
data class ResponsePesan(
    val success: Boolean = false,
    val message: String = ""
)

// ===== Model untuk UI (form tambah / edit) =====

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val pesanError: String? = null
)

// Semua field berupa String agar mudah dipakai di OutlinedTextField
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

// Mengecek input form, mengembalikan pesan kesalahan atau null jika sudah benar
fun DetailHewan.cekInput(): String? = when {
    nama.isBlank() -> "Nama hewan wajib diisi"
    jenis.isBlank() -> "Jenis hewan belum dipilih"
    harga.isBlank() -> "Harga wajib diisi"
    harga.toIntOrNull() == null -> "Harga harus berupa angka tanpa titik atau koma"
    harga.toInt() <= 0 -> "Harga harus lebih dari 0"
    else -> null
}

// ===== Fungsi konversi =====

fun DetailHewan.toHewanRequest(): HewanRequest = HewanRequest(
    nama = nama,
    jenis = jenis,
    tanggalLahir = if (tanggalLahir.isBlank()) null else tanggalLahir,
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)

fun DataHewan.toUiStateHewan(): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan()
)
