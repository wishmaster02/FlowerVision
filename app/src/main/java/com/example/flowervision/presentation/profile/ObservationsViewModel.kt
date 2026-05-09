package com.example.flowervision.presentation.profile

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowervision.domain.profile.Observation
import com.example.flowervision.domain.interfaces.ObservationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ObservationsViewModel @Inject constructor(
    private val repository: ObservationRepository
) : ViewModel(), DefaultLifecycleObserver {

    fun provideObservationsStream(): LiveData<List<Observation>> {
        return repository.getAll()
    }

    fun removeObservation(observation: Observation, onSuccessListener: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (repository.delete(observation.id!!)) {
                onSuccessListener.invoke(true)
            } else {
                onSuccessListener.invoke(false)
            }
        }
    }
}