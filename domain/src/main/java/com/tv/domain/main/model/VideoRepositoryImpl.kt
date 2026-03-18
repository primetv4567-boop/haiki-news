package com.tv.domain.main.model

import com.tv.network.api.API
import com.tv.network.models.JsonMain
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class VideoRepositoryImpl @Inject constructor(
    private val api: API,
    private val dispatcher: CoroutineDispatcher,
): VideoRepository {
    override suspend fun getMainData(): Result<JsonMain> {
        val response =  api.getJsonData()
        val responseBody = response.body()
        return if (response.isSuccessful && responseBody != null){
            Result.success(response.body()!!)
        }else{
            Result.failure(IllegalStateException("There is some error, please try again later!"))
        }
    }
}