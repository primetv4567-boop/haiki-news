package com.tv.domain.main.model

import com.tv.network.models.JsonMain

interface VideoRepository {
    suspend fun getMainData(): Result<JsonMain>
}