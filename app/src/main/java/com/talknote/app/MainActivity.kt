package com.talknote.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.talknote.app.data.repository.FakeNoteRepository
import com.talknote.app.feature.note.NoteListScreen
import com.talknote.app.ui.theme.TalknoteTheme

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
    val noteRepository = FakeNoteRepository()

    NoteListScreen(
        notes = noteRepository.getNotes(),
        onNoteClick = {},
        onAddNoteClick = {},
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun TalkNoteAppPreview() {
    TalknoteTheme {
        TalkNoteApp()
    }
}
