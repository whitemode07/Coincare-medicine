package com.example.data.repository

import com.example.data.db.UserDao
import com.example.data.db.MedicineDao
import com.example.data.db.HistoryDao
import com.example.data.db.User
import com.example.data.db.Medicine
import com.example.data.db.HistoryRecord
import kotlinx.coroutines.flow.Flow

class CareCoinRepository(
    private val userDao: UserDao,
    private val medicineDao: MedicineDao,
    private val historyDao: HistoryDao
) {
    // User Operations
    suspend fun getUser(username: String): User? {
        return userDao.getUserByUsername(username)
    }

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }

    // Medicine Operations
    fun getMedicines(userId: String): Flow<List<Medicine>> {
        return medicineDao.getMedicinesByUserId(userId)
    }

    suspend fun insertMedicine(medicine: Medicine): Long {
        return medicineDao.insertMedicine(medicine)
    }

    suspend fun deleteMedicine(id: Int) {
        medicineDao.deleteMedicineById(id)
    }

    suspend fun getMedicineById(id: Int): Medicine? {
        return medicineDao.getMedicineById(id)
    }

    suspend fun updateMedicine(medicine: Medicine) {
        medicineDao.updateMedicine(medicine)
    }

    // History Operations
    fun getHistory(userId: String): Flow<List<HistoryRecord>> {
        return historyDao.getHistoryByUserId(userId)
    }

    suspend fun insertHistoryRecord(record: HistoryRecord) {
        historyDao.insertHistoryRecord(record)
    }
}
