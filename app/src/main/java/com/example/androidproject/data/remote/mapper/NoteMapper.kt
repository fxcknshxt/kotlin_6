package com.example.androidproject.data.remote.mapper

import com.example.androidproject.data.remote.model.ApiNote
import com.example.androidproject.domain.Note

object NoteMapper {

    fun toDomain(apiNote: ApiNote): Note {
        return Note(
            uid = apiNote.id ?: "",
            title = apiNote.title,
            content = apiNote.content,
            color = apiNote.color,
            importance = apiNote.importance
        )
    }

    fun toApi(note: Note): ApiNote {
        return ApiNote(
            id = note.uid.takeIf { it.isNotEmpty() },
            title = note.title,
            content = note.content,
            color = note.color,
            importance = note.importance
        )
    }
}