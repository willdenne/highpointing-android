package com.willdenne.highpointing.remote

import retrofit2.Response
import retrofit2.http.GET

interface HighPointService {

    @GET("/states")
    suspend fun getHighPoints() : Response<List<HighPointResponse>>
}
