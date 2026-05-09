package com.example.flowervision.presentation.flower

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowervision.domain.FlowerSpecieCareGuide
import com.example.flowervision.domain.interfaces.FlowerRepository
import com.example.flowervision.domain.util.Query
import com.example.flowervision.presentation.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlowerCareViewModel @Inject constructor (
    private val flowerRepository: FlowerRepository
) : ViewModel() {

    private val _data = MutableLiveData<FlowerSpecieCareGuide>()
    val data: LiveData<FlowerSpecieCareGuide> get() = _data
    private val _state = MutableLiveData<UiState>(UiState.Loading)
    val state: LiveData<UiState> get() = _state

    fun loadCareGuide(flowerId: Int) {
        viewModelScope.launch {
            val result = flowerRepository.getFlowerSpecieCareGuide(flowerId)
            when (result) {
                is Query.Success -> {
                    _data.postValue(result.data as FlowerSpecieCareGuide)
                    _state.postValue(UiState.Success)
                }
                is Query.Failed -> {
                    _state.postValue(UiState.Error)
                    Log.e(TAG, result.error ?: "An unknown error has occurred.")
                }
            }
        }
    }

    private companion object {
        const val TAG = "FlowerCareViewModel"
    }
}