package com.example.data.dao

import androidx.room.*
import com.example.data.database.BookingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE customerPhone = :customerPhone ORDER BY id DESC")
    fun getBookingsForCustomerFlow(customerPhone: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE workerPhone = :workerPhone ORDER BY id DESC")
    fun getBookingsForWorkerFlow(workerPhone: String): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    suspend fun updateBookingStatus(bookingId: Int, status: String)

    @Delete
    suspend fun deleteBooking(booking: BookingEntity)
}
