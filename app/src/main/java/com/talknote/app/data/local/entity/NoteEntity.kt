package com.talknote.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val inputType: String?,
    val isPinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)
