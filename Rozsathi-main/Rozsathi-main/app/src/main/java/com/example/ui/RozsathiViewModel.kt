package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.BookingEntity
import com.example.data.database.UserEntity
import com.example.data.repository.RozsathiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Splash : Screen()
    object Welcome : Screen()
    object Selection : Screen()
    object CustomerLogin : Screen()
    object CustomerSignup : Screen()
    object WorkerLogin : Screen()
    object WorkerSignup : Screen()
    object CustomerHome : Screen()
    data class WorkerListing(val category: String) : Screen()
    data class WorkerProfile(val workerPhone: String) : Screen()
    data class ServiceDetail(val category: String, val workerPhone: String) : Screen()
    data class BookService(val category: String, val workerPhone: String) : Screen()
    object MyRequests : Screen() // Customer visual requests list
    object WorkerDashboard : Screen() // Worker primary hub
    object WorkerEditProfile : Screen()
    object CustomerProfile : Screen()
}

class RozsathiViewModel(private val repository: RozsathiRepository) : ViewModel() {

    // Language selection: true for Hindi (Bilingual English/Hindi matches requirements), false for pure English
    private val _isHindi = MutableStateFlow(true)
    val isHindi: StateFlow<Boolean> = _isHindi.asStateFlow()

    // Stateful Navigation
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val screenHistory = mutableListOf<Screen>()

    // Current Session Cache
    private val _loggedInUser = MutableStateFlow<UserEntity?>(null)
    val loggedInUser: StateFlow<UserEntity?> = _loggedInUser.asStateFlow()

    // Temporary values for signup/login verification
    val authPhone = MutableStateFlow("")
    val authOtp = MutableStateFlow("")
    val authError = MutableStateFlow<String?>(null)

    // Workers of selected category
    private val _selectedCategory = MutableStateFlow("Electrician")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val workersInSelectedCategory: StateFlow<List<UserEntity>> = _selectedCategory
        .flatMapLatest { category ->
            repository.getWorkersByCategoryFlow(category)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All available bookings/requests filtered dynamically
    val customerBookings: StateFlow<List<BookingEntity>> = _loggedInUser
        .flatMapLatest { user ->
            if (user != null && user.role == "CUSTOMER") {
                repository.getBookingsForCustomer(user.phone)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workerBookings: StateFlow<List<BookingEntity>> = _loggedInUser
        .flatMapLatest { user ->
            if (user != null && user.role == "WORKER") {
                repository.getBookingsForWorker(user.phone)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // Seed database as requested so mock list works immediately
            repository.preseedWorkersIfEmpty()
        }
    }

    fun toggleLanguage() {
        _isHindi.value = !_isHindi.value
    }

    fun navigateTo(screen: Screen) {
        screenHistory.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun goBack() {
        if (screenHistory.isNotEmpty()) {
            val prev = screenHistory.removeAt(screenHistory.size - 1)
            _currentScreen.value = prev
        } else {
            _currentScreen.value = Screen.Welcome
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        navigateTo(Screen.WorkerListing(category))
    }

    suspend fun getUserByPhone(phone: String): UserEntity? {
        return repository.getUserByPhone(phone)
    }

    // AUTH ACTIONS - CUSTOMER
    fun requestCustomerOtp(phone: String, isLogin: Boolean) {
        if (phone.length < 10) {
            authError.value = "Kripya valid 10-digit number dalein. (कृपया सही 10-अंकों का नंबर दर्ज करें।)"
            return
        }
        authError.value = null
        authPhone.value = phone
        authOtp.value = ""
        if (isLogin) {
            navigateTo(Screen.CustomerLogin)
        } else {
            navigateTo(Screen.CustomerSignup)
        }
    }

    fun verifyCustomerSignup(name: String, village: String) {
        if (name.isBlank() || village.isBlank()) {
            authError.value = "Sabhi khane bharna jaruri hai. (सभी खाने भरना जरूरी है।)"
            return
        }
        viewModelScope.launch {
            val phone = authPhone.value
            val newUser = UserEntity(
                phone = phone,
                name = name,
                role = "CUSTOMER",
                villageAddress = village,
                avatarResName = "avatar_customer_default"
            )
            repository.insertUser(newUser)
            _loggedInUser.value = newUser
            authError.value = null
            navigateTo(Screen.CustomerHome)
        }
    }

    fun verifyCustomerLogin(code: String) {
        if (code != "1234" && code.isNotBlank()) {
            authError.value = "Galat OTP! Test OTP is '1234'. (गलत ओटीपी! टेस्ट ओटीपी '1234' है।)"
            return
        }
        viewModelScope.launch {
            val phone = authPhone.value
            val user = repository.getUserByPhone(phone)
            if (user != null && user.role == "CUSTOMER") {
                _loggedInUser.value = user
                authError.value = null
                navigateTo(Screen.CustomerHome)
            } else {
                // If customer is not found, automatically register them as a test convenient feature!
                val autoUser = UserEntity(
                    phone = phone,
                    name = "Rakesh Kumar",
                    role = "CUSTOMER",
                    villageAddress = "Rampur (रामपुर)",
                    avatarResName = "avatar_customer_default"
                )
                repository.insertUser(autoUser)
                _loggedInUser.value = autoUser
                authError.value = null
                navigateTo(Screen.CustomerHome)
            }
        }
    }

    // AUTH ACTIONS - WORKER
    fun requestWorkerOtp(phone: String, isLogin: Boolean) {
        if (phone.length < 10) {
            authError.value = "Kripya 10-digit number dalein. (कृपया सही 10-अंकों का नंबर दर्ज करें।)"
            return
        }
        authError.value = null
        authPhone.value = phone
        authOtp.value = ""
        if (isLogin) {
            navigateTo(Screen.WorkerLogin)
        } else {
            navigateTo(Screen.WorkerSignup)
        }
    }

    fun verifyWorkerSignup(
        name: String,
        village: String,
        category: String,
        experience: Int,
        description: String
    ) {
        if (name.isBlank() || village.isBlank() || description.isBlank()) {
            authError.value = "Sabhi khane bharein. (कृपया सभी विवरण दर्ज करें।)"
            return
        }
        viewModelScope.launch {
            val phone = authPhone.value
            val newWorker = UserEntity(
                phone = phone,
                name = name,
                role = "WORKER",
                villageAddress = village,
                category = category,
                experienceYears = experience,
                description = description,
                avatarResName = when (category) {
                    "Rajmistri" -> "avatar_rajmistri"
                    "Electrician" -> "avatar_electrician"
                    "Plumber" -> "avatar_plumber"
                    "Tractor Mechanic" -> "avatar_tractor"
                    "Pump Repair" -> "avatar_pump"
                    "TV/Mobile Repair" -> "avatar_tv"
                    "Welder/Lohar" -> "avatar_welder"
                    else -> "avatar_carpenter"
                },
                isOnline = true
            )
            repository.insertUser(newWorker)
            _loggedInUser.value = newWorker
            authError.value = null
            navigateTo(Screen.WorkerDashboard)
        }
    }

    fun verifyWorkerLogin(code: String) {
        if (code != "1234" && code.isNotBlank()) {
            authError.value = "Galat OTP! Use '1234'. (गलत ओटीपी! '1234' दर्ज करें।)"
            return
        }
        viewModelScope.launch {
            val phone = authPhone.value
            val user = repository.getUserByPhone(phone)
            if (user != null && user.role == "WORKER") {
                _loggedInUser.value = user
                authError.value = null
                navigateTo(Screen.WorkerDashboard)
            } else {
                authError.value = "Mistri profile nahi mili. Signup karein. (मिस्त्री प्रोफाइल नहीं मिली। रजिस्ट्रेशन करें।)"
            }
        }
    }

    // WORKER MANAGEMENT ACTIONS
    fun toggleWorkerAvailability(isOnline: Boolean) {
        val user = _loggedInUser.value ?: return
        viewModelScope.launch {
            repository.updateWorkerAvailability(user.phone, isOnline)
            _loggedInUser.value = user.copy(isOnline = isOnline)
        }
    }

    fun updateWorkerProfile(name: String, village: String, experience: Int, description: String, category: String) {
        val user = _loggedInUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(
                name = name,
                villageAddress = village,
                experienceYears = experience,
                description = description,
                category = category
            )
            repository.updateUser(updated)
            _loggedInUser.value = updated
            goBack()
        }
    }

    fun updateCustomerProfile(name: String, village: String) {
        val user = _loggedInUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(
                name = name,
                villageAddress = village
            )
            repository.updateUser(updated)
            _loggedInUser.value = updated
            goBack()
        }
    }

    // BOOKING OPERATIONS
    fun createBooking(
        workerPhone: String,
        workerName: String,
        category: String,
        problemDescription: String,
        address: String,
        date: String,
        time: String
    ) {
        val customer = _loggedInUser.value ?: return
        viewModelScope.launch {
            val newBooking = BookingEntity(
                customerPhone = customer.phone,
                customerName = customer.name,
                workerPhone = workerPhone,
                workerName = workerName,
                workerCategory = category,
                problemDescription = problemDescription,
                bookingAddress = address,
                bookingDate = date,
                bookingTime = time,
                status = "PENDING"
            )
            repository.insertBooking(newBooking)
            // Navigate to Request List Page
            navigateTo(Screen.MyRequests)
        }
    }

    fun handleRequestAction(bookingId: Int, accept: Boolean) {
        viewModelScope.launch {
            if (accept) {
                repository.updateBookingStatus(bookingId, "ASSIGNED") // Assigned badge ("मिस्त्री आ रहा है")
            } else {
                repository.updateBookingStatus(bookingId, "COMPLETED") // Completed badge ("पूरा हुआ") or delete
            }
        }
    }

    fun completeBooking(bookingId: Int) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, "COMPLETED")
        }
    }

    fun logout() {
        _loggedInUser.value = null
        authPhone.value = ""
        authOtp.value = ""
        authError.value = null
        screenHistory.clear()
        _currentScreen.value = Screen.Welcome
    }
}

class RozsathiViewModelFactory(private val repository: RozsathiRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RozsathiViewModel::class.java)) {
            return RozsathiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
