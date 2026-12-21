package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RadioBrowserApi {

    @GET("json/stations/search")
    suspend fun searchStations(
        @Query("name") name: String? = null,
        @Query("countrycode") countryCode: String? = null,
        @Query("tag") tag: String? = null,
        @Query("order") order: String = "clickcount",
        @Query("reverse") reverse: Boolean = true,
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("limit") limit: Int = 60,
        @Query("offset") offset: Int = 0
    ): List<RadioStationDto>

    @GET("json/stations/topclick/{count}")
    suspend fun getTopStations(
        @Path("count") count: Int = 50,
        @Query("hidebroken") hideBroken: Boolean = true
    ): List<RadioStationDto>

    @GET("json/url/{stationuuid}")
    suspend fun reportStationClick(
        @Path("stationuuid") stationUuid: String
    ): Map<String, Any?>
}
