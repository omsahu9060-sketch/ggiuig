package com.example.data.repository

import com.example.data.dao.BookingDao
import com.example.data.dao.UserDao
import com.example.data.database.BookingEntity
import com.example.data.database.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class RozsathiRepository(
    private val userDao: UserDao,
    private val bookingDao: BookingDao
) {
    fun getUserFlow(phone: String): Flow<UserEntity?> = userDao.getUserFlow(phone)

    suspend fun getUserByPhone(phone: String): UserEntity? = userDao.getUserByPhone(phone)

    fun getAllWorkersFlow(): Flow<List<UserEntity>> = userDao.getAllWorkersFlow()

    fun getWorkersByCategoryFlow(category: String): Flow<List<UserEntity>> = 
        userDao.getWorkersByCategoryFlow(category)

    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)

    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)

    suspend fun updateWorkerAvailability(phone: String, isOnline: Boolean) = 
        userDao.updateWorkerAvailability(phone, isOnline)

    fun getBookingsForCustomer(phone: String): Flow<List<BookingEntity>> = 
        bookingDao.getBookingsForCustomerFlow(phone)

    fun getBookingsForWorker(phone: String): Flow<List<BookingEntity>> = 
        bookingDao.getBookingsForWorkerFlow(phone)

    suspend fun insertBooking(booking: BookingEntity) = bookingDao.insertBooking(booking)

    suspend fun updateBookingStatus(bookingId: Int, status: String) = 
        bookingDao.updateBookingStatus(bookingId, status)

    suspend fun deleteBooking(booking: BookingEntity) = bookingDao.deleteBooking(booking)

    suspend fun preseedWorkersIfEmpty() {
        val workers = userDao.getAllWorkersFlow().first()
        if (workers.isEmpty()) {
            val seedWorkers = listOf(
                UserEntity(
                    phone = "9876543210",
                    name = "Maniram Yadav (मनिराम यादव)",
                    role = "WORKER",
                    villageAddress = "Pipariya (पिपिरिया)",
                    avatarResName = "avatar_rajmistri",
                    category = "Rajmistri",
                    experienceYears = 12,
                    description = "Construction, plastering, tile work, and concrete building. (घर बनाने, पलस्तर, टाइल्स और ढलाई का पक्का काम।)",
                    isOnline = true
                ),
                UserEntity(
                    phone = "9876543211",
                    name = "Vinod Patel (विनोद पटेल)",
                    role = "WORKER",
                    villageAddress = "Ganiyari (गनियरी)",
                    avatarResName = "avatar_electrician",
                    category = "Electrician",
                    experienceYears = 5,
                    description = "House wiring, fan/cooler repair, switches, and starter board connection. (घर की वायरिंग, पंखा-कूलर सुधारना और बोर्ड कनेक्शन।)",
                    isOnline = true
                ),
                UserEntity(
                    phone = "9876543212",
                    name = "Satish Verma (सतीश वर्मा)",
                    role = "WORKER",
                    villageAddress = "Birkona (बिरकोना)",
                    avatarResName = "avatar_plumber",
                    category = "Plumber",
                    experienceYears = 6,
                    description = "Tap installation, tank leakage, pipe fitting, and bathroom repairs. (नल फिटिंग, टंकी रिसाव, पाइप बदलना और शौचालय मरम्मत।)",
                    isOnline = true
                ),
                UserEntity(
                    phone = "9876543213",
                    name = "Lalit Dewangan (ललित देवांगन)",
                    role = "WORKER",
                    villageAddress = "Sendri (सेंदरी)",
                    avatarResName = "avatar_tractor",
                    category = "Tractor Mechanic",
                    experienceYears = 8,
                    description = "Tractor repair, tiller setting, engine troubleshooting, and hydraulic solutions. (ट्रैक्टर रिपेयर, कल्टीवेटर और कल्टी-मशीनों की मरम्मत।)",
                    isOnline = true
                ),
                UserEntity(
                    phone = "9876543214",
                    name = "Sukhdev Sahu (सुखदेव साहू)",
                    role = "WORKER",
                    villageAddress = "Koni (कोनी)",
                    avatarResName = "avatar_pump",
                    category = "Pump Repair",
                    experienceYears = 7,
                    description = "Submersible motor repair, borewell pumps, and line starter fixes. (ट्यूबवेल मोटर सुधार, बोरवेल पंप और समरसेबल स्टार्टर का काम।)",
                    isOnline = true
                ),
                UserEntity(
                    phone = "9876543215",
                    name = "Ramesh Sahu (रमेश साहू)",
                    role = "WORKER",
                    villageAddress = "Rampur (रामपुर)",
                    avatarResName = "avatar_tv",
                    category = "TV/Mobile Repair",
                    experienceYears = 4,
                    description = "Dish antenna setting, mobile screen change, charging board fixes, and Android issues. (डिश छतरी सेट करना, मोबाइल चार्जिंग-फोल्डर बदलना।)",
                    isOnline = true
                ),
                UserEntity(
                    phone = "9876543216",
                    name = "Bharat Lohar (भरत लोहार)",
                    role = "WORKER",
                    villageAddress = "Bodri (बोदरी)",
                    avatarResName = "avatar_welder",
                    category = "Welder/Lohar",
                    experienceYears = 15,
                    description = "Iron gate fabrication, window grills welding, farm equipment repair. (लोहे का दरवाजा-खिड़की, कुदाल, हँसिया और वेल्डिंग का काम।)",
                    isOnline = true
                ),
                UserEntity(
                    phone = "9876543217",
                    name = "Mohan Lal (मोहन लाल)",
                    role = "WORKER",
                    villageAddress = "Sakri (सकरी)",
                    avatarResName = "avatar_carpenter",
                    category = "Carpenter/Painter",
                    experienceYears = 9,
                    description = "Wooden doors, chairs, tables, and wooden agricultural equipment. Color painting. (लकड़ी का दरवाज़ा, चौखट, कुर्सी-मेज़ और दीवार पेंटिंग का काम।)",
                    isOnline = true
                )
            )
            for (worker in seedWorkers) {
                userDao.insertUser(worker)
            }
        }
    }
}
