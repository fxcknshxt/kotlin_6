package com.example.androidproject.data.repository

import com.example.androidproject.data.local.LocalNoteDataSource
import com.example.androidproject.data.remote.api.NotesApi
import com.example.androidproject.data.remote.mapper.NoteMapper
import com.example.androidproject.domain.Note
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NotesRepositoryImpl @Inject constructor(
    private val localDataSource: LocalNoteDataSource,
    private val notesApi: NotesApi
) {

    fun getAllNotes(): Flow<List<Note>> {
        return localDataSource.getAllNotes()
    }

    suspend fun addNote(note: Note): Note {
        localDataSource.saveNote(note)

        return try {
            val apiNote = NoteMapper.toApi(note)
            val response = notesApi.createNote(apiNote)

            if (response.isSuccessful) {
                response.body()?.data?.let { apiNote ->
                    val savedNote = NoteMapper.toDomain(apiNote)
                    localDataSource.saveNote(savedNote)
                    savedNote
                } ?: note
            } else {
                note
            }
        } catch (e: Exception) {
            note
        }
    }

    suspend fun updateNote(note: Note): Note {
        localDataSource.saveNote(note)

        return try {
            val apiNote = NoteMapper.toApi(note)
            val response = notesApi.updateNote(note.uid, apiNote)

            if (response.isSuccessful) {
                note
            } else {
                note
            }
        } catch (e: Exception) {
            note
        }
    }

    suspend fun deleteNote(uid: String): Boolean {
        localDataSource.deleteNote(uid)

        return try {
            val response = notesApi.deleteNote(uid)
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun syncNotes() {
        try {
            val response = notesApi.getAllNotes()
            if (response.isSuccessful) {
                val apiNotes = response.body()?.data ?: emptyList()
                val notes = apiNotes.map { NoteMapper.toDomain(it) }
                localDataSource.saveNotes(notes)
            }
        } catch (e: Exception) {
        }
    }
}