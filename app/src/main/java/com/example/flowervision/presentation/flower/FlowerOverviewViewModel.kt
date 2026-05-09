package com.example.flowervision.presentation.flower

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anychart.AnyChart
import com.anychart.chart.common.dataentry.DataEntry
import com.anychart.chart.common.dataentry.ValueDataEntry
import com.anychart.charts.Cartesian
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.FlowerSpecie
import com.example.flowervision.domain.interfaces.AuthService
import com.example.flowervision.domain.interfaces.ComparisonRepository
import com.example.flowervision.domain.interfaces.FavoriteRepository
import com.example.flowervision.domain.interfaces.FlowerRepository
import com.example.flowervision.domain.util.Query
import com.example.flowervision.presentation.util.UiState
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.ListenerRegistration
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlowerOverviewViewModel @Inject constructor(
    private val auth: AuthService,
    private val flowerRepository: FlowerRepository,
    private val favoriteRepository: FavoriteRepository,
    private val comparisonRepository: ComparisonRepository,
) : ViewModel() {

    private val _flowerData = MutableLiveData<FlowerSpecie>()
    val flowerData: LiveData<FlowerSpecie> get() = _flowerData
    private val _state = MutableLiveData<UiState>(UiState.Loading)
    val state: LiveData<UiState> get() = _state
    private val _isFavorite = MutableLiveData(false)
    val favorite: LiveData<Boolean> get() = _isFavorite
    private val _isIncognitoModeEnabled = MutableLiveData<Boolean>()
    val isIncognitoModeEnabled: LiveData<Boolean> get() = _isIncognitoModeEnabled
    private var _listenerRegistration: ListenerRegistration? = null

    init {
        viewModelScope.launch {
            _isIncognitoModeEnabled.value = auth.userIsAnonymous()
        }
    }

    fun setListener(id: Int) {
        viewModelScope.launch {
            val reference = favoriteRepository.getReference() as CollectionReference
            _listenerRegistration = reference
                .document(id.toString())
                .addSnapshotListener { snapshot, error ->
                    error?.let { error ->
                        Log.e(TAG, error.toString())
                        return@addSnapshotListener
                    }
                    snapshot?.let { snapshot ->
                        if (snapshot.exists()) {
                            _isFavorite.postValue(true)
                        } else {
                            _isFavorite.postValue(false)
                        }
                    }
                }
        }
    }

    fun removeListener() {
        viewModelScope.launch {
            _listenerRegistration?.remove()
            _listenerRegistration = null
        }
    }

    fun addFlowerToComparisonList(flower: FlowerSpecie, image: ByteArray, onResultListener: (String) -> Unit) {
        viewModelScope.launch {
            if(comparisonRepository.add(flower, image)) {
                onResultListener.invoke("Successfully added to comparison list.")
            } else {
                onResultListener.invoke("Failed to add to comparison list.")
            }
        }
    }

    fun createVerticalColumnDiagram(
        data: List<Pair<String, Int>>,
        title: String? = null,
        result: (Cartesian) -> Unit
    ) {
        viewModelScope.launch {
            val list: MutableList<DataEntry> = ArrayList()
            val columnChart = AnyChart.vertical()
            columnChart.title(title)
            data.forEach {
                list.add(ValueDataEntry(it.first, it.second))
            }
            columnChart.data(list)
            result.invoke(columnChart)
        }
    }

    fun loadContent(id: Int, slug: String) {
        viewModelScope.launch {
            val result = flowerRepository.getFlowerSpecie(id, slug)
            when (result) {
                is Query.Success -> {
                    val flower = result.data as FlowerSpecie
                    _flowerData.postValue(flower)
                    _state.postValue(UiState.Success)
                }
                is Query.Failed -> {
                    _state.postValue(UiState.Error)
                    Log.e(TAG, result.error ?: "An unexpected error has occurred.")
                }
            }
        }
    }

    fun addFavorite(flower: Flower, image: ByteArray, onSuccessListener: ((Boolean) -> Unit)? = null){
        viewModelScope.launch {
            if (favoriteRepository.create(flower, image)) {
                onSuccessListener?.invoke(true)
            } else {
                onSuccessListener?.invoke(false)
            }
        }
    }

    fun removeFavorite(flower: Flower, onSuccessListener: ((Boolean) -> Unit)? = null){
        viewModelScope.launch {
            if(favoriteRepository.delete(flower.id)){
                onSuccessListener?.invoke(true)
            } else {
                onSuccessListener?.invoke(false)
            }
        }
    }

    private companion object {
        const val TAG = "FlowerOverviewViewModel"
    }
}