package com.example.travelmoments.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TravelMomentDao {
    @Query("SELECT * FROM travel_moments ORDER BY date DESC")
    fun getAllMoments(): Flow<List<TravelMoment>>
    
    @Query("SELECT * FROM travel_moments WHERE id = :id")
    suspend fun getMomentById(id: Long): TravelMoment?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoment(moment: TravelMoment): Long
    
    @Update
    suspend fun updateMoment(moment: TravelMoment)
    
    @Delete
    suspend fun deleteMoment(moment: TravelMoment)
}
