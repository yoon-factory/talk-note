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
        entities
            .sortedWith(noteDisplayComparator)
            .map { it.toModel() }
    }

    override suspend fun addNote(
        title: String,
        content: String,
        inputType: NoteInputType?
    ): Long? {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()

        if (trimmedTitle.isEmpty() && trimmedContent.isEmpty()) {
            return null
        }

        val now = System.currentTimeMillis()
        return noteDao.insert(
            NoteEntity(
                title = buildTitle(trimmedTitle, trimmedContent),
                content = trimmedContent,
                inputType = inputType?.name,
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

    override suspend fun appendWidgetVoiceNote(content: String) {
        val trimmedContent = content.trim()

        if (trimmedContent.isEmpty()) {
            return
        }

        val now = System.currentTimeMillis()
        val widgetTitle = buildWidgetVoiceTitle(now)
        val existing = noteDao.findByInputTypeAndTitle(
            inputType = NoteInputType.WIDGET_VOICE.name,
            title = widgetTitle
        )

        if (existing == null) {
            noteDao.insert(
                NoteEntity(
                    title = widgetTitle,
                    content = trimmedContent,
                    inputType = NoteInputType.WIDGET_VOICE.name,
                    isPinned = false,
                    createdAt = now,
                    updatedAt = now
                )
            )
            return
        }

        noteDao.update(
            existing.copy(
                inputType = NoteInputType.WIDGET_VOICE.name,
                content = appendToLastLine(existing.content, trimmedContent),
                updatedAt = now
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
            inputType = inputType.toNoteInputTypeOrNull(),
            isPinned = isPinned
        )
    }

    private fun buildTitle(title: String, content: String): String {
        if (title.isNotBlank()) {
            return title
        }

        return content.take(16).ifBlank { "새 메모" }
    }

    private fun buildWidgetVoiceTitle(timestamp: Long): String {
        return widgetTitleFormatter.format(Date(timestamp))
    }

    private fun appendToLastLine(existingContent: String, appendedContent: String): String {
        if (existingContent.isBlank()) {
            return appendedContent
        }

        return existingContent.trimEnd() + "\n" + appendedContent
    }

    private fun String?.toNoteInputTypeOrNull(): NoteInputType? {
        return when (this) {
            NoteInputType.WIDGET_VOICE.name -> NoteInputType.WIDGET_VOICE
            else -> null
        }
    }

    companion object {
        private val timestampFormatter = SimpleDateFormat("MM.dd HH:mm", Locale.KOREA)
        private val widgetTitleFormatter = SimpleDateFormat("MM월 dd일 음성 메모", Locale.KOREA)
        private val noteDisplayComparator = Comparator<NoteEntity> { left, right ->
            val leftIsWidgetVoice = left.inputType == NoteInputType.WIDGET_VOICE.name
            val rightIsWidgetVoice = right.inputType == NoteInputType.WIDGET_VOICE.name

            when {
                leftIsWidgetVoice && rightIsWidgetVoice -> right.createdAt.compareTo(left.createdAt)
                leftIsWidgetVoice && !rightIsWidgetVoice -> -1
                !leftIsWidgetVoice && rightIsWidgetVoice -> 1
                left.isPinned != right.isPinned -> right.isPinned.compareTo(left.isPinned)
                else -> right.updatedAt.compareTo(left.updatedAt)
            }
        }
    }
}
