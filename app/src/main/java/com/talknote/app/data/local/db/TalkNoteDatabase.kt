package com.talknote.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.talknote.app.data.local.dao.NoteDao
import com.talknote.app.data.local.entity.NoteEntity

@Database(
    entities = [NoteEntity::class],
    version = 2,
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
                ).addMigrations(MIGRATION_1_2).build().also { created ->
                    instance = created
                }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notes_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        inputType TEXT,
                        isPinned INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO notes_new (id, title, content, inputType, isPinned, createdAt, updatedAt)
                    SELECT
                        id,
                        title,
                        content,
                        CASE
                            WHEN inputType = 'WIDGET_VOICE' THEN 'WIDGET_VOICE'
                            ELSE NULL
                        END,
                        isPinned,
                        createdAt,
                        updatedAt
                    FROM notes
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE notes")
                db.execSQL("ALTER TABLE notes_new RENAME TO notes")
            }
        }
    }
}
