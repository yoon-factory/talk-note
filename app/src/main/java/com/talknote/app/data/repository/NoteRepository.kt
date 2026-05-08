package com.talknote.app.data.repository

import com.talknote.app.data.model.Note
import com.talknote.app.data.model.NoteInputType
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    val notes: Flow<List<Note>>

    suspend fun addNote(
        title: String,
        content: String,
        inputType: NoteInputType = NoteInputType.TEXT
    )

    suspend fun updateNote(
        noteId: Long,
        title: String,
        content: String
    )

    suspend fun appendWidgetVoiceNote(content: String)

    suspend fun deleteNote(noteId: Long)
}
