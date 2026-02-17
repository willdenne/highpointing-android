package com.willdenne.highpointing.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [HighPointEntity::class],
    version = 1,
    exportSchema = false
)
abstract class Database: RoomDatabase() {
    abstract fun highPointDao(): HighPointDao
}
