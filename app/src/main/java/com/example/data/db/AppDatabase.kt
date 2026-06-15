package com.example.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// 1. Entities
@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val passwordHash: String,
    val coins: Int = 100,
    val streakDays: Int = 0,
    val lastActiveDate: String = ""
)

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val name: String,
    val dosage: String,
    val time: String, // HH:mm format
    val date: String, // YYYY-MM-DD format
    val instructions: String,
    val isAlarmEnabled: Boolean = true,
    val coinsReward: Int = 15,
    val lastTakenDate: String = ""
)

@Entity(tableName = "history_records")
data class HistoryRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val medicineId: Int,
    val medicineName: String,
    val dosage: String,
    val timeTaken: Long, // timestamp
    val status: String, // TAKEN, SKIPPED
    val coinDiff: Int
)

// 2. DAOs
@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)
}

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines WHERE userId = :userId ORDER BY time ASC")
    fun getMedicinesByUserId(userId: String): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicineById(id: Int)

    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getMedicineById(id: Int): Medicine?

    @Update
    suspend fun updateMedicine(medicine: Medicine)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_records WHERE userId = :userId ORDER BY timeTaken DESC")
    fun getHistoryByUserId(userId: String): Flow<List<HistoryRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryRecord(record: HistoryRecord)
}

// 3. Database
@Database(entities = [User::class, Medicine::class, HistoryRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun medicineDao(): MedicineDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "carecoin_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
