package com.talknote.app.data.model

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val updatedAtLabel: String,
    val inputType: NoteInputType?,
    val isPinned: Boolean = false
)
