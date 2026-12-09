package com.example.ucp_2.repositori.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Satu DataStore untuk seluruh aplikasi, disimpan dengan nama "sesi_pengguna"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sesi_pengguna")

/**
 * Menyimpan token JWT dan username di HP (DataStore),
 * sehingga pengguna tetap login walaupun aplikasi ditutup.
 */
class TokenManager(private val context: Context) {

    private val keyToken = stringPreferencesKey("token")
    private val keyUsername = stringPreferencesKey("username")

    // Token kosong ("") artinya belum login
    val token: Flow<String> = context.dataStore.data.map { it[keyToken] ?: "" }

    val username: Flow<String> = context.dataStore.data.map { it[keyUsername] ?: "" }

    suspend fun simpanSesi(token: String, username: String) {
        context.dataStore.edit {
            it[keyToken] = token
            it[keyUsername] = username
        }
    }

    suspend fun hapusSesi() {
        context.dataStore.edit { it.clear() }
    }
}
