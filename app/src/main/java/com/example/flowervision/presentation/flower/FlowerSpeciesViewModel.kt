package com.example.flowervision.presentation.flower

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.interfaces.FlowerRepository
import com.example.flowervision.domain.util.Query
import com.example.flowervision.presentation.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlowerSpeciesViewModel @Inject constructor (
    private val flowerRepository: FlowerRepository
) : ViewModel() {

    private val _data = MutableLiveData<List<Flower>>()
    val data: LiveData<List<Flower>> get() = _data
    private val _state = MutableLiveData<UiState>(UiState.Loading)
    val state: LiveData<UiState> get() = _state

    fun loadSpecies(id: Int, genus: String) {
        viewModelScope.launch {
            val result = flowerRepository.getFlowersByGenus(genus)
            when (result) {
                is Query.Success -> {
                    val data = result.data as List<Flower>
                    val filteredData = data.filter {
                        it.id != id && it.id < 3001 && !it.defaultPicture.isNullOrEmpty()
                    }
                    _data.postValue(filteredData)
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
        const val TAG = "FlowerSpeciesViewModel"
    }
}