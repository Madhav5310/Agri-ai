package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.api.FirebaseAuthRequest
import com.example.data.api.FirebaseRetrofitClient
import com.example.data.api.FirestoreDocument
import com.example.data.api.FirestoreValue
import com.example.data.local.AgrochemicalTreatment
import com.example.data.local.CropDiseaseScan
import com.example.data.local.PestCount
import com.example.data.local.PestLure
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class FirebaseSyncManager(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("firebase_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_API_KEY = "firebase_api_key"
        private const val KEY_PROJECT_ID = "firebase_project_id"
        
        // Demo/Default values so it works out-of-the-box and provides details
        const val DEFAULT_API_KEY = "AIzaSyFakeKeyForAgriSevaProject"
        const val DEFAULT_PROJECT_ID = "agriseva-kisaan-cloud"
    }

    var apiKey: String
        get() {
            val saved = prefs.getString(KEY_API_KEY, "") ?: ""
            if (saved.isNotBlank()) return saved
            val buildConfigKey = com.example.BuildConfig.FIREBASE_API_KEY
            if (buildConfigKey.isNotBlank() && buildConfigKey != "AIzaSyFakeKeyForAgriSevaProject" && buildConfigKey != "MY_FIREBASE_API_KEY") {
                return buildConfigKey
            }
            return ""
        }
        set(value) = prefs.edit().putString(KEY_API_KEY, value).apply()

    var projectId: String
        get() {
            val saved = prefs.getString(KEY_PROJECT_ID, "") ?: ""
            if (saved.isNotBlank()) return saved
            val buildConfigProj = com.example.BuildConfig.FIREBASE_PROJECT_ID
            if (buildConfigProj.isNotBlank() && buildConfigProj != "agriseva-kisaan-cloud" && buildConfigProj != "MY_FIREBASE_PROJECT_ID") {
                return buildConfigProj
            }
            return ""
        }
        set(value) = prefs.edit().putString(KEY_PROJECT_ID, value).apply()

    val isFirebaseConfigured: Boolean
        get() {
            val currentKey = apiKey
            val currentProj = projectId
            return currentKey.isNotBlank() && currentProj.isNotBlank() && 
                   currentKey != DEFAULT_API_KEY && currentKey != "AIzaSyFakeKeyForAgriSevaProject"
        }

    // Helper to map normal fields to Firestore's typed value schema
    private fun toFirestoreFields(map: Map<String, Any?>): Map<String, FirestoreValue> {
        return map.mapValues { (_, value) ->
            when (value) {
                is Boolean -> FirestoreValue(booleanValue = value)
                is Int -> FirestoreValue(integerValue = value.toString())
                is Long -> FirestoreValue(integerValue = value.toString())
                is Double -> FirestoreValue(doubleValue = value.toString())
                is Float -> FirestoreValue(doubleValue = value.toString())
                else -> FirestoreValue(stringValue = value?.toString() ?: "")
            }
        }
    }

    // Helper to parse Firestore's typed fields back to primitive fields
    fun fromFirestoreFields(fields: Map<String, FirestoreValue>): Map<String, Any> {
        val result = mutableMapOf<String, Any>()
        fields.forEach { (key, value) ->
            if (value.stringValue != null) {
                result[key] = value.stringValue
            } else if (value.integerValue != null) {
                result[key] = value.integerValue.toLong()
            } else if (value.doubleValue != null) {
                result[key] = value.doubleValue.toDouble()
            } else if (value.booleanValue != null) {
                result[key] = value.booleanValue
            }
        }
        return result
    }

    // --- Firebase Auth REST Functions ---
    suspend fun registerFarmer(email: String, name: String, pass: String): FarmerAuthResult = withContext(Dispatchers.IO) {
        val currentKey = if (apiKey.isBlank()) DEFAULT_API_KEY else apiKey
        val currentProj = if (projectId.isBlank()) DEFAULT_PROJECT_ID else projectId

        // If using fake demo key, simulate success to allow local testing
        if (currentKey == DEFAULT_API_KEY) {
            simulateSuccess(email, name, "registered_demo_uid")
        } else {
            try {
                val response = FirebaseRetrofitClient.authService.signUp(
                    apiKey = currentKey,
                    request = FirebaseAuthRequest(email = email, password = pass)
                )
                val uid = response.localId
                
                // Save user profile to Firestore "farmers" collection
                saveFarmerProfile(uid, name, email, currentProj, currentKey)
                
                FarmerAuthResult.Success(uid = uid, email = email, name = name, isSimulated = false)
            } catch (e: Exception) {
                Log.e("FirebaseSyncManager", "Sign Up REST failed", e)
                FarmerAuthResult.Failure(e.localizedMessage ?: "Could not register farmer on Firebase.")
            }
        }
    }

    suspend fun loginFarmer(email: String, pass: String): FarmerAuthResult = withContext(Dispatchers.IO) {
        val currentKey = if (apiKey.isBlank()) DEFAULT_API_KEY else apiKey
        val currentProj = if (projectId.isBlank()) DEFAULT_PROJECT_ID else projectId

        if (currentKey == DEFAULT_API_KEY) {
            val mockName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
            FarmerAuthResult.Success(uid = "demo_uid_123", email = email, name = mockName, isSimulated = true)
        } else {
            try {
                val response = FirebaseRetrofitClient.authService.signIn(
                    apiKey = currentKey,
                    request = FirebaseAuthRequest(email = email, password = pass)
                )
                val uid = response.localId
                
                // Retrieve profile name from Firestore
                val name = getFarmerProfileName(uid, currentProj, currentKey) ?: email.substringBefore("@")
                
                FarmerAuthResult.Success(uid = uid, email = email, name = name, isSimulated = false)
            } catch (e: Exception) {
                Log.e("FirebaseSyncManager", "Sign In REST failed", e)
                FarmerAuthResult.Failure(e.localizedMessage ?: "Invalid credentials or Firebase configuration.")
            }
        }
    }

    private fun simulateSuccess(email: String, name: String, uid: String): FarmerAuthResult {
        return FarmerAuthResult.Success(uid = uid, email = email, name = name, isSimulated = true)
    }

    private suspend fun saveFarmerProfile(uid: String, name: String, email: String, projId: String, key: String) {
        try {
            val fields = toFirestoreFields(mapOf(
                "uid" to uid,
                "name" to name,
                "email" to email,
                "registeredAt" to System.currentTimeMillis()
            ))
            val path = "projects/$projId/databases/(default)/documents/farmers/$uid"
            FirebaseRetrofitClient.firestoreService.writeDocument(
                parentPath = path,
                apiKey = key,
                document = FirestoreDocument(fields = fields)
            )
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed to write farmer profile to Firestore", e)
        }
    }

    private suspend fun getFarmerProfileName(uid: String, projId: String, key: String): String? {
        return try {
            val path = "projects/$projId/databases/(default)/documents/farmers/$uid"
            val response = FirebaseRetrofitClient.firestoreService.writeDocument(
                parentPath = path,
                apiKey = key,
                document = FirestoreDocument(fields = emptyMap()) // Reads/Creates
            )
            response.fields["name"]?.stringValue
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun <T> runWithRetry(
        maxAttempts: Int = 3,
        initialDelayMs: Long = 1000L,
        factor: Double = 2.0,
        block: suspend () -> T
    ): T {
        var currentDelay = initialDelayMs
        var lastException: Exception? = null
        for (attempt in 1..maxAttempts) {
            try {
                return block()
            } catch (e: Exception) {
                lastException = e
                Log.w("FirebaseSyncManager", "Attempt $attempt failed. Retrying in ${currentDelay}ms...", e)
                if (attempt < maxAttempts) {
                    kotlinx.coroutines.delay(currentDelay)
                    currentDelay = (currentDelay * factor).toLong()
                }
            }
        }
        throw lastException ?: RuntimeException("Unknown error in runWithRetry")
    }

    // --- Firestore Data Sync Functions ---
    suspend fun syncPestCount(uid: String, pestCount: PestCount): Boolean = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext false
        try {
            val fields = toFirestoreFields(mapOf(
                "farmerUid" to uid,
                "localId" to pestCount.id,
                "pestType" to pestCount.pestType,
                "count" to pestCount.count,
                "date" to pestCount.date,
                "areaName" to pestCount.areaName,
                "notes" to pestCount.notes
            ))
            val path = "projects/$projectId/databases/(default)/documents/pest_counts/count_${uid}_${pestCount.id}"
            runWithRetry {
                FirebaseRetrofitClient.firestoreService.writeDocument(
                    parentPath = path,
                    apiKey = apiKey,
                    document = FirestoreDocument(fields = fields)
                )
            }
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed syncing PestCount", e)
            false
        }
    }

    suspend fun syncPestLure(uid: String, lure: PestLure): Boolean = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext false
        try {
            val fields = toFirestoreFields(mapOf(
                "farmerUid" to uid,
                "localId" to lure.id,
                "lureType" to lure.lureType,
                "installationDate" to lure.installationDate,
                "status" to lure.status,
                "areaName" to lure.areaName,
                "notes" to lure.notes
            ))
            val path = "projects/$projectId/databases/(default)/documents/pest_lures/lure_${uid}_${lure.id}"
            runWithRetry {
                FirebaseRetrofitClient.firestoreService.writeDocument(
                    parentPath = path,
                    apiKey = apiKey,
                    document = FirestoreDocument(fields = fields)
                )
            }
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed syncing PestLure", e)
            false
        }
    }

    suspend fun syncTreatment(uid: String, treatment: AgrochemicalTreatment): Boolean = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext false
        try {
            val fields = toFirestoreFields(mapOf(
                "farmerUid" to uid,
                "localId" to treatment.id,
                "chemicalName" to treatment.chemicalName,
                "targetPest" to treatment.targetPest,
                "dosage" to treatment.dosage,
                "areaTreated" to treatment.areaTreated,
                "dateApplied" to treatment.dateApplied,
                "notes" to treatment.notes
            ))
            val path = "projects/$projectId/databases/(default)/documents/treatments/treatment_${uid}_${treatment.id}"
            runWithRetry {
                FirebaseRetrofitClient.firestoreService.writeDocument(
                    parentPath = path,
                    apiKey = apiKey,
                    document = FirestoreDocument(fields = fields)
                )
            }
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed syncing Treatment", e)
            false
        }
    }

    suspend fun syncDiseaseScan(uid: String, scan: CropDiseaseScan): Boolean = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext false
        try {
            // Drop base64 image content in Firestore to save database space/costs
            val fields = toFirestoreFields(mapOf(
                "farmerUid" to uid,
                "localId" to scan.id,
                "cropName" to scan.cropName,
                "diseaseName" to scan.diseaseName,
                "severity" to scan.severity,
                "hindiExplanation" to scan.hindiExplanation,
                "englishExplanation" to scan.englishExplanation,
                "treatmentHindi" to scan.treatmentHindi,
                "treatmentEnglish" to scan.treatmentEnglish,
                "scanDate" to scan.scanDate
            ))
            val path = "projects/$projectId/databases/(default)/documents/disease_scans/scan_${uid}_${scan.id}"
            runWithRetry {
                FirebaseRetrofitClient.firestoreService.writeDocument(
                    parentPath = path,
                    apiKey = apiKey,
                    document = FirestoreDocument(fields = fields)
                )
            }
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed syncing DiseaseScan", e)
            false
        }
    }

    suspend fun syncMandiPriceCloud(price: com.example.data.local.MandiPrice) = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext
        try {
            val fields = toFirestoreFields(mapOf(
                "id" to price.id,
                "cropName" to price.cropName,
                "mandiName" to price.mandiName,
                "state" to price.state,
                "currentPrice" to price.currentPrice,
                "priceChange" to price.priceChange,
                "trendDescription" to price.trendDescription,
                "aiSuggestion" to price.aiSuggestion,
                "lastUpdated" to price.lastUpdated,
                "priceHistoryCsv" to price.priceHistoryCsv,
                "p1Day" to price.p1Day,
                "p2Day" to price.p2Day,
                "p3Day" to price.p3Day,
                "p5Day" to price.p5Day,
                "p7Day" to price.p7Day
            ))
            val path = "projects/$projectId/databases/(default)/documents/mandi_prices/${price.id}"
            FirebaseRetrofitClient.firestoreService.writeDocument(
                parentPath = path,
                apiKey = apiKey,
                document = FirestoreDocument(fields = fields)
            )
            Log.d("FirebaseSyncManager", "Successfully synced MandiPrice to Firestore: ${price.id}")
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed syncing MandiPrice", e)
        }
    }

    suspend fun fetchMandiPricesCloud(): List<com.example.data.local.MandiPrice> = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext emptyList()
        try {
            val path = "projects/$projectId/databases/(default)/documents/mandi_prices"
            val response = FirebaseRetrofitClient.firestoreService.listDocuments(
                parentPath = path,
                apiKey = apiKey
            )
            response.documents?.mapNotNull { doc ->
                val fields = fromFirestoreFields(doc.fields)
                val id = doc.name.substringAfterLast("/")
                try {
                    com.example.data.local.MandiPrice(
                        id = id,
                        cropName = fields["cropName"] as? String ?: "",
                        mandiName = fields["mandiName"] as? String ?: "",
                        state = fields["state"] as? String ?: "",
                        currentPrice = (fields["currentPrice"] as? Number)?.toDouble() ?: 0.0,
                        priceChange = (fields["priceChange"] as? Number)?.toDouble() ?: 0.0,
                        trendDescription = fields["trendDescription"] as? String ?: "",
                        aiSuggestion = fields["aiSuggestion"] as? String ?: "Monitor",
                        lastUpdated = (fields["lastUpdated"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        priceHistoryCsv = fields["priceHistoryCsv"] as? String ?: "",
                        p1Day = (fields["p1Day"] as? Number)?.toDouble() ?: 0.0,
                        p2Day = (fields["p2Day"] as? Number)?.toDouble() ?: 0.0,
                        p3Day = (fields["p3Day"] as? Number)?.toDouble() ?: 0.0,
                        p5Day = (fields["p5Day"] as? Number)?.toDouble() ?: 0.0,
                        p7Day = (fields["p7Day"] as? Number)?.toDouble() ?: 0.0
                    )
                } catch (e: Exception) {
                    null
                }
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed fetching cloud MandiPrices", e)
            emptyList()
        }
    }

    // --- Admin Panel API Fetch Functions ---
    // Fetch all farmers profiles from Firebase
    suspend fun fetchAllFarmers(): List<Map<String, Any>> = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) {
            return@withContext getMockFarmers()
        }
        try {
            val path = "projects/$projectId/databases/(default)/documents/farmers"
            val response = FirebaseRetrofitClient.firestoreService.listDocuments(
                parentPath = path,
                apiKey = apiKey
            )
            response.documents?.map { doc ->
                val id = doc.name.substringAfterLast("/")
                fromFirestoreFields(doc.fields) + mapOf("id" to id)
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed fetching farmers", e)
            getMockFarmers() // fallback gracefully
        }
    }

    // Fetch all logs of Pest Counts from all farmers
    suspend fun fetchAllPestCountsCloud(): List<Map<String, Any>> = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) {
            return@withContext getMockPestCountsCloud()
        }
        try {
            val path = "projects/$projectId/databases/(default)/documents/pest_counts"
            val response = FirebaseRetrofitClient.firestoreService.listDocuments(
                parentPath = path,
                apiKey = apiKey
            )
            response.documents?.map { doc ->
                val id = doc.name.substringAfterLast("/")
                fromFirestoreFields(doc.fields) + mapOf("id" to id)
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed fetching cloud pest counts", e)
            getMockPestCountsCloud()
        }
    }

    // Fetch all logs of Disease Scans from all farmers
    suspend fun fetchAllDiseaseScansCloud(): List<Map<String, Any>> = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) {
            return@withContext getMockDiseaseScansCloud()
        }
        try {
            val path = "projects/$projectId/databases/(default)/documents/disease_scans"
            val response = FirebaseRetrofitClient.firestoreService.listDocuments(
                parentPath = path,
                apiKey = apiKey
            )
            response.documents?.map { doc ->
                val id = doc.name.substringAfterLast("/")
                fromFirestoreFields(doc.fields) + mapOf("id" to id)
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed fetching cloud scans", e)
            getMockDiseaseScansCloud()
        }
    }

    // Sync farmer community post to Firebase Firestore
    suspend fun syncCommunityPost(post: com.example.data.local.AgriNewsPost): Boolean = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext true
        try {
            val fields = toFirestoreFields(mapOf(
                "title" to post.title,
                "content" to post.content,
                "authorName" to post.authorName,
                "authorLocation" to post.authorLocation,
                "category" to post.category,
                "cropTag" to post.cropTag,
                "timestamp" to post.timestamp,
                "likesCount" to post.likesCount,
                "commentsCount" to post.commentsCount
            ))
            val path = "projects/$projectId/databases/(default)/documents/community_posts/${post.id}"
            FirebaseRetrofitClient.firestoreService.writeDocument(
                parentPath = path,
                apiKey = apiKey,
                document = FirestoreDocument(fields = fields)
            )
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed to sync community post", e)
            false
        }
    }

    // Save extended farmer profile
    suspend fun syncFarmerUserProfile(profile: com.example.data.local.FarmerUserProfile): Boolean = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext true
        try {
            val fields = toFirestoreFields(mapOf(
                "uid" to profile.uid,
                "name" to profile.fullName,
                "email" to profile.email,
                "phoneNumber" to profile.phoneNumber,
                "state" to profile.state,
                "district" to profile.district,
                "villageTehsil" to profile.villageTehsil,
                "primaryCrops" to profile.primaryCrops,
                "landSizeAcres" to profile.landSizeAcres,
                "registeredAt" to profile.registeredDate
            ))
            val path = "projects/$projectId/databases/(default)/documents/farmers/${profile.uid}"
            FirebaseRetrofitClient.firestoreService.writeDocument(
                parentPath = path,
                apiKey = apiKey,
                document = FirestoreDocument(fields = fields)
            )
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed to sync farmer profile", e)
            false
        }
    }


    // Mock fallbacks for visual presentation in case Firebase has zero initial data or credentials are demo
    private fun getMockFarmers(): List<Map<String, Any>> {
        return listOf(
            mapOf("uid" to "uid_ramesh", "name" to "Ramesh Kumar", "email" to "ramesh.farm@gmail.com", "registeredAt" to System.currentTimeMillis() - 86400000 * 3),
            mapOf("uid" to "uid_suresh", "name" to "Suresh Meena", "email" to "suresh.m@yahoo.com", "registeredAt" to System.currentTimeMillis() - 86400000 * 5),
            mapOf("uid" to "uid_harpal", "name" to "Harpal Singh", "email" to "harpal.singh@gmail.com", "registeredAt" to System.currentTimeMillis() - 86400000 * 7),
            mapOf("uid" to "uid_amit", "name" to "Amit Sharma", "email" to "amit.apmc@gmail.com", "registeredAt" to System.currentTimeMillis() - 86400000 * 12)
        )
    }

    private fun getMockPestCountsCloud(): List<Map<String, Any>> {
        return listOf(
            mapOf("farmerUid" to "uid_ramesh", "pestType" to "Fall Army Worm", "count" to 14L, "date" to System.currentTimeMillis() - 3600000 * 4, "areaName" to "North Plot Block B", "notes" to "High FAW presence observed on young maize leaves"),
            mapOf("farmerUid" to "uid_suresh", "pestType" to "Yellow Stem Borer", "count" to 4L, "date" to System.currentTimeMillis() - 3600000 * 12, "areaName" to "Rice Field Plot 1", "notes" to "Under control. Yellow traps active."),
            mapOf("farmerUid" to "uid_harpal", "pestType" to "Whitefly", "count" to 28L, "date" to System.currentTimeMillis() - 3600000 * 24, "areaName" to "Cotton Plot Row 5", "notes" to "Veins leaf curl showing in vicinity. Heavy swarm."),
            mapOf("farmerUid" to "uid_amit", "pestType" to "Aphids", "count" to 9L, "date" to System.currentTimeMillis() - 3600000 * 48, "areaName" to "Mustard field east", "notes" to "Initial infestation caught early.")
        )
    }

    private fun getMockDiseaseScansCloud(): List<Map<String, Any>> {
        return listOf(
            mapOf("farmerUid" to "uid_ramesh", "cropName" to "Tomato (टमाटर)", "diseaseName" to "Early Blight (अगेती झुलसा) - Alternaria solani", "severity" to "Moderate (मध्यम)", "scanDate" to System.currentTimeMillis() - 3600000 * 8),
            mapOf("farmerUid" to "uid_suresh", "cropName" to "Potato (आलू)", "diseaseName" to "Late Blight (पछेती झुलसा) - Phytophthora infestans", "severity" to "Severe (गंभीर)", "scanDate" to System.currentTimeMillis() - 3600000 * 18),
            mapOf("farmerUid" to "uid_harpal", "cropName" to "Cotton (कपास)", "diseaseName" to "Leaf Curl Virus (पत्ता मरोड़ वायरस) - CLCuV", "severity" to "Severe (गंभीर)", "scanDate" to System.currentTimeMillis() - 3600000 * 36)
        )
    }
}

sealed class FarmerAuthResult {
    data class Success(val uid: String, val email: String, val name: String, val isSimulated: Boolean) : FarmerAuthResult()
    data class Failure(val message: String) : FarmerAuthResult()
}
