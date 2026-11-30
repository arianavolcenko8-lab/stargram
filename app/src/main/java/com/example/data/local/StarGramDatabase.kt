package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatRoomEntity::class,
        ChatMessageEntity::class,
        PostEntity::class,
        CommentEntity::class,
        CharacterStateEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StarGramDatabase : RoomDatabase() {
    abstract fun dao(): StarGramDao

    companion object {
        @Volatile
        private var INSTANCE: StarGramDatabase? = null

        fun getInstance(context: Context): StarGramDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StarGramDatabase::class.java,
                    "stargram_jjk.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
