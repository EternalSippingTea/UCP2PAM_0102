package com.example.ucp_2.viewmodel

import com.example.ucp_2.viewmodel.auth.LoginViewModel
import com.example.ucp_2.viewmodel.auth.RegisterViewModel
import com.example.ucp_2.viewmodel.auth.SessionViewModel
import com.example.ucp_2.viewmodel.hewan.DetailViewModel
import com.example.ucp_2.viewmodel.hewan.EditViewModel
import com.example.ucp_2.viewmodel.hewan.EntryViewModel
import com.example.ucp_2.viewmodel.hewan.HomeViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp_2.repositori.AplikasiTernak

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            SessionViewModel(aplikasiTernak().container.repositoryAuth)
        }
        initializer {
            LoginViewModel(aplikasiTernak().container.repositoryAuth)
        }
        initializer {
            RegisterViewModel(aplikasiTernak().container.repositoryAuth)
        }
        initializer {
            HomeViewModel(
                aplikasiTernak().container.repositoryHewan,
                aplikasiTernak().container.repositoryAuth
            )
        }
        initializer {
            EntryViewModel(aplikasiTernak().container.repositoryHewan)
        }
        initializer {
            DetailViewModel(createSavedStateHandle(), aplikasiTernak().container.repositoryHewan)
        }
        initializer {
            EditViewModel(createSavedStateHandle(), aplikasiTernak().container.repositoryHewan)
        }
    }
}
