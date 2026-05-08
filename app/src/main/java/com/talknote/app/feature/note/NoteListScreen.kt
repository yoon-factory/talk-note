package com.talknote.app.feature.note

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.talknote.app.R
import com.talknote.app.data.model.Note
import com.talknote.app.data.model.NoteInputType
import com.talknote.app.ui.theme.TalknoteTheme

private val NoteCardShape = RoundedCornerShape(18.dp)
private val ListScreenBackground = Color(0xFFF1F2F6)
private val SearchBarBackground = Color(0xFFFFFFFF)
private val CardBackground = Color(0xFFFAFAFD)
private val FabBlue = Color(0xFF5A6FAA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    notes: List<Note>,
    onNoteClick: (Note) -> Unit,
    onAddNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val widgetVoiceNotes = notes.filter { it.inputType == NoteInputType.WIDGET_VOICE }
    val regularNotes = notes.filter { it.inputType != NoteInputType.WIDGET_VOICE }
    val regularNoteRows = regularNotes.chunked(2)

    Scaffold(
        modifier = modifier,
        containerColor = ListScreenBackground,
        topBar = {
            ListTopBar()
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddNoteClick,
                containerColor = FabBlue,
                contentColor = Color.White,
                modifier = Modifier.size(72.dp)
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    ) { innerPadding ->
        if (notes.isEmpty()) {
            EmptyNoteState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 14.dp,
                    top = 10.dp,
                    end = 14.dp,
                    bottom = 92.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(items = widgetVoiceNotes, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        onClick = { onNoteClick(note) }
                    )
                }

                items(
                    items = regularNoteRows,
                    key = { row -> row.joinToString(separator = "-") { it.id.toString() } }
                ) { rowNotes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowNotes.forEach { note ->
                            NoteCard(
                                note = note,
                                onClick = { onNoteClick(note) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (rowNotes.size == 1) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(NoteCardShape)
            .clickable(onClick = onClick),
        shape = NoteCardShape,
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        ),
        border = BorderStroke(
            width = 1.dp,
            color = Color(0xFFD2D4DC)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = note.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.merge(
                        TextStyle(lineHeight = 30.sp)
                    ),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                note.inputType.badgeText()?.let { badgeText ->
                    NoteTypeBadge(text = badgeText)
                }
            }

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge.merge(
                    TextStyle(lineHeight = 22.sp)
                ),
                color = Color(0xFF5F626D),
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ListTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ListScreenBackground)
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "☰",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF535662)
        )

        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(30.dp),
            color = SearchBarBackground,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.note_search_placeholder),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF4F525C)
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "☷",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF535662)
                )
            }
        }
    }
}

@Composable
private fun NoteTypeBadge(text: String) {
    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun NoteInputType?.badgeText(): String? {
    return when (this) {
        NoteInputType.WIDGET_VOICE -> stringResource(R.string.note_type_widget_voice)
        null -> null
    }
}

@Composable
private fun EmptyNoteState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.note_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.note_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NoteListScreenPreview() {
    TalknoteTheme {
        Surface {
            NoteListScreen(
                notes = listOf(
                    Note(
                        id = 1,
                        title = "확인",
                        content = "출퇴근 가방\n레노버 오피스 설치\n여름 바지\n차량 정리",
                        updatedAtLabel = "오늘 18:10",
                        inputType = null,
                        isPinned = true
                    ),
                    Note(
                        id = 2,
                        title = "05월 08일 음성 메모",
                        content = "그날 산책 위치\n응강한굿\n밥체크\n메모 음성 어플 위젯으로 바로 메모\n스크랩 정리",
                        updatedAtLabel = "오늘 16:25",
                        inputType = NoteInputType.WIDGET_VOICE
                    ),
                    Note(
                        id = 3,
                        title = "집",
                        content = "커뮤니티 지문인식\n접수번호 80228\n205동 2104호\n힐스테이트 화장실 비번",
                        updatedAtLabel = "오늘 15:10",
                        inputType = null
                    ),
                    Note(
                        id = 4,
                        title = "잡",
                        content = "시간청소\n회전근개\n스마트태그2\n차 건전지\n클로드 코드 ppt 만들기",
                        updatedAtLabel = "오늘 12:00",
                        inputType = null
                    )
                ),
                onNoteClick = {},
                onAddNoteClick = {}
            )
        }
    }
}
