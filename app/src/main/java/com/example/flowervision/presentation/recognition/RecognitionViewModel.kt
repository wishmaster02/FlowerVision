package com.example.flowervision.presentation.recognition

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ThumbnailUtils
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import com.example.flowervision.R
import com.example.flowervision.domain.location.CurrentLocation
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.PredictedFlower
import com.example.flowervision.domain.interfaces.AuthService
import com.example.flowervision.domain.interfaces.FlowerRepository
import com.example.flowervision.domain.interfaces.LocationService
import com.example.flowervision.domain.interfaces.ObservationRepository
import com.example.flowervision.domain.util.Converter.toByteBuffer
import com.example.flowervision.domain.util.Query
import com.example.flowervision.ml.Model
import com.example.flowervision.presentation.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.tensorflow.lite.DataType
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.File
import javax.inject.Inject
import kotlin.math.min

@HiltViewModel
class RecognitionViewModel @Inject constructor(
    private val auth: AuthService,
    private val locationService: LocationService,
    private val flowerRepository: FlowerRepository,
    private val observationRepository: ObservationRepository,
    private val context: Application
) : ViewModel() {

    private val _data = MutableLiveData<List<Flower>>()
    val data: LiveData<List<Flower>> get() = _data
    private val _data1 = MutableLiveData<List<PredictedFlower>>()
    val plantNetData: LiveData<List<PredictedFlower>> get() = _data1
    private val _state = MutableLiveData<UiState>(UiState.Loading)
    val state: LiveData<UiState> get() = _state
    private var _isIcEnabled: Boolean? = null
    val isIncognitoModeEnabled get() = _isIcEnabled!!
    private val _locationData = MutableLiveData<CurrentLocation>()
    val locationData: LiveData<CurrentLocation> get() = _locationData
    private val _isGpsEnabled = MutableLiveData<Boolean>()
    val isGpsEnabled: LiveData<Boolean> get() = _isGpsEnabled
    private val _usePreciseMode = MutableLiveData(false)
    val usePreciseMode: LiveData<Boolean> get() = _usePreciseMode
    private val _prediction = MutableLiveData(Pair("...",0))
    val prediction: LiveData<Pair<String, Int>> get() = _prediction

    init {
        viewModelScope.launch {
            launch { setupRecognitionMode() }
            launch { initAuthState() }
            launch { initLocation() }
        }
    }

    private suspend fun initAuthState() {
        _isIcEnabled = auth.userIsAnonymous()
    }

    private fun setupRecognitionMode() {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        _usePreciseMode.value = preferences.getBoolean("precise_mode", false)
    }

    private fun initLocation() {
        getGpsAvailability { value ->
            _isGpsEnabled.postValue(value)
        }
        getLocationInformation { location, lat, long ->
            _locationData.postValue(CurrentLocation(lat = lat, long = long, name = location))
        }
    }

    fun saveObservation(imageUri: String, plant: PredictedFlower, location: CurrentLocation?, onSuccessListener: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                if (observationRepository.create(plant, location, imageUri)) {
                    onSuccessListener.invoke(true)
                } else {
                    onSuccessListener.invoke(false)
                }
            } catch (ex: Exception) {
                Log.e(TAG, ex.toString())
                onSuccessListener.invoke(false)
            }
        }
    }

    private fun getGpsAvailability(onResultListener: (Boolean) -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO){
                val result = runCatching {
                    locationService.isLocationEnabled()
                }
                onResultListener.invoke(result.getOrDefault(false))
            }
        }
    }

    private fun getLocationInformation(onResultListener: (String, Double?, Double?) -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO){
                val location = runCatching {
                    locationService.getCurrentLocation()
                }
                val locationStr = runCatching {
                    locationService.getLocationCommonName(location.getOrNull())
                }
                onResultListener(
                    locationStr.getOrDefault("-"),
                    location.getOrNull()?.latitude,
                    location.getOrNull()?.longitude
                )
            }
        }
    }

    fun recognize(fileUri: String) {
        viewModelScope.launch {
            if (usePreciseMode.value == true) {
                recognizeFlower(fileUri)
            } else {
                val result = recognizeFlowerLocally(fileUri)
                _prediction.value = result
                loadFlowers(result.first)
            }
        }
    }

    private suspend fun recognizeFlowerLocally(imageUri: String): Pair<String, Int> {
        return viewModelScope.async {
            withContext(Dispatchers.IO){
                val input = preprocessImage(imageUri)
                val model = Model.newInstance(context)
                val inputFeature0 = TensorBuffer.createFixedSize(
                    intArrayOf(1, 224, 224, 3), DataType.FLOAT32
                )
                inputFeature0.loadBuffer(input.toByteBuffer())

                val outputs = model.process(inputFeature0)
                val result = outputs.outputFeature0AsTensorBuffer.floatArray

                model.close()

                val max = result.max()
                val pos = result.indexOfFirst { it == max }

                val label = context.resources
                    .openRawResource(R.raw.labels)
                    .bufferedReader().useLines {
                        it.elementAt(pos)
                    }

                Pair(label, (max * 100).toInt())
            }
        }.await()
    }

    private fun preprocessImage(imageUri: String): Bitmap {
        val bitmap = BitmapFactory.decodeFile(imageUri)
        val dimen = min(bitmap.height, bitmap.width)
        val croppedImg = ThumbnailUtils.extractThumbnail(bitmap, dimen, dimen)
        return Bitmap.createScaledBitmap(croppedImg, 224, 224, true)
    }

    private fun recognizeFlower(imageUri: String) {
        viewModelScope.launch {
            val result = flowerRepository.getFlowers(File(imageUri))
            when (result) {
                is Query.Success -> {
                    val result = result.data as List<PredictedFlower>
                    _prediction.value = Pair(
                        result[0].commonName,
                        result[0].probabilityScore
                    )
                    _data1.value = result
                    _state.value = UiState.Success
                }
                is Query.Failed -> {
                    _state.value = UiState.Error
                    Log.e(TAG, result.error.toString())
                }
            }
        }
    }

    private fun loadFlowers(query: String) {
        viewModelScope.launch {
            val result = flowerRepository.getFlowers(name = query)
            when (result) {
                is Query.Success -> {
                    val data = result.data as List<Flower>
                    val filteredData = data.filter {
                        it.id < 3001 && !it.defaultPicture.isNullOrEmpty()
                    }
                    _data.postValue(filteredData)
                    _state.value = UiState.Success
                }
                is Query.Failed -> {
                    _state.value = UiState.Error
                    Log.e(TAG, result.error.toString())
                }
            }
        }
    }

    private companion object {
        const val TAG = "RecognitionViewModel"
    }
}