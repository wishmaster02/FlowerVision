package com.example.flowervision.presentation.profile

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowervision.domain.profile.Favorite
import com.example.flowervision.domain.interfaces.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: FavoriteRepository
) : ViewModel(), DefaultLifecycleObserver {

    fun provideFavoriteStream() : LiveData<List<Favorite>> {
        return repository.getAll()
    }

    fun removeFavorite(favorite: Favorite, onSuccessListener: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (repository.delete(favorite.flowerId!!)) {
                onSuccessListener.invoke(true)
            } else {
                onSuccessListener.invoke(false)
            }
        }
    }
}