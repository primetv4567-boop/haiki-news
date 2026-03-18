package com.tv.haiti.ui

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tv.domain.main.domain.VideoUseCase
import com.tv.haiti.R
import com.tv.network.models.Item
import com.tv.network.models.JsonMain
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val videoUseCase: VideoUseCase,
    @ApplicationContext val applicationContext: Context,
) : ViewModel() {
    private val errorHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable)
        _onError.value = applicationContext.getString(R.string.common_error)
    }
    private val _onError = MutableLiveData<String>()
    val onError: LiveData<String> get() = _onError

    private val _mainDataMutableLiveData = MutableLiveData<ArrayList<Item>>()
    val mainDataLiveData: LiveData<ArrayList<Item>> get() = _mainDataMutableLiveData

    fun getMainData() {
        viewModelScope.launch(errorHandler) {
            videoUseCase.getMainData()
                .onSuccess { jsonMain ->
                    _mainDataMutableLiveData.value = ArrayList(jsonMain)
                }
                .onFailure {
                    Timber.e(it)
                    _onError.value = it.message
                }
        }
    }
}
