package com.example.betpilot.manage

import com.google.gson.annotations.SerializedName

data class Pagination(
    @SerializedName("totalElements")
    val totalElements: Int,

    @SerializedName("totalPages")
    val totalPages: Int,

    @SerializedName("currentPage")
    val currentPage: Int,

    @SerializedName("limit")
    val limit: Int
)