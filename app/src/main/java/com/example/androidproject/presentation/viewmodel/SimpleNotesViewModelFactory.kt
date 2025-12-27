package com.example.androidproject.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.androidproject.data.local.LocalNoteDataSource
import com.example.androidproject.data.remote.SecureStorage
import com.example.androidproject.data.remote.api.NotesApi
import com.example.androidproject.data.repository.NotesRepositoryImpl
import com.example.androidproject.di.NetworkModule

class SimpleNotesViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SimpleNotesViewModel::class.java)) {
            val localDataSource = LocalNoteDataSource(context)
            val secureStorage = SecureStorage(context)

            val moshi = NetworkModule.provideMoshi()
            val okHttpClient = NetworkModule.provideOkHttpClient(secureStorage)
            val retrofit = NetworkModule.provideRetrofit(moshi, okHttpClient)
            val notesApi = NetworkModule.provideNotesApi(retrofit)

            val repository = NotesRepositoryImpl(localDataSource, notesApi)

            return SimpleNotesViewModel(localDataSource, repository, secureStorage) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}