package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HardwareTemperatureRepository
import com.example.data.TemperatureReadingState
import com.example.data.TemperatureRepository
import com.example.data.TemperatureSensorSource
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class TemperatureViewModel(
    repository: TemperatureRepository
) : ViewModel() {

    val readingState: StateFlow<TemperatureReadingState> = repository
        .observeTemperature()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
            initialValue = TemperatureReadingState.WaitingForData(TemperatureSensorSource.AMBIENT)
        )

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TemperatureViewModel(
                        repository = HardwareTemperatureRepository(context.applicationContext)
                    ) as T
                }
            }
    }
}
