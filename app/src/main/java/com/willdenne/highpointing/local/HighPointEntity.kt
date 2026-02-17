package com.willdenne.highpointing.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "high_points")
data class HighPointEntity(
    @PrimaryKey(autoGenerate = false)
    val urlKey: String,
    val name: String,
    val elevation: Int,
    val state: String,
    val desc1: String,
    val desc2: String,
    val image1: String,
    val image2: String,
    val imageSelf: String,
    val timeStamp: Long,
    val dateStamp: String
)
