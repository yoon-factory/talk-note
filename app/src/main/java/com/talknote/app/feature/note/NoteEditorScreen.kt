package com.talknote.app.feature.note

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.talknote.app.R
import com.talknote.app.ui.theme.TalknoteTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    screenTitle: String,
    description: String,
    initialTitle: String = "",
    initialContent: String = "",
    isTitleEditable: Boolean = true,
    saveButtonText: String,
    onBackClick: () -> Unit,
    onPersistRequest: (title: String, content: String, navigateToList: Boolean) -> Unit,
    onDeleteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var title by rememberSaveable(screenTitle, initialTitle) { mutableStateOf(initialTitle) }
    var content by rememberSaveable(screenTitle, initialContent) { mutableStateOf(initialContent) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val canSave = title.isNotBlank() || content.isNotBlank()
    var lastPersistedSnapshot by rememberSaveable(screenTitle, initialTitle, initialContent) {
        mutableStateOf(editorSnapshot(initialTitle, initialContent))
    }
    val latestTitle by rememberUpdatedState(title)
    val latestContent by rememberUpdatedState(content)
    val latestPersistRequest by rememberUpdatedState(onPersistRequest)

    fun persistIfNeeded(navigateToList: Boolean) {
        val snapshot = editorSnapshot(title, content)
        if (snapshot == lastPersistedSnapshot) {
            return
        }

        lastPersistedSnapshot = snapshot
        latestPersistRequest(title, content, navigateToList)
    }

    BackHandler {
        persistIfNeeded(navigateToList = true)
        onBackClick()
    }

    DisposableEffect(lifecycleOwner, screenTitle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                val snapshot = editorSnapshot(latestTitle, latestContent)
                if (snapshot != lastPersistedSnapshot) {
                    lastPersistedSnapshot = snapshot
                    latestPersistRequest(latestTitle, latestContent, false)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            return@rememberLauncherForActivityResult
        }

        val recognizedText = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()

        if (recognizedText.isBlank()) {
            Toast.makeText(
                context,
                context.getString(R.string.note_voice_no_result),
                Toast.LENGTH_SHORT
            ).show()
            return@rememberLauncherForActivityResult
        }

        content = mergeVoiceText(
            existingContent = content,
            recognizedText = recognizedText
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = screenTitle) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = title,
                onValueChange = { updatedTitle ->
                    if (isTitleEditable) {
                        title = updatedTitle
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.note_title_hint)) },
                placeholder = { Text(text = stringResource(R.string.note_title_placeholder)) },
                readOnly = !isTitleEditable,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                )
            )

            if (!isTitleEditable) {
                Text(
                    text = stringResource(R.string.note_title_locked_widget_voice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = { Text(text = stringResource(R.string.note_content_hint)) },
                placeholder = { Text(text = stringResource(R.string.note_content_placeholder)) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default
                )
            )

            OutlinedButton(
                onClick = {
                    try {
                        speechRecognizerLauncher.launch(
                            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE,
                                    Locale.getDefault().toLanguageTag()
                                )
                                putExtra(
                                    RecognizerIntent.EXTRA_PROMPT,
                                    context.getString(R.string.note_voice_prompt)
                                )
                            }
                        )
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.note_voice_not_supported),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.note_voice_input))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (onDeleteClick != null) {
                    Button(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.note_delete),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = {
                        persistIfNeeded(navigateToList = true)
                        onBackClick()
                    },
                    enabled = canSave,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = saveButtonText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showDeleteDialog && onDeleteClick != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = stringResource(R.string.note_delete_confirm_title)) },
            text = { Text(text = stringResource(R.string.note_delete_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    }
                ) {
                    Text(text = stringResource(R.string.note_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = stringResource(R.string.note_cancel))
                }
            }
        )
    }
}

private fun mergeVoiceText(existingContent: String, recognizedText: String): String {
    if (existingContent.isBlank()) {
        return recognizedText
    }

    return existingContent.trimEnd() + "\n" + recognizedText
}

@Preview(showBackground = true)
@Composable
private fun NoteEditorScreenPreview() {
    TalknoteTheme {
        NoteEditorScreen(
            screenTitle = "메모 작성",
            description = "제목은 비워둘 수 있고, 비우면 내용 앞부분으로 자동 생성됩니다.",
            isTitleEditable = true,
            saveButtonText = "메모 저장",
            onBackClick = {},
            onPersistRequest = { _, _, _ -> }
        )
    }
}

private fun editorSnapshot(title: String, content: String): String {
    return title.trim() + "\u0000" + content.trim()
}
