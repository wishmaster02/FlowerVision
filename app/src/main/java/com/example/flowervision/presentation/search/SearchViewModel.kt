package com.example.flowervision.presentation.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.interfaces.FlowerRepository
import com.example.flowervision.domain.util.Validator.validateSearchInputValue
import com.example.flowervision.presentation.util.Filter
import com.example.flowervision.presentation.util.PagerArgs
import com.example.flowervision.presentation.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class SearchViewModel @Inject constructor (
    private val repository: FlowerRepository
) : ViewModel() {

    private var _page = Random.nextInt(1,75)
    private val _data = MutableLiveData<List<Flower>>()
    val data: LiveData<List<Flower>> get() = _data
    private val _state = MutableLiveData<UiState>(UiState.Loading)
    val state: LiveData<UiState> get() = _state
    private val _selectedFilters = MutableLiveData<List<Int>>(emptyList())
    val selectedFilters: LiveData<List<Int>> get() = _selectedFilters
    private val _suppressCheckedStateChangedListener = MutableLiveData(false)
    val suppressCheckedStateChangedListener: LiveData<Boolean> get() = _suppressCheckedStateChangedListener
    private val _pagerArgs = MutableStateFlow(PagerArgs(initialPage = _page))
    val pagerArgs get() = _pagerArgs.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val items: Flow<PagingData<Flower>> = pagerArgs.flatMapLatest { value ->
        repository.getFlowerPagingSource(filter = value.filter, initialPage = value.initialPage)
    }.cachedIn(viewModelScope)

    fun setFilter(filter: Filter){
        if(filter.query.isNullOrEmpty() && filter.isEdible == null && filter.isIndoor == null && filter.isPoisonous == null){
            _page = Random.nextInt(1, 75)
            _pagerArgs.value = pagerArgs.value.copy(filter = filter, initialPage = _page)
        } else {
            _pagerArgs.value = pagerArgs.value.copy(filter = filter, initialPage = 1)
        }
    }

    fun setSelectedFilters(chipIds: List<Int>){
        _selectedFilters.postValue(chipIds)
    }

    fun setSuppressCheckedStateChangedListener(value: Boolean){
        _suppressCheckedStateChangedListener.value = value
    }

    fun validateInput(input: String?): Boolean {
        return validateSearchInputValue(input)
    }
}
