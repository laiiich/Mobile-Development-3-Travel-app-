package com.example.travelmoments.data

import kotlinx.coroutines.flow.Flow

class MomentsRepository(private val dao: TravelMomentDao) {
    
    val allMoments: Flow<List<TravelMoment>> = dao.getAllMoments()
    
    suspend fun getMomentById(id: Long): TravelMoment? {
        return dao.getMomentById(id)
    }
    
    suspend fun insertMoment(moment: TravelMoment): Long {
        return dao.insertMoment(moment)
    }
    
    suspend fun updateMoment(moment: TravelMoment) {
        dao.updateMoment(moment)
    }
    
    suspend fun deleteMoment(moment: TravelMoment) {
        dao.deleteMoment(moment)
    }
}
