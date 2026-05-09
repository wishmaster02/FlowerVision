package com.example.flowervision.presentation.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.interfaces.FlowerRepository
import com.example.flowervision.presentation.util.Filter
import com.example.flowervision.presentation.util.PagerArgs
import com.example.flowervision.presentation.util.SortType
import com.example.flowervision.presentation.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

@HiltViewModel
class SearchResultViewModel @Inject constructor (
    private val repository: FlowerRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val args = SearchResultFragmentArgs.fromSavedStateHandle(savedStateHandle)
    private val _data = MutableLiveData<MutableList<Flower>>()
    val data: LiveData<MutableList<Flower>> get() = _data
    private val _sortType = MutableLiveData(SortType.NONE)
    val sortType: LiveData<SortType> get() = _sortType
    private val _selectedFilters = MutableLiveData<List<Int>>(emptyList())
    val selectedFilters: LiveData<List<Int>> get() = _selectedFilters
    private val _state = MutableLiveData<UiState>(UiState.Loading)
    val state: LiveData<UiState> get() = _state
    private val _suppressCheckedStateChangedListener = MutableLiveData(false)
    val suppressCheckedStateChangedListener: LiveData<Boolean> get() = _suppressCheckedStateChangedListener
    private val _paginationArgs = MutableStateFlow(PagerArgs(query = args.query))
    val paginationArgs = _paginationArgs.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val items = paginationArgs.flatMapLatest { value ->
        repository.getFlowerPagingSource(
            filter = value.filter,
            query = value.query,
            order = value.order
        )
    }.cachedIn(viewModelScope)

    fun setFilter(filter: Filter) {
        _paginationArgs.value = paginationArgs.value.copy(filter = filter)
    }

    fun setOrder(type: SortType) {
        _sortType.postValue(type)
        when (type) {
            SortType.NONE -> _paginationArgs.value = paginationArgs.value.copy(order = null)
            SortType.COMMON_NAME -> _paginationArgs.value = paginationArgs.value.copy(order = "asc")
        }
    }

    fun setSelectedFilterIds(chipIds: List<Int>) {
        _selectedFilters.postValue(chipIds)
    }

    fun setSuppressCheckedStateChangedListener(value: Boolean) {
        _suppressCheckedStateChangedListener.value = value
    }
}