package com.example.ucp_2.repositori

import com.example.ucp_2.repositori.auth.JaringanRepositoryAuth
import com.example.ucp_2.repositori.auth.RepositoryAuth
import com.example.ucp_2.repositori.auth.TokenManager
import com.example.ucp_2.repositori.hewan.JaringanRepositoryHewan
import com.example.ucp_2.repositori.hewan.RepositoryHewan
import android.app.Application
import android.content.Context
import com.example.ucp_2.apiservice.ServiceApiTernak
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // "localhost" butuh adb reverse setiap kali HP / emulator tersambung:
    //   D:\Farhan-Visual-Code\Android\Sdk\platform-tools\adb.exe reverse tcp:3000 tcp:3000
    // Alternatif untuk emulator tanpa adb reverse: "http://10.0.2.2:3000/api/v1/"
    private val baseUrl = "http://localhost:3000/api/v1/"

    private val tokenManager = TokenManager(context)

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .client(klien)
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService, tokenManager)
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(retrofitService, tokenManager)
    }
}

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
