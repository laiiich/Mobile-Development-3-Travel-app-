package com.example.travelmoments.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "travel_moments")
data class TravelMoment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val photoPath: String,
    val placeName: String,
    val description: String,
    val date: Long // Timestamp in milliseconds
)
