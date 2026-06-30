package com.medatlas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CourseEntity::class, LessonEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class MedAtlasDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun lessonDao(): LessonDao

    companion object {
        fun create(context: Context): MedAtlasDatabase =
            Room.databaseBuilder(context, MedAtlasDatabase::class.java, "medatlas.db")
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
