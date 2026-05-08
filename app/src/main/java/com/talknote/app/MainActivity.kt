package com.talknote.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.talknote.app.data.model.Note
import com.talknote.app.data.local.db.TalkNoteDatabase
import com.talknote.app.data.repository.RoomNoteRepository
import com.talknote.app.feature.note.NoteEditorScreen
import com.talknote.app.feature.note.NoteListScreen
import com.talknote.app.feature.note.NoteViewModel
import com.talknote.app.feature.note.NoteViewModelFactory
import com.talknote.app.ui.theme.TalknoteTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TalknoteTheme {
                TalkNoteApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun TalkNoteApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val database = remember(context) { TalkNoteDatabase.getInstance(context) }
    val repository = remember(database) { RoomNoteRepository(database.noteDao()) }
    val noteViewModel: NoteViewModel = viewModel(
        factory = NoteViewModelFactory(repository)
    )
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
                screenTitle = context.getString(R.string.note_editor_title),
                description = context.getString(R.string.note_editor_description),
                saveButtonText = context.getString(R.string.note_save_now),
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
                    screenTitle = context.getString(R.string.note_edit_title),
                    description = context.getString(R.string.note_edit_description),
                    initialTitle = selectedNote.title,
                    initialContent = selectedNote.content,
                    saveButtonText = context.getString(R.string.note_update_now),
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
