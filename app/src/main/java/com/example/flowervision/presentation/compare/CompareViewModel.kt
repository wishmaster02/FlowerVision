package com.example.flowervision.presentation.compare

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowervision.domain.comparison.ComparisonItem
import com.example.flowervision.domain.interfaces.ComparisonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompareViewModel @Inject constructor(
    private val repository: ComparisonRepository
) : ViewModel(), DefaultLifecycleObserver {

    fun provideCompareItemsStream(): LiveData<List<ComparisonItem>> {
        return repository.getAll()
    }

    fun removeItem(item: ComparisonItem, onResultListener: (Boolean) -> Unit) {
        viewModelScope.launch {
            if(!repository.remove(item)){
                onResultListener.invoke(false)
            } else {
                onResultListener.invoke(true)
            }
        }
    }
}