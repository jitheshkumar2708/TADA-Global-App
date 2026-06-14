package com.example.tadaapp.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tadaapp.domain.model.AqiData
import com.example.tadaapp.domain.model.Booking
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.model.PriceInfo
import com.example.tadaapp.domain.repository.AddressRepository
import com.example.tadaapp.domain.usecase.CalculatePriceUseCase
import com.example.tadaapp.domain.usecase.CreateBookingUseCase
import com.example.tadaapp.domain.usecase.GetAqiForLocationUseCase
import com.example.tadaapp.domain.usecase.GetBookingHistoryUseCase
import com.example.tadaapp.presentation.base.Store
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookingState(
    val pickupLat: String = "37.7749",
    val pickupLng: String = "-122.4194",
    val pickupAddress: String = "Loading...",
    val dropoffLat: String = "37.3382",
    val dropoffLng: String = "-121.8863",
    val priceInfo: PriceInfo? = null,
    val aqiData: AqiData? = null,
    val isLoading: Boolean = false,
    val isAqiLoading: Boolean = false,
    val bookingResult: Booking? = null,
    val bookingHistory: List<Booking> = emptyList(),
    val error: String? = null
)

sealed class BookingAction {
    data class MapMoved(val lat: Double, val lng: Double) : BookingAction()
    data class DropoffLatChanged(val lat: String) : BookingAction()
    data class DropoffLngChanged(val lng: String) : BookingAction()
    object CreateBooking : BookingAction()
    object LoadHistory : BookingAction()
}

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val calculatePriceUseCase: CalculatePriceUseCase,
    private val createBookingUseCase: CreateBookingUseCase,
    private val getAqiForLocationUseCase: GetAqiForLocationUseCase,
    private val getBookingHistoryUseCase: GetBookingHistoryUseCase,
    private val addressRepository: AddressRepository
) : ViewModel(), Store<BookingState, BookingAction> {

    private val _state = MutableStateFlow(BookingState())
    override val state: StateFlow<BookingState> = _state.asStateFlow()

    private var aqiFetchJob: Job? = null
    private var geocodeJob: Job? = null

    init {
        observeBookingHistory()
        dispatch(BookingAction.MapMoved(37.7749, -122.4194))
    }

    override fun dispatch(action: BookingAction) {
        when (action) {
            is BookingAction.MapMoved -> handleMapMoved(action.lat, action.lng)
            is BookingAction.DropoffLatChanged -> handleDropoffLatChanged(action.lat)
            is BookingAction.DropoffLngChanged -> handleDropoffLngChanged(action.lng)
            is BookingAction.CreateBooking -> handleCreateBooking()
            is BookingAction.LoadHistory -> observeBookingHistory()
        }
    }

    private fun handleMapMoved(lat: Double, lng: Double) {
        _state.update { it.copy(pickupLat = lat.toString(), pickupLng = lng.toString()) }
        calculatePrice()
        
        // Debounce AQI and Geocoding
        aqiFetchJob?.cancel()
        geocodeJob?.cancel()
        
        aqiFetchJob = viewModelScope.launch {
            delay(500)
            fetchAqi(lat, lng)
        }
        
        geocodeJob = viewModelScope.launch {
            delay(800)
            fetchAddress(lat, lng)
        }
    }

    private fun handleDropoffLatChanged(lat: String) {
        _state.update { it.copy(dropoffLat = lat) }
        calculatePrice()
    }

    private fun handleDropoffLngChanged(lng: String) {
        _state.update { it.copy(dropoffLng = lng) }
        calculatePrice()
    }

    private fun fetchAqi(lat: Double, lng: Double) {
        viewModelScope.launch {
            _state.update { it.copy(isAqiLoading = true) }
            val result = getAqiForLocationUseCase(Location(lat, lng))
            result.onSuccess { aqi ->
                _state.update { it.copy(aqiData = aqi, isAqiLoading = false) }
            }.onFailure {
                _state.update { it.copy(isAqiLoading = false) }
            }
        }
    }

    private fun fetchAddress(lat: Double, lng: Double) {
        viewModelScope.launch {
            val result = addressRepository.getAddressFromLocation(Location(lat, lng))
            result.onSuccess { address ->
                _state.update { it.copy(pickupAddress = address) }
            }
        }
    }

    private fun calculatePrice() {
        val s = _state.value
        val pLat = s.pickupLat.toDoubleOrNull()
        val pLng = s.pickupLng.toDoubleOrNull()
        val dLat = s.dropoffLat.toDoubleOrNull()
        val dLng = s.dropoffLng.toDoubleOrNull()

        if (pLat != null && pLng != null && dLat != null && dLng != null) {
            val price = calculatePriceUseCase(Location(pLat, pLng), Location(dLat, dLng))
            _state.update { it.copy(priceInfo = price) }
        } else {
            _state.update { it.copy(priceInfo = null) }
        }
    }

    private fun handleCreateBooking() {
        val s = _state.value
        val price = s.priceInfo ?: return
        val pLat = s.pickupLat.toDoubleOrNull() ?: return
        val pLng = s.pickupLng.toDoubleOrNull() ?: return
        val dLat = s.dropoffLat.toDoubleOrNull() ?: return
        val dLng = s.dropoffLng.toDoubleOrNull() ?: return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = createBookingUseCase(
                pickupLocation = Location(pLat, pLng),
                dropoffLocation = Location(dLat, dLng),
                price = price
            )
            result.onSuccess { booking ->
                _state.update { it.copy(isLoading = false, bookingResult = booking) }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "Booking failed") }
            }
        }
    }

    private fun observeBookingHistory() {
        viewModelScope.launch {
            getBookingHistoryUseCase().collect { result ->
                result.onSuccess { history ->
                    _state.update { it.copy(bookingHistory = history) }
                }
            }
        }
    }
}