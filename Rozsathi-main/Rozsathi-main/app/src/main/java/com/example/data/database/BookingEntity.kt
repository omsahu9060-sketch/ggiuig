package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerPhone: String,
    val customerName: String,
    val workerPhone: String,
    val workerName: String,
    val workerCategory: String,
    val problemDescription: String,
    val problemPhotoPath: String = "",
    val bookingAddress: String,
    val bookingDate: String,
    val bookingTime: String,
    val status: String = "PENDING", // "PENDING", "ASSIGNED", "COMPLETED"
    val timestamp: Long = System.currentTimeMillis()
)
