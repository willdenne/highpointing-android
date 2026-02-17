package com.willdenne.highpointing.remote

import com.willdenne.highpointing.local.HighPointDao
import com.willdenne.highpointing.local.HighPointEntity
import kotlinx.coroutines.flow.Flow

interface HighPointRepository {
    val highPoints: Flow<List<HighPointEntity>>
    suspend fun getAndSaveHighPoints(): Result<Unit>
    suspend fun getHighPointByUrlKey(urlKey: String): HighPointEntity?
}

class HighPointRepositoryImpl(
    private val highPointService: HighPointService,
    private val highPointDao: HighPointDao
): HighPointRepository {

    override val highPoints: Flow<List<HighPointEntity>> = highPointDao.getAllHighPoints()

    override suspend fun getAndSaveHighPoints(): Result<Unit> {
        val highPointResponse = try {
            highPointService.getHighPoints()
        } catch (e: Exception) {
            return Result.failure(Exception("Failed to fetch high points: ${e.message}", e))
        }
        if (!highPointResponse.isSuccessful) {
            return Result.failure(Exception("Failed to fetch high points: ${highPointResponse.code()}"))
        }
        highPointResponse.body()?.forEach { highPoint ->
            highPointDao.insertHighPoint(
                highPoint.toEntity()
            )
        }
        return Result.success(Unit)
    }

    override suspend fun getHighPointByUrlKey(urlKey: String): HighPointEntity? {
        return highPointDao.getHighPointByUrlKey(urlKey)
    }
}
