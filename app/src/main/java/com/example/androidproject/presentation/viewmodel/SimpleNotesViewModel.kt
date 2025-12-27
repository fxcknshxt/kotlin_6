package com.example.androidproject.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidproject.data.local.LocalNoteDataSource
import com.example.androidproject.data.remote.SecureStorage
import com.example.androidproject.data.repository.NotesRepositoryImpl
import com.example.androidproject.domain.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SimpleNotesViewModel(
    private val localDataSource: LocalNoteDataSource,
    private val notesRepository: NotesRepositoryImpl,
    private val secureStorage: SecureStorage
) : ViewModel() {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _hasToken = MutableStateFlow(false)
    val hasToken: StateFlow<Boolean> = _hasToken.asStateFlow()

    init {
        checkToken()
        loadNotes()
    }

    private fun checkToken() {
        viewModelScope.launch {
            secureStorage.getToken().collect { token ->
                _hasToken.value = !token.isNullOrEmpty()
                if (_hasToken.value) {
                    syncWithBackend()
                }
            }
        }
    }

    fun setBearerToken(token: String) {
        viewModelScope.launch {
            secureStorage.saveToken(token)
            _hasToken.value = true
            syncWithBackend()
        }
    }

    fun loadNotes() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                _notes.value = localDataSource.notes.value
            } catch (e: Exception) {
                _error.value = "Ошибка загрузки: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun syncWithBackend() {
        viewModelScope.launch {
            try {
                notesRepository.syncNotes()
                loadNotes()
            } catch (e: Exception) {
                _error.value = "Ошибка синхронизации: ${e.message}"
            }
        }
    }

    fun getNoteById(uid: String): Note? {
        return localDataSource.getNoteById(uid)
    }

    fun addNote(note: Note) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val savedNote = notesRepository.addNote(note)
                loadNotes()
            } catch (e: Exception) {
                _error.value = "Ошибка добавления: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val updatedNote = notesRepository.updateNote(note)
                loadNotes()
            } catch (e: Exception) {
                _error.value = "Ошибка обновления: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteNote(uid: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val success = notesRepository.deleteNote(uid)
                if (success) {
                    loadNotes()
                } else {
                    _error.value = "Не удалось удалить заметку"
                }
            } catch (e: Exception) {
                _error.value = "Ошибка удаления: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}