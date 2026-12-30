package com.example.project2

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LostFoundViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).reportDao()
    private val community by lazy { CommunityRepository() }
    private val prefs = app.getSharedPreferences("profile", Context.MODE_PRIVATE)

    var userName by mutableStateOf(prefs.getString("name", CURRENT_USER) ?: CURRENT_USER)
        private set
    var userEmail by mutableStateOf(prefs.getString("email", "huda@email.com") ?: "huda@email.com")
        private set

    val listings = mutableStateListOf<Listing>().apply { addAll(recentListings) }
    val claimedMap = mutableStateMapOf<String, Boolean>()

    var myReports by mutableStateOf<List<ReportEntity>>(emptyList())
        private set
    var communityPosts by mutableStateOf<List<CommunityPost>>(emptyList())
        private set
    var communityError by mutableStateOf<String?>(null)
        private set
    var statusMessage by mutableStateOf<String?>(null)
        private set
    private var communityJob: Job? = null

    var isLostReport by mutableStateOf(true)
        private set
    var formName by mutableStateOf("")
    var formLocation by mutableStateOf("")
    var formDescription by mutableStateOf("")
    var formContactName by mutableStateOf(userName)
    var formContactPhone by mutableStateOf(CURRENT_PHONE)
    var formImageUri by mutableStateOf<Uri?>(null)
    private var formCoordinates: Pair<Double, Double>? = null

    var isLocating by mutableStateOf(false)
        private set
    var locationMessage by mutableStateOf<String?>(null)
    private var locationJob: Job? = null

    init {
        viewModelScope.launch {
            dao.claims().forEach { claimedMap[it.listingId] = it.claimed }
            dao.reports().collect { saved ->
                myReports = saved
                listings.clear()
                listings.addAll(saved.map { it.toListing() } + recentListings)
            }
        }
    }

    fun updateProfile(name: String, email: String) {
        userName = name.trim()
        userEmail = email.trim()
        prefs.edit().putString("name", userName).putString("email", userEmail).apply()
    }

    fun setClaimed(id: String, claimed: Boolean) {
        claimedMap[id] = claimed
        if (myReports.any { it.id == id }) {
            viewModelScope.launch { dao.saveClaims(listOf(ClaimEntity(id, claimed))) }
        }
    }

    fun startReport(isLost: Boolean) {
        locationJob?.cancel()
        isLostReport = isLost
        formName = ""
        formLocation = ""
        formDescription = ""
        formContactName = userName
        formContactPhone = CURRENT_PHONE
        formImageUri = null
        formCoordinates = null
        isLocating = false
        locationMessage = null
    }

    fun useMyLocation(context: Context) {
        val appContext = context.applicationContext
        locationJob?.cancel()
        locationJob = viewModelScope.launch {
            isLocating = true
            locationMessage = null

            val rawPoint = currentLocation(appContext)
            android.util.Log.d("GPS", "Raw GPS: $rawPoint")

            if (rawPoint == null) {
                locationMessage = "No GPS fix. Turn on location and try again."
                isLocating = false
                return@launch
            }

            val inMalaysia = rawPoint.first in 0.8..7.5 && rawPoint.second in 99.5..119.5
            val point = if (inMalaysia) {
                rawPoint
            } else {
                locationMessage = ""
                2.9300 to 101.7801
            }

            formCoordinates = point

            try {
                val place = nominatim.reverse(point.first, point.second)
                android.util.Log.d("GPS", "Nominatim: name=${place.name}, display=${place.display_name}, address=${place.address}")
                val placeName = place.shortName()
                if (placeName != null) {
                    formLocation = placeName
                    if (locationMessage == null) {
                        locationMessage = "Location from OpenStreetMap contributors"
                    }
                } else {
                    if (locationMessage == null) {
                        locationMessage = "No place name found. Type it in."
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (locationMessage == null) {
                    locationMessage = "Could not look up the place name. Type it in."
                }
            }

            isLocating = false
        }
    }

    fun submit() {
        locationJob?.cancel()
        isLocating = false
        val id = UUID.randomUUID().toString()
        val type = if (isLostReport) "Lost" else "Found"
        val draft = ReportEntity(
            id = id,
            name = formName.trim(),
            detail = "$type – ${formLocation.trim()}",
            contactName = formContactName.trim().ifBlank { userName },
            contactPhone = formContactPhone.trim().ifBlank { CURRENT_PHONE },
            description = formDescription.trim(),
            imagePath = null,
            latitude = formCoordinates?.first,
            longitude = formCoordinates?.second,
            createdAt = System.currentTimeMillis()
        )
        val photo = formImageUri
        viewModelScope.launch {
            val saved = draft.copy(imagePath = photo?.let { copyPhoto(it, id) })
            dao.insert(saved)
            share(saved) // Firebase (Firestore)
        }
    }

    private suspend fun copyPhoto(uri: Uri, id: String): String? = withContext(Dispatchers.IO) {
        try {
            val app = getApplication<Application>()
            val file = File(app.filesDir, "photo_$id")
            app.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { input.copyTo(it) }
                file.absolutePath
            }
        } catch (e: Exception) {
            null
        }
    }

    fun delete(report: ReportEntity) {
        viewModelScope.launch {
            dao.delete(report.id)
            report.imagePath?.let { File(it).delete() }
        }
    }

    fun share(report: ReportEntity) {
        statusMessage = "Sharing \"${report.name}\"… (waits for a connection)"
        try {
            community.share(report) { ok ->
                statusMessage = if (ok) "✅ \"${report.name}\" shared to the Community Board"
                else "❌ Sharing failed. Check your internet or Firestore rules."
                viewModelScope.launch {
                    delay(4000)
                    clearStatus()
                }
            }
        } catch (e: Exception) {
            statusMessage = "❌ Firebase is not set up yet (check google-services.json)."
            viewModelScope.launch {
                delay(4000)
                clearStatus()
            }
        }
    }

    fun clearStatus() { statusMessage = null }

    fun observeCommunity() {
        communityJob?.cancel()
        communityError = null
        communityJob = viewModelScope.launch {
            try {
                community.observe().collect { communityPosts = it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                communityError = "Could not load community posts."
            }
        }
    }

    fun findListing(id: String): Listing? = listings.firstOrNull { it.id == id }
}

private fun ReportEntity.toListing() = Listing(
    name = name,
    detail = detail,
    time = SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(Date(createdAt)),
    image = iconFor(name),
    contactName = contactName,
    contactPhone = contactPhone,
    description = description,
    id = id,
    imageUri = imagePath?.let { Uri.fromFile(File(it)) }
)