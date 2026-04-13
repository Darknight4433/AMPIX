package com.example.ampix.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ampix.data.MagnetometerRepository
import com.example.ampix.data.SettingsRepository
import com.example.ampix.data.db.AppDatabase
import com.example.ampix.ui.dashboard.DashboardViewModel
import com.example.ampix.ui.history.HistoryViewModel
import com.example.ampix.ui.settings.SettingsViewModel

class ViewModelFactory(
    private val repository: MagnetometerRepository,
    private val settings: SettingsRepository,
    private val database: AppDatabase,
    private val alertManager: AlertManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(repository, settings, database, alertManager) as T
            }
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> {
                HistoryViewModel(database) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(settings) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
