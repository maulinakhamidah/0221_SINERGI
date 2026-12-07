package com.example.orgmanager.data.remote

import com.example.orgmanager.data.model.AbsensiDivisi
import com.example.orgmanager.data.model.Announcement
import com.example.orgmanager.data.model.AuthResponse
import com.example.orgmanager.data.model.CheckinPresensiRequest
import com.example.orgmanager.data.model.CreateAnnouncementRequest
import com.example.orgmanager.data.model.CreateEventRequest
import com.example.orgmanager.data.model.CreateIuranRequest
import com.example.orgmanager.data.model.CreateNotulensiRequest
import com.example.orgmanager.data.model.CreatePerizinanRequest
import com.example.orgmanager.data.model.Event
import com.example.orgmanager.data.model.ItemResponse
import com.example.orgmanager.data.model.IuranKas
import com.example.orgmanager.data.model.ListResponse
import com.example.orgmanager.data.model.LoginRequest
import com.example.orgmanager.data.model.MarkIuranLunasRequest
import com.example.orgmanager.data.model.MessageResponse
import com.example.orgmanager.data.model.NotulensiRapat
import com.example.orgmanager.data.model.PerizinanChat
import com.example.orgmanager.data.model.RegisterRequest
import com.example.orgmanager.data.model.UpdatePerizinanStatusRequest
import com.example.orgmanager.data.model.UpdatePresensiRequest
import com.example.orgmanager.data.model.User
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SinergiApiService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @GET("users")
    suspend fun getUsers(): ListResponse<User>

    @GET("kegiatan")
    suspend fun getKegiatan(): ListResponse<Event>

    @POST("kegiatan")
    suspend fun createKegiatan(@Body body: CreateEventRequest): ItemResponse<Event>

    @DELETE("kegiatan/{id}")
    suspend fun deleteKegiatan(@Path("id") id: String): MessageResponse

    @GET("pengumuman")
    suspend fun getPengumuman(): ListResponse<Announcement>

    @POST("pengumuman")
    suspend fun createPengumuman(@Body body: CreateAnnouncementRequest): ItemResponse<Announcement>

    @DELETE("pengumuman/{id}")
    suspend fun deletePengumuman(@Path("id") id: String): MessageResponse

    @GET("notulensi")
    suspend fun getNotulensi(): ListResponse<NotulensiRapat>

    @POST("notulensi")
    suspend fun createNotulensi(@Body body: CreateNotulensiRequest): ItemResponse<NotulensiRapat>

    @GET("iuran-kas")
    suspend fun getIuranKas(): ListResponse<IuranKas>

    @POST("iuran-kas")
    suspend fun createIuranKas(@Body body: CreateIuranRequest): ItemResponse<IuranKas>

    @PUT("iuran-kas/{id}/lunas")
    suspend fun markIuranLunas(
        @Path("id") id: String,
        @Body body: MarkIuranLunasRequest
    ): ItemResponse<IuranKas>

    @GET("perizinan")
    suspend fun getPerizinan(): ListResponse<PerizinanChat>

    @POST("perizinan")
    suspend fun createPerizinan(@Body body: CreatePerizinanRequest): ItemResponse<PerizinanChat>

    @PUT("perizinan/{id}/status")
    suspend fun updatePerizinanStatus(
        @Path("id") id: String,
        @Body body: UpdatePerizinanStatusRequest
    ): ItemResponse<PerizinanChat>

    @GET("presensi")
    suspend fun getPresensi(): ListResponse<AbsensiDivisi>

    @POST("presensi/checkin")
    suspend fun checkinPresensi(@Body body: CheckinPresensiRequest): ItemResponse<AbsensiDivisi>

    @PUT("presensi/{id}")
    suspend fun updatePresensi(
        @Path("id") id: String,
        @Body body: UpdatePresensiRequest
    ): ItemResponse<AbsensiDivisi>
}
