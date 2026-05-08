package com.talknote.app.data.repository

import com.talknote.app.data.local.dao.NoteDao
import com.talknote.app.data.local.entity.NoteEntity
import com.talknote.app.data.model.Note
import com.talknote.app.data.model.NoteInputType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomNoteRepository(
    private val noteDao: NoteDao
) : NoteRepository {

    override val notes: Flow<List<Note>> = noteDao.observeAll().map { entities ->
        entities.map { it.toModel() }
    }

    override suspend fun addNote(
        title: String,
        content: String,
        inputType: NoteInputType
    ) {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()

        if (trimmedTitle.isEmpty() && trimmedContent.isEmpty()) {
            return
        }

        val now = System.currentTimeMillis()
        noteDao.insert(
            NoteEntity(
                title = buildTitle(trimmedTitle, trimmedContent),
                content = trimmedContent,
                inputType = inputType.name,
                isPinned = false,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    override suspend fun updateNote(
        noteId: Long,
        title: String,
        content: String
    ) {
        val existing = noteDao.getById(noteId) ?: return
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()

        if (trimmedTitle.isEmpty() && trimmedContent.isEmpty()) {
            return
        }

        noteDao.update(
            existing.copy(
                title = buildTitle(trimmedTitle, trimmedContent),
                content = trimmedContent,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun deleteNote(noteId: Long) {
        noteDao.delete(noteId)
    }

    private fun NoteEntity.toModel(): Note {
        return Note(
            id = id,
            title = title,
            content = content,
            updatedAtLabel = timestampFormatter.format(Date(updatedAt)),
            inputType = NoteInputType.valueOf(inputType),
            isPinned = isPinned
        )
    }

    private fun buildTitle(title: String, content: String): String {
        if (title.isNotBlank()) {
            return title
        }

        return content.take(16).ifBlank { "새 메모" }
    }

    companion object {
        private val timestampFormatter = SimpleDateFormat("MM.dd HH:mm", Locale.KOREA)
    }
}
