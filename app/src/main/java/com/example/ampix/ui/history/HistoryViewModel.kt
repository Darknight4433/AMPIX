package com.example.ampix.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampix.data.db.AppDatabase
import com.example.ampix.data.db.SpikeEvent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(private val database: AppDatabase) : ViewModel() {

    val spikeEvents: StateFlow<List<SpikeEvent>> = database.spikeEventDao()
        .getAllSpikes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearAll() {
        viewModelScope.launch {
            database.spikeEventDao().deleteAll()
        }
    }

    fun deleteSpike(spike: SpikeEvent) {
        viewModelScope.launch {
            database.spikeEventDao().deleteSpike(spike)
        }
    }
}
