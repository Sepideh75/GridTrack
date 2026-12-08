
package com.example.gridtrack

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// The complete response from Jolpica
data class DriverStandingsResponse(
    @SerializedName("MRData")
    val mrData: DriverMRData
)

data class DriverMRData(
    @SerializedName("StandingsTable")
    val standingsTable: DriverStandingsTable
)

data class DriverStandingsTable(
    @SerializedName("StandingsLists")
    val standingsLists: List<DriverStandingsList>
)

data class DriverStandingsList(
    @SerializedName("DriverStandings")
    val driverStandings: List<DriverStanding>
)

// Information about each driver's championship position
data class DriverStanding(
    val position: String,
    val points: String,
    val wins: String,

    @SerializedName("Driver")
    val driver: F1Driver,

    @SerializedName("Constructors")
    val constructors: List<F1Constructor>
)

// Driver information
data class F1Driver(
    val driverId: String,
    val givenName: String,
    val familyName: String,
    val nationality: String
)

// Constructor information
data class F1Constructor(
    val constructorId: String,
    val name: String
)

//API request

interface F1ApiService {

    // Driver championship
    @GET("2026/driverstandings.json")
    suspend fun getDriverStandings(): DriverStandingsResponse

    // Constructor championship
    @GET("2026/constructorstandings.json")
    suspend fun getConstructorStandings(): ConstructorStandingsResponse


    // Grand Prix calendar
    @GET("2026.json")
    suspend fun getRaceCalendar(): RaceCalendarResponse
}


// Create one reusable retrof ervice
object F1Api {

    private const val BASE_URL =
        "https://api.jolpi.ca/ergast/f1/"

    val service: F1ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(F1ApiService::class.java)
    }
}






// F1 Race Calendar API response
data class RaceCalendarResponse(
    @SerializedName("MRData")
    val mrData: RaceMRData
)

data class RaceMRData(
    @SerializedName("RaceTable")
    val raceTable: RaceTable
)

data class RaceTable(
    @SerializedName("Races")
    val races: List<F1Race>
)

// Information about each Grand Prix
data class F1Race(
    val season: String,
    val round: String,
    val raceName: String,
    val date: String,

    @SerializedName("Circuit")
    val circuit: F1Circuit
)

// Circuit information
data class F1Circuit(
    val circuitId: String,
    val circuitName: String,

    @SerializedName("Location")
    val location: F1Location
)

// Race location
data class F1Location(
    val locality: String,
    val country: String
)






// Constructor championship API response
data class ConstructorStandingsResponse(
    @SerializedName("MRData")
    val mrData: ConstructorMRData
)

data class ConstructorMRData(
    @SerializedName("StandingsTable")
    val standingsTable: ConstructorStandingsTable
)

data class ConstructorStandingsTable(
    @SerializedName("StandingsLists")
    val standingsLists: List<ConstructorStandingsList>
)

data class ConstructorStandingsList(
    @SerializedName("ConstructorStandings")
    val constructorStandings: List<ConstructorStanding>
)

data class ConstructorStanding(
    val position: String,
    val points: String,
    val wins: String,

    @SerializedName("Constructor")
    val constructor: F1Constructor
)

