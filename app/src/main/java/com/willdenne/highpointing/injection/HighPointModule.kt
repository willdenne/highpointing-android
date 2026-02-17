package com.willdenne.highpointing.injection

import android.content.Context
import androidx.room.Room
import com.willdenne.highpointing.local.Database
import com.willdenne.highpointing.local.HighPointDao
import com.willdenne.highpointing.remote.HighPointService
import com.willdenne.highpointing.remote.HighPointRepository
import com.willdenne.highpointing.remote.HighPointRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HighPointModule {

    @Provides
    @Singleton
    fun providesRemoteRepository(
        highPointDao: HighPointDao,
        highPointService: HighPointService
    ): HighPointRepository {
        return HighPointRepositoryImpl(
            highPointDao = highPointDao,
            highPointService = highPointService
        )
    }

    @Provides
    @Singleton
    fun providesHighPointService(): HighPointService {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
        val json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
        val contentType = "application/json".toMediaType()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://mdenne.dev/")
            .addConverterFactory(json.asConverterFactory(contentType))
            .client(okHttpClient)
            .build()
        return retrofit.create(HighPointService::class.java)
    }

    @Provides
    @Singleton
    fun providesHighPointDao(
        @ApplicationContext
        applicationContext: Context
    ): HighPointDao {
        return Room.databaseBuilder(
            applicationContext,
            Database::class.java,
            "database"
        ).build().highPointDao()
    }

}