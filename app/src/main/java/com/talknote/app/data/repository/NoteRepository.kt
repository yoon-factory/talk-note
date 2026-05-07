package com.talknote.app.data.repository

import com.talknote.app.data.model.Note

interface NoteRepository {
    fun getNotes(): List<Note>
}
