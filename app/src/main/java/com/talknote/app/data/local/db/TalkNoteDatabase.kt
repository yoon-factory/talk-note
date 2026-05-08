package com.talknote.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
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

    companion object {
        @Volatile
        private var instance: TalkNoteDatabase? = null

        fun getInstance(context: Context): TalkNoteDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TalkNoteDatabase::class.java,
                    "talknote.db"
                ).build().also { created ->
                    instance = created
                }
            }
        }
    }
}
