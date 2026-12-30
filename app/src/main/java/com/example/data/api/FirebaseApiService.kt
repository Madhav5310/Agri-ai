package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class FirebaseAuthRequest(
    val email: String,
    val password: String,
    val returnSecureToken: Boolean = true
)

@JsonClass(generateAdapter = true)
data class FirebaseAuthResponse(
    val localId: String,
    val email: String,
    val idToken: String?,
    val refreshToken: String?,
    val expiresIn: String?
)

@JsonClass(generateAdapter = true)
data class FirestoreDocument(
    val fields: Map<String, FirestoreValue>
)

@JsonClass(generateAdapter = true)
data class FirestoreValue(
    val stringValue: String? = null,
    val integerValue: String? = null,
    val doubleValue: String? = null,
    val booleanValue: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class FirestoreListResponse(
    val documents: List<FirestoreDocumentDetail>? = null
)

@JsonClass(generateAdapter = true)
data class FirestoreDocumentDetail(
    val name: String,
    val fields: Map<String, FirestoreValue>
)

interface FirebaseAuthApiService {
    @POST("v1/accounts:signUp")
    suspend fun signUp(
        @Query("key") apiKey: String,
        @Body request: FirebaseAuthRequest
    ): FirebaseAuthResponse

    @POST("v1/accounts:signInWithPassword")
    suspend fun signIn(
        @Query("key") apiKey: String,
        @Body request: FirebaseAuthRequest
    ): FirebaseAuthResponse
}

interface FirestoreApiService {
    @PATCH("v1/{parent}")
    suspend fun writeDocument(
        @Path(value = "parent", encoded = true) parentPath: String,
        @Query("key") apiKey: String?,
        @Body document: FirestoreDocument
    ): FirestoreDocumentDetail

    @GET("v1/{parent}")
    suspend fun listDocuments(
        @Path(value = "parent", encoded = true) parentPath: String,
        @Query("key") apiKey: String?
    ): FirestoreListResponse
}

object FirebaseRetrofitClient {
    private const val AUTH_BASE_URL = "https://identitytoolkit.googleapis.com/"
    private const val FIRESTORE_BASE_URL = "https://firestore.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val authService: FirebaseAuthApiService by lazy {
        Retrofit.Builder()
            .baseUrl(AUTH_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FirebaseAuthApiService::class.java)
    }

    val firestoreService: FirestoreApiService by lazy {
        Retrofit.Builder()
            .baseUrl(FIRESTORE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FirestoreApiService::class.java)
    }
}
