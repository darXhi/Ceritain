package com.ceritain.app.data.remote

import com.ceritain.app.data.model.Appointment
import com.ceritain.app.data.model.Doctor
import com.ceritain.app.data.model.Post
import com.ceritain.app.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Retrofit API contract prepared for future backend integration
interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<SessionResponseDto>

    @GET("me")
    suspend fun getMe(@Header("Authorization") authorization: String): Response<ProfileResponseDto>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<ApiResponse<Boolean>>

    @GET("doctors")
    suspend fun getDoctors(
        @Query("query") query: String?,
        @Query("category") category: String?
    ): Response<ApiResponse<List<Doctor>>>

    @GET("doctors/{id}")
    suspend fun getDoctorById(@Path("id") id: String): Response<ApiResponse<Doctor>>

    @POST("appointments")
    suspend fun bookAppointment(@Body request: BookAppointmentRequestDto): Response<ApiResponse<Appointment>>

    @GET("appointments")
    suspend fun getAppointments(): Response<ApiResponse<List<Appointment>>>

    @GET("posts")
    suspend fun getPosts(@Query("category") category: String?): Response<ApiResponse<List<Post>>>

    @POST("posts")
    suspend fun createPost(@Body request: CreatePostRequestDto): Response<ApiResponse<Post>>
}

// Data Transfer Objects (DTOs)
data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RegisterRequestDto(
    val fullName: String,
    val username: String,
    val phoneNumber: String,
    val password: String
)

data class AuthResponseDto(
    val token: String,
    val user: User
)

data class BookAppointmentRequestDto(
    val doctorId: String,
    val date: String,
    val timeSlot: String,
    val method: String,
    val paymentMethod: String
)

data class CreatePostRequestDto(
    val content: String,
    val category: String,
    val isAnonymous: Boolean
)
