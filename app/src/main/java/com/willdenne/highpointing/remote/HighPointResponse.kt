package com.willdenne.highpointing.remote

import com.willdenne.highpointing.local.HighPointEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Serializable
data class HighPointResponse(
    val Name: String,
    val Elevation: Int,
    val State: String,
    @SerialName("url-key")
    val urlKey: String,
    @SerialName("desc-1")
    val desc1: String,
    @SerialName("desc-2")
    val desc2: String,
    @SerialName("image-1")
    val image1: String,
    @SerialName("image-2")
    val image2: String,
    @SerialName("image-self")
    val imageSelf: String,
    @SerialName("date-stamp")
    val dateStamp: String
)

fun HighPointResponse.toEntity(): HighPointEntity {
    val formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy")
    val date = LocalDate.parse(dateStamp, formatter)
    val timeStamp = date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond()

    return HighPointEntity(
        name = Name,
        elevation = Elevation,
        state = State,
        urlKey = urlKey,
        desc1 = desc1,
        desc2 = desc2,
        image1 = image1,
        image2 = image2,
        imageSelf = imageSelf,
        timeStamp = timeStamp,
        dateStamp = dateStamp
    )
}
