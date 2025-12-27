package com.example.androidproject.data.remote.api

import com.example.androidproject.data.remote.model.ApiNote
import com.example.androidproject.data.remote.model.ApiResponse
import retrofit2.Response
import retrofit2.http.*

interface NotesApi {

    @GET("notes")
    suspend fun getAllNotes(): Response<ApiResponse<List<ApiNote>>>

    @GET("notes/{id}")
    suspend fun getNoteById(@Path("id") id: String): Response<ApiResponse<ApiNote>>

    @POST("notes")
    suspend fun createNote(@Body note: ApiNote): Response<ApiResponse<ApiNote>>

    @PUT("notes/{id}")
    suspend fun updateNote(
        @Path("id") id: String,
        @Body note: ApiNote
    ): Response<ApiResponse<ApiNote>>

    @DELETE("notes/{id}")
    suspend fun deleteNote(@Path("id") id: String): Response<ApiResponse<Unit>>
}