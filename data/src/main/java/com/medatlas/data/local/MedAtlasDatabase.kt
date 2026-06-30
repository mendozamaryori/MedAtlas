package com.medatlas.data.local

import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.RoomDatabase

@Entity(tableName = "cache_entries")
data class CacheEntryEntity(
    @PrimaryKey val key: String,
    val value: String,
    val timestamp: Long,
)

@Database(entities = [CacheEntryEntity::class], version = 1, exportSchema = true)
abstract class MedAtlasDatabase : RoomDatabase()
