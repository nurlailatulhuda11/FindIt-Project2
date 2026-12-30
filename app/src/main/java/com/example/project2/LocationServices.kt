package com.example.project2

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query


data class AddressDetails(
    val house_number: String?,
    val road: String?,
    val neighbourhood: String?,
    val suburb: String?,
    val city: String?,
    val town: String?,
    val university: String?,
    val college: String?,
    val amenity: String?
)

data class PlaceResponse(
    val name: String?,
    val display_name: String?,
    val address: AddressDetails?
)

interface NominatimApi {

    @Headers("User-Agent: FindIt-StudentProject/2.0 (com.example.project2)")
    @GET("reverse?format=jsonv2&zoom=19&addressdetails=1")
    suspend fun reverse(@Query("lat") lat: Double, @Query("lon") lon: Double): PlaceResponse
}

val nominatim: NominatimApi by lazy {
    Retrofit.Builder()
        .baseUrl("https://nominatim.openstreetmap.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NominatimApi::class.java)
}

fun PlaceResponse.shortName(): String? {
    name?.takeIf { it.isNotBlank() }?.let { return it }

    val a = address
    if (a != null) {
        a.college?.takeIf { it.isNotBlank() }?.let { return it }
        a.university?.takeIf { it.isNotBlank() }?.let { return it }
        a.neighbourhood?.takeIf { it.isNotBlank() }?.let { return it }


        val area = a.suburb ?: a.city ?: a.town
        val street = a.road
        val parts = listOfNotNull(street, area).filter { it.isNotBlank() }
        if (parts.isNotEmpty()) return parts.joinToString(", ")
    }

    return display_name?.split(",")?.take(2)?.joinToString(",")?.takeIf { it.isNotBlank() }
}


@SuppressLint("MissingPermission")
suspend fun currentLocation(context: Context): Pair<Double, Double>? =
    suspendCancellableCoroutine { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }

        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMaxUpdateAgeMillis(0)
            .setDurationMillis(15_000)
            .build()

        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(request, cts.token)
            .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc?.let { it.latitude to it.longitude }) }
            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
    }