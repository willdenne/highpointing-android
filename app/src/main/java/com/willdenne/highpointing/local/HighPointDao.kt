package com.willdenne.highpointing.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HighPointDao {
    @Upsert
    suspend fun insertHighPoint(highPointEntity: HighPointEntity)

    @Query("SELECT * FROM high_points")
    fun getAllHighPoints(): Flow<List<HighPointEntity>>

    @Query("SELECT * FROM high_points WHERE urlKey = :urlKey")
    suspend fun getHighPointByUrlKey(urlKey: String): HighPointEntity?

}
