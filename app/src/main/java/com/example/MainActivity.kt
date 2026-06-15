package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.db.AppDatabase
import com.example.data.repository.CareCoinRepository
import com.example.ui.screens.CareCoinApp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.CareCoinViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize DB and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = CareCoinRepository(
            userDao = database.userDao(),
            medicineDao = database.medicineDao(),
            historyDao = database.historyDao()
        )

        // 2. Initialize ViewModel via Factory
        val viewModel: CareCoinViewModel by viewModels {
            CareCoinViewModelFactory(repository)
        }

        // 3. Inspect Intent extras for Alarms/Notifications trigger launches
        val actionTakenDialog = intent.getBooleanExtra("action_taken_dialog", false)
        val medId = intent.getIntExtra("medicine_id", -1)
        val medName = intent.getStringExtra("medicine_name")
        val dosage = intent.getStringExtra("dosage")

        // 4. Request Android 13+ Notification Permissions safely
        requestPushNotificationPermission()

        setContent {
            MyApplicationTheme(dynamicColor = false) {
                CareCoinApp(
                    viewModel = viewModel,
                    actionTakenMedId = if (actionTakenDialog) medId else null,
                    actionTakenMedName = medName,
                    actionTakenDosage = dosage
                )
            }
        }
    }

    private fun requestPushNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                // Request runtime permission
                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }
}

// Custom ViewModel Factory to pass constructor arguments
class CareCoinViewModelFactory(private val repository: CareCoinRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CareCoinViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CareCoinViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
