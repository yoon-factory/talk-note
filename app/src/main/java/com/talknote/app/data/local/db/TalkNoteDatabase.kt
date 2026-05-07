package com.talknote.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.talknote.app.data.local.dao.NoteDao
import com.talknote.app.data.local.entity.NoteEntity

@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TalkNoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
