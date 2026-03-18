package com.tv.domain.main.domain

import com.tv.domain.main.model.VideoRepository
import com.tv.network.models.JsonMain
import javax.inject.Inject

class VideoUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    suspend fun getMainData(): Result<JsonMain> {
        return videoRepository.getMainData()
    }
}