package com.example.orgmanager.apiservice

import com.example.orgmanager.modeldata.AbsensiDivisi
import com.example.orgmanager.modeldata.Announcement
import com.example.orgmanager.modeldata.AuthResponse
import com.example.orgmanager.modeldata.CheckinPresensiRequest
import com.example.orgmanager.modeldata.CreateAnnouncementRequest
import com.example.orgmanager.modeldata.CreateDivisiRequest
import com.example.orgmanager.modeldata.CreateEventRequest
import com.example.orgmanager.modeldata.CreateIuranRequest
import com.example.orgmanager.modeldata.CreateNotulensiRequest
import com.example.orgmanager.modeldata.CreatePerizinanRequest
import com.example.orgmanager.modeldata.CreateUserAdminRequest
import com.example.orgmanager.modeldata.Divisi
import com.example.orgmanager.modeldata.Event
import com.example.orgmanager.modeldata.ItemResponse
import com.example.orgmanager.modeldata.IuranKas
import com.example.orgmanager.modeldata.ListResponse
import com.example.orgmanager.modeldata.LoginRequest
import com.example.orgmanager.modeldata.MarkIuranLunasRequest
import com.example.orgmanager.modeldata.MessageResponse
import com.example.orgmanager.modeldata.NotulensiRapat
import com.example.orgmanager.modeldata.PerizinanChat
import com.example.orgmanager.modeldata.RefreshTokenRequest
import com.example.orgmanager.modeldata.RegisterRequest
import com.example.orgmanager.modeldata.UpdatePerizinanStatusRequest
import com.example.orgmanager.modeldata.UpdatePresensiRequest
import com.example.orgmanager.modeldata.UpdateProfileRequest
import com.example.orgmanager.modeldata.User
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SinergiApiService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("auth/refresh")
    suspend fun refreshToken(@Body body: RefreshTokenRequest): AuthResponse

    @GET("divisi")
    suspend fun getDivisi(@Query("search") search: String? = null): ListResponse<Divisi>

    @POST("divisi")
    suspend fun createDivisi(@Body body: CreateDivisiRequest): ItemResponse<Divisi>

    @PUT("divisi/{id}")
    suspend fun updateDivisi(
        @Path("id") id: String,
        @Body body: CreateDivisiRequest
    ): ItemResponse<Divisi>

    @DELETE("divisi/{id}")
    suspend fun deleteDivisi(@Path("id") id: String): MessageResponse

    @GET("users")
    suspend fun getUsers(@Query("search") search: String? = null): ListResponse<User>

    @POST("users")
    suspend fun createUser(@Body body: CreateUserAdminRequest): ItemResponse<User>

    @PUT("users/me")
    suspend fun updateMyProfile(@Body body: UpdateProfileRequest): ItemResponse<User>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String): MessageResponse

    @GET("kegiatan")
    suspend fun getKegiatan(@Query("search") search: String? = null): ListResponse<Event>

    @POST("kegiatan")
    suspend fun createKegiatan(@Body body: CreateEventRequest): ItemResponse<Event>

    @PUT("kegiatan/{id}")
    suspend fun updateKegiatan(
        @Path("id") id: String,
        @Body body: CreateEventRequest
    ): ItemResponse<Event>

    @DELETE("kegiatan/{id}")
    suspend fun deleteKegiatan(@Path("id") id: String): MessageResponse

    @GET("pengumuman")
    suspend fun getPengumuman(@Query("search") search: String? = null): ListResponse<Announcement>

    @POST("pengumuman")
    suspend fun createPengumuman(@Body body: CreateAnnouncementRequest): ItemResponse<Announcement>

    @PUT("pengumuman/{id}")
    suspend fun updatePengumuman(
        @Path("id") id: String,
        @Body body: CreateAnnouncementRequest
    ): ItemResponse<Announcement>

    @DELETE("pengumuman/{id}")
    suspend fun deletePengumuman(@Path("id") id: String): MessageResponse

    @GET("notulensi")
    suspend fun getNotulensi(
        @Query("division") division: String? = null,
        @Query("search") search: String? = null
    ): ListResponse<NotulensiRapat>

    @POST("notulensi")
    suspend fun createNotulensi(@Body body: CreateNotulensiRequest): ItemResponse<NotulensiRapat>

    @PUT("notulensi/{id}")
    suspend fun updateNotulensi(
        @Path("id") id: String,
        @Body body: CreateNotulensiRequest
    ): ItemResponse<NotulensiRapat>

    @DELETE("notulensi/{id}")
    suspend fun deleteNotulensi(@Path("id") id: String): MessageResponse

    @GET("iuran-kas")
    suspend fun getIuranKas(@Query("search") search: String? = null): ListResponse<IuranKas>

    @POST("iuran-kas")
    suspend fun createIuranKas(@Body body: CreateIuranRequest): ItemResponse<IuranKas>

    @PUT("iuran-kas/{id}")
    suspend fun updateIuranKas(
        @Path("id") id: String,
        @Body body: CreateIuranRequest
    ): ItemResponse<IuranKas>

    @PUT("iuran-kas/{id}/lunas")
    suspend fun markIuranLunas(
        @Path("id") id: String,
        @Body body: MarkIuranLunasRequest
    ): ItemResponse<IuranKas>

    @DELETE("iuran-kas/{id}")
    suspend fun deleteIuranKas(@Path("id") id: String): MessageResponse

    @GET("perizinan")
    suspend fun getPerizinan(@Query("search") search: String? = null): ListResponse<PerizinanChat>

    @POST("perizinan")
    suspend fun createPerizinan(@Body body: CreatePerizinanRequest): ItemResponse<PerizinanChat>

    @PUT("perizinan/{id}/status")
    suspend fun updatePerizinanStatus(
        @Path("id") id: String,
        @Body body: UpdatePerizinanStatusRequest
    ): ItemResponse<PerizinanChat>

    @DELETE("perizinan/{id}")
    suspend fun deletePerizinan(@Path("id") id: String): MessageResponse

    @GET("presensi")
    suspend fun getPresensi(@Query("search") search: String? = null): ListResponse<AbsensiDivisi>

    @POST("presensi/checkin")
    suspend fun checkinPresensi(@Body body: CheckinPresensiRequest): ItemResponse<AbsensiDivisi>

    @PUT("presensi/{id}")
    suspend fun updatePresensi(
        @Path("id") id: String,
        @Body body: UpdatePresensiRequest
    ): ItemResponse<AbsensiDivisi>

    @DELETE("presensi/{id}")
    suspend fun deletePresensi(@Path("id") id: String): MessageResponse
}
