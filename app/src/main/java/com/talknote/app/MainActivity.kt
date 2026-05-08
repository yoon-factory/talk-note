package com.talknote.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.talknote.app.data.local.db.TalkNoteDatabase
import com.talknote.app.data.model.Note
import com.talknote.app.data.model.NoteInputType
import com.talknote.app.data.repository.RoomNoteRepository
import com.talknote.app.feature.note.NoteEditorScreen
import com.talknote.app.feature.note.NoteListScreen
import com.talknote.app.feature.note.NoteViewModel
import com.talknote.app.feature.note.NoteViewModelFactory
import com.talknote.app.ui.theme.TalknoteTheme
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val noteViewModel: NoteViewModel by lazy {
        val repository = RoomNoteRepository(
            TalkNoteDatabase.getInstance(applicationContext).noteDao()
        )
        ViewModelProvider(
            this,
            NoteViewModelFactory(repository)
        )[NoteViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TalknoteTheme {
                TalkNoteApp(
                    noteViewModel = noteViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun TalkNoteApp(
    noteViewModel: NoteViewModel,
    modifier: Modifier = Modifier
) {
    val notes by noteViewModel.notes.collectAsState()
    var currentScreen by rememberSaveable { mutableStateOf(NoteScreen.LIST) }
    var selectedNoteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val selectedNote = notes.firstOrNull { it.id == selectedNoteId }

    when (currentScreen) {
        NoteScreen.LIST -> {
            NoteListScreen(
                notes = notes,
                onNoteClick = { note ->
                    selectedNoteId = note.id
                    currentScreen = NoteScreen.EDIT
                },
                onAddNoteClick = {
                    selectedNoteId = null
                    currentScreen = NoteScreen.CREATE
                },
                modifier = modifier
            )
        }

        NoteScreen.CREATE -> {
            NoteEditorScreen(
                modifier = modifier,
                screenTitle = "메모 작성",
                description = "제목은 비워둘 수 있고, 비우면 내용 앞부분으로 자동 생성됩니다.",
                isTitleEditable = true,
                saveButtonText = "메모 저장",
                onBackClick = { currentScreen = NoteScreen.LIST },
                onPersistRequest = { title, content, navigateToList ->
                    persistCreatedNote(
                        title = title,
                        content = content,
                        navigateToList = navigateToList,
                        noteViewModel = noteViewModel,
                        coroutineScope = coroutineScope
                    ) { createdNoteId ->
                        if (createdNoteId != null) {
                            selectedNoteId = createdNoteId
                            currentScreen = if (navigateToList) {
                                NoteScreen.LIST
                            } else {
                                NoteScreen.EDIT
                            }
                        }
                    }
                }
            )
        }

        NoteScreen.EDIT -> {
            if (selectedNote == null) {
                currentScreen = NoteScreen.LIST
            } else {
                NoteEditorScreen(
                    modifier = modifier,
                    screenTitle = "메모 수정",
                    description = "내용을 수정한 뒤 저장하거나, 삭제 전에 한 번 더 확인할 수 있습니다.",
                    initialTitle = selectedNote.title,
                    initialContent = selectedNote.content,
                    isTitleEditable = selectedNote.inputType != NoteInputType.WIDGET_VOICE,
                    saveButtonText = "수정 저장",
                    onBackClick = { currentScreen = NoteScreen.LIST },
                    onPersistRequest = { title, content, navigateToList ->
                        persistEditedNote(
                            note = selectedNote,
                            title = title,
                            content = content,
                            noteViewModel = noteViewModel,
                            coroutineScope = coroutineScope
                        ) {
                            if (navigateToList) {
                                currentScreen = NoteScreen.LIST
                            }
                        }
                    },
                    onDeleteClick = {
                        deleteNote(
                            note = selectedNote,
                            noteViewModel = noteViewModel,
                            coroutineScope = coroutineScope
                        ) {
                            selectedNoteId = null
                            currentScreen = NoteScreen.LIST
                        }
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TalkNoteAppPreview() {
    TalknoteTheme {
        NoteListScreen(
            notes = emptyList(),
            onNoteClick = {},
            onAddNoteClick = {}
        )
    }
}

private enum class NoteScreen {
    LIST,
    CREATE,
    EDIT
}

private fun persistCreatedNote(
    title: String,
    content: String,
    navigateToList: Boolean,
    noteViewModel: NoteViewModel,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    onComplete: (Long?) -> Unit
) {
    coroutineScope.launch {
        val createdNoteId = noteViewModel.addNote(
            title = title,
            content = content
        )
        onComplete(createdNoteId)
    }
}

private fun persistEditedNote(
    note: Note,
    title: String,
    content: String,
    noteViewModel: NoteViewModel,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    onComplete: () -> Unit
) {
    coroutineScope.launch {
        noteViewModel.updateNote(
            noteId = note.id,
            title = title,
            content = content
        )
        onComplete()
    }
}

private fun deleteNote(
    note: Note,
    noteViewModel: NoteViewModel,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    onComplete: () -> Unit
) {
    coroutineScope.launch {
        noteViewModel.deleteNote(note.id)
        onComplete()
    }
}
