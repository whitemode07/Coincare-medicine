package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmReceiver
import com.example.data.db.HistoryRecord
import com.example.data.db.Medicine
import com.example.data.db.User
import com.example.data.repository.CareCoinRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class CareCoinViewModel(private val repository: CareCoinRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authState = MutableStateFlow<String?>(null)
    val authState: StateFlow<String?> = _authState.asStateFlow()

    // Query list of medicines reactively based on currently logged in user
    val userMedicines: StateFlow<List<Medicine>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getMedicines(user.username)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Query core log history reactively based on currently logged in user
    val userHistory: StateFlow<List<HistoryRecord>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getHistory(user.username)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Coin celebratory reward overlay helper
    private val _recentCoinsEarned = MutableStateFlow<Int?>(null)
    val recentCoinsEarned: StateFlow<Int?> = _recentCoinsEarned.asStateFlow()

    fun dismissCoinsEarned() {
        _recentCoinsEarned.value = null
    }

    // 1. Authenticate & Register
    fun register(username: String, passwordText: String, onResult: (Boolean) -> Unit) {
        if (username.isBlank() || passwordText.isBlank()) {
            _authState.value = "Username or password cannot be empty."
            onResult(false)
            return
        }
        viewModelScope.launch {
            val existing = repository.getUser(username)
            if (existing != null) {
                _authState.value = "User already exists. Pick another username."
                onResult(false)
            } else {
                val today = getTodayDateString()
                val newUser = User(
                    username = username,
                    passwordHash = passwordText, // plain password for simple local usage
                    coins = 150, // bonus starter coins
                    streakDays = 1,
                    lastActiveDate = today
                )
                repository.insertUser(newUser)
                _currentUser.value = newUser
                _authState.value = null
                _recentCoinsEarned.value = 150 // Celebrate registration gift
                onResult(true)
            }
        }
    }

    fun login(username: String, passwordText: String, onResult: (Boolean) -> Unit) {
        if (username.isBlank() || passwordText.isBlank()) {
            _authState.value = "Please complete all credentials."
            onResult(false)
            return
        }
        viewModelScope.launch {
            val user = repository.getUser(username)
            if (user == null || user.passwordHash != passwordText) {
                _authState.value = "Invalid username or password"
                onResult(false)
            } else {
                // Update streaks if active today
                val today = getTodayDateString()
                val yesterday = getYesterdayDateString()
                var currentStreak = user.streakDays
                var balance = user.coins

                when (user.lastActiveDate) {
                    today -> {
                        // Already active today, streak is maintained
                    }
                    yesterday -> {
                        currentStreak += 1
                        balance += 10 // streak daily reward!
                        _recentCoinsEarned.value = 10
                    }
                    else -> {
                        currentStreak = 1 // streak broken, reset
                    }
                }

                val updatedUser = user.copy(
                    streakDays = currentStreak,
                    lastActiveDate = today,
                    coins = balance
                )
                repository.updateUser(updatedUser)
                _currentUser.value = updatedUser
                _authState.value = null
                onResult(true)
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _authState.value = null
    }

    // 2. Medicine Schedules & Alarms
    fun addMedicine(
        context: Context,
        name: String,
        dosage: String,
        time: String,
        date: String,
        instructions: String,
        isAlarmEnabled: Boolean
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val newPill = Medicine(
                userId = user.username,
                name = name,
                dosage = dosage,
                time = time,
                date = date,
                instructions = instructions,
                isAlarmEnabled = isAlarmEnabled,
                coinsReward = 15
            )
            val rowId = repository.insertMedicine(newPill)
            val insertedId = rowId.toInt()

            if (isAlarmEnabled) {
                AlarmReceiver.scheduleAlarm(
                    context = context,
                    medicineId = insertedId,
                    name = name,
                    dosage = dosage,
                    username = user.username,
                    timeString = time
                )
            }
        }
    }

    fun deleteMedicine(context: Context, medicineId: Int) {
        viewModelScope.launch {
            repository.deleteMedicine(medicineId)
            AlarmReceiver.cancelAlarm(context, medicineId)
        }
    }

    // 3. Log Medication Compliance
    fun takeMedicine(context: Context, medicine: Medicine) {
        val user = _currentUser.value ?: return
        val coinsEarned = medicine.coinsReward
        viewModelScope.launch {
            val today = getTodayDateString()

            // Update user balance and refresh current logged-in session
            val updatedUser = user.copy(
                coins = user.coins + coinsEarned
            )
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser

            // Add compliance log
            val record = HistoryRecord(
                userId = user.username,
                medicineId = medicine.id,
                medicineName = medicine.name,
                dosage = medicine.dosage,
                timeTaken = System.currentTimeMillis(),
                status = "TAKEN",
                coinDiff = coinsEarned
            )
            repository.insertHistoryRecord(record)

            // Update medicine row's internal lastTaken value
            val updatedMedicine = medicine.copy(
                lastTakenDate = today
            )
            repository.updateMedicine(updatedMedicine)

            // Reschedule alarm for tomorrow at the same time if enabled
            if (medicine.isAlarmEnabled) {
                AlarmReceiver.scheduleAlarm(
                    context = context,
                    medicineId = medicine.id,
                    name = medicine.name,
                    dosage = medicine.dosage,
                    username = user.username,
                    timeString = medicine.time
                )
            }

            // Celebrate!
            _recentCoinsEarned.value = coinsEarned
        }
    }

    fun skipMedicine(context: Context, medicine: Medicine) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val today = getTodayDateString()

            // Add skipped compliance log with 0 coins
            val record = HistoryRecord(
                userId = user.username,
                medicineId = medicine.id,
                medicineName = medicine.name,
                dosage = medicine.dosage,
                timeTaken = System.currentTimeMillis(),
                status = "SKIPPED",
                coinDiff = 0
            )
            repository.insertHistoryRecord(record)

            // Also mark as updated and reschedule alarm for next day
            val updatedMedicine = medicine.copy(
                lastTakenDate = today
            )
            repository.updateMedicine(updatedMedicine)

            if (medicine.isAlarmEnabled) {
                AlarmReceiver.scheduleAlarm(
                    context = context,
                    medicineId = medicine.id,
                    name = medicine.name,
                    dosage = medicine.dosage,
                    username = user.username,
                    timeString = medicine.time
                )
            }
        }
    }

    // 4. Shop Operations
    fun redeemItem(price: Int, itemName: String, onResult: (Boolean) -> Unit) {
        val user = _currentUser.value ?: return
        if (user.coins >= price) {
            viewModelScope.launch {
                val updatedUser = user.copy(coins = user.coins - price)
                repository.updateUser(updatedUser)
                _currentUser.value = updatedUser
                onResult(true)
            }
        } else {
            onResult(false)
        }
    }

    // Helper Date utilities
    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun getYesterdayDateString(): String {
        val yesterday = Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(yesterday)
    }
}
