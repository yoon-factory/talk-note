package com.talknote.app.data.repository

import com.talknote.app.data.model.Note
import com.talknote.app.data.model.NoteInputType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeNoteRepository : NoteRepository {
    override val notes: Flow<List<Note>> = flowOf(
        listOf(
            Note(
                id = 1,
                title = "장보기",
                content = "우유, 계란, 원두, 키친타월",
                updatedAtLabel = "오늘 18:40",
                inputType = NoteInputType.TEXT,
                isPinned = true
            ),
            Note(
                id = 2,
                title = "회의 메모",
                content = "위젯에서 바로 음성 메모 진입하는 흐름으로 MVP 설계",
                updatedAtLabel = "오늘 17:55",
                inputType = NoteInputType.VOICE
            ),
            Note(
                id = 3,
                title = "아이디어",
                content = "음성 인식 후 저장 전에 내용 수정할 수 있게 빠른 입력 화면 제공",
                updatedAtLabel = "어제 21:10",
                inputType = NoteInputType.VOICE
            )
        )
    )

    override suspend fun addNote(title: String, content: String, inputType: NoteInputType) = Unit

    override suspend fun updateNote(noteId: Long, title: String, content: String) = Unit

    override suspend fun appendWidgetVoiceNote(content: String) = Unit

    override suspend fun deleteNote(noteId: Long) = Unit
}
