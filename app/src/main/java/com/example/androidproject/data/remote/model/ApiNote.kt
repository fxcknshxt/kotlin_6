package com.example.androidproject.data.remote.model

import com.example.androidproject.domain.Importance
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ApiNote(
    @Json(name = "id") val id: String? = null,
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String,
    @Json(name = "color") val color: Int = android.graphics.Color.WHITE,
    @Json(name = "importance") val importance: Importance = Importance.NORMAL,
    @Json(name = "tags") val tags: List<String> = emptyList(),
    @Json(name = "is_pinned") val isPinned: Boolean = false,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class ApiResponse<T>(
    @Json(name = "data") val data: T? = null,
    @Json(name = "error") val error: String? = null,
    @Json(name = "message") val message: String? = null
)