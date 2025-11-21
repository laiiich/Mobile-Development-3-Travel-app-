package com.example.travelmoments.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelmoments.data.AppDatabase
import com.example.travelmoments.data.MomentsRepository
import com.example.travelmoments.data.TravelMoment
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MomentsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: MomentsRepository
    
    val moments: StateFlow<List<TravelMoment>>
    
    init {
        val dao = AppDatabase.getDatabase(application).travelMomentDao()
        repository = MomentsRepository(dao)
        moments = repository.allMoments.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }
    
    fun insertMoment(moment: TravelMoment) {
        viewModelScope.launch {
            repository.insertMoment(moment)
        }
    }
    
    fun updateMoment(moment: TravelMoment) {
        viewModelScope.launch {
            repository.updateMoment(moment)
        }
    }
    
    suspend fun getMomentById(id: Long): TravelMoment? {
        return repository.getMomentById(id)
    }
    
    fun deleteMoment(moment: TravelMoment) {
        viewModelScope.launch {
            repository.deleteMoment(moment)
        }
    }
}
