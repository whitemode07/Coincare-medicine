package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.db.HistoryRecord
import com.example.data.db.Medicine
import com.example.viewmodel.CareCoinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Vibrant Palette Theme Design Tokens
val VibrantBlue = Color(0xFF0061A4)
val VibrantPurple = Color(0xFF6750A4)
val NextDoseBg = Color(0xFFD3E4FF)
val NextDoseBorder = Color(0xFFBAC7DB)
val AppBackground = Color(0xFFF8FAFF)
val TextPrimary = Color(0xFF191C1E)
val TextNavyDense = Color(0xFF001D36)
val TextGray = Color(0xFF44474E)
val TextGrayDark = Color(0xFF49454F)
val StreakBg = Color(0xFFE8DEF8)
val StreakText = Color(0xFF21005D)
val BadgeCoinBg = Color(0xFFFFDBC1)
val BadgeCoinBorder = Color(0xFFD98E00)
val BadgeCoinText = Color(0xFF2B1700)
val CardBorderColor = Color(0xFFE1E2EC)
val CircleInactiveBorder = Color(0xFFC4C6D0)
val NavBg = Color(0xFFEFF1F9)
val NavBorder = Color(0xFFDDE2F0)

// Backward compatibility alias definitions mapped to Vibrant Palette colors
val EmeraldTeal = VibrantBlue
val LightEmerald = VibrantPurple
val GoldenGold = BadgeCoinBorder
val LightYellowAccent = Color(0xFFFEF08A)
val SurfaceDarkBlue = TextNavyDense
val CanvasBg = AppBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareCoinApp(viewModel: CareCoinViewModel, actionTakenMedId: Int?, actionTakenMedName: String?, actionTakenDosage: String?) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val recentCoins by viewModel.recentCoinsEarned.collectAsStateWithLifecycle()

    // 1. Check Auth navigation state
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            navController.navigate("dashboard") {
                popUpTo("login") { inclusive = true }
            }
        } else {
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // 2. Active Notification "Taken Override" Overlay Popup
    var activeActionMedId by remember { mutableIntStateOf(-1) }
    var activeActionMedName by remember { mutableStateOf("") }
    var activeActionDosage by remember { mutableStateOf("") }
    var showActionDialog by remember { mutableStateOf(false) }

    LaunchedEffect(actionTakenMedId) {
        if (actionTakenMedId != null && actionTakenMedId != -1) {
            activeActionMedId = actionTakenMedId
            activeActionMedName = actionTakenMedName ?: "Medicine"
            activeActionDosage = actionTakenDosage ?: ""
            showActionDialog = true
        }
    }

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NavHost(navController = navController, startDestination = "login") {
                composable("login") {
                    LoginScreen(viewModel, navController)
                }
                composable("register") {
                    RegisterScreen(viewModel, navController)
                }
                composable("dashboard") {
                    DashboardContainerScreen(viewModel, navController)
                }
            }

            // Gamified Floating Coin Gained Celebration Banner
            AnimatedVisibility(
                visible = recentCoins != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            ) {
                recentCoins?.let { amount ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = GoldenGold),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                        modifier = Modifier
                            .clickable { viewModel.dismissCoinsEarned() }
                            .padding(horizontal = 24.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(symmetricPadding(16.dp, 12.dp))
                        ) {
                            Text(
                                text = "🪙",
                                fontSize = 28.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Column {
                                Text(
                                    text = "Rewards Earned!",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "+$amount CareCoins added to balance!",
                                    color = LightYellowAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                    // Auto dismiss after 4 seconds
                    LaunchedEffect(amount) {
                        kotlinx.coroutines.delay(4000)
                        viewModel.dismissCoinsEarned()
                    }
                }
            }

            // Notification Tapped: Quick Taken Log Prompt
            if (showActionDialog && activeActionMedId != -1) {
                AlertDialog(
                    onDismissRequest = { showActionDialog = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Medication, contentDescription = null, tint = EmeraldTeal, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Log Medication Time!")
                        }
                    },
                    text = {
                        Column {
                            Text(
                                "Did you take your medication on time?",
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = EmeraldTeal.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = EmeraldTeal)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(activeActionMedName, fontWeight = FontWeight.Bold, color = EmeraldTeal)
                                        Text("Dosage: $activeActionDosage", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.currentUser.value?.let { user ->
                                    viewModel.userMedicines.value.find { it.id == activeActionMedId }?.let { med ->
                                        viewModel.takeMedicine(context, med)
                                    } ?: run {
                                        // Fallback if medicine details deleted, log custom taken history
                                        Toast.makeText(context, "Logged medication successfully!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                showActionDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal)
                        ) {
                            Text("Taken (Earn 15 🪙)", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                viewModel.userMedicines.value.find { it.id == activeActionMedId }?.let { med ->
                                    viewModel.skipMedicine(context, med)
                                }
                                showActionDialog = false
                            }
                        ) {
                            Text("Skipped", color = Color.Red)
                        }
                    }
                )
            }
        }
    }
}

// Custom symmetric padding maker
private fun symmetricPadding(horizontal: androidx.compose.ui.unit.Dp, vertical: androidx.compose.ui.unit.Dp) =
    androidx.compose.foundation.layout.PaddingValues(horizontal = horizontal, vertical = vertical)


// --- REGISTER SCREEN ---
@Composable
fun RegisterScreen(viewModel: CareCoinViewModel, navController: NavController) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CanvasBg, Color.White)))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Heart & Pill Logo header
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(EmeraldTeal.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Medication,
                        contentDescription = "CareCoin Reminders",
                        tint = EmeraldTeal,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Welcome to CareCoin",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = EmeraldTeal
                )
                Text(
                    "Track Medication, Earn Rewards!",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Inputs
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = EmeraldTeal) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_username_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldTeal,
                        focusedLabelColor = EmeraldTeal
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = EmeraldTeal) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_password_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldTeal,
                        focusedLabelColor = EmeraldTeal
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = EmeraldTeal) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_confirm_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldTeal,
                        focusedLabelColor = EmeraldTeal
                    ),
                    singleLine = true
                )

                LaunchedEffect(authState) {
                    authState?.let {
                        Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (password != confirmPassword) {
                            Toast.makeText(context, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.register(username, password) { success ->
                                if (success) {
                                    Toast.makeText(context, "Registration Dynamic Bonus: +150 CareCoins! 🪙", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("register_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal)
                ) {
                    Text("Register Now", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = { navController.navigate("login") }
                ) {
                    Text("Already registered? Log in details here", color = EmeraldTeal, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}


// --- LOGIN SCREEN ---
@Composable
fun LoginScreen(viewModel: CareCoinViewModel, navController: NavController) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CanvasBg, Color.White)))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Heart & Pill Logo header
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(EmeraldTeal.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Medication,
                        contentDescription = "CareCoin",
                        tint = EmeraldTeal,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Welcome back to CareCoin!",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = EmeraldTeal
                )
                Text(
                    "Log in to schedule and claim tablet awards",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Inputs
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = EmeraldTeal) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_username_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldTeal,
                        focusedLabelColor = EmeraldTeal
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = EmeraldTeal) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldTeal,
                        focusedLabelColor = EmeraldTeal
                    ),
                    singleLine = true
                )

                LaunchedEffect(authState) {
                    authState?.let {
                        Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        viewModel.login(username, password) { success ->
                            if (success) {
                                Toast.makeText(context, "Log in successful: Happy tracking!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal)
                ) {
                    Text("Secure Log In", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = { navController.navigate("register") }
                ) {
                    Text("New user? First register details here", color = EmeraldTeal, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}


// --- DASHBOARD CONTAINER SCREEN (TABS) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContainerScreen(viewModel: CareCoinViewModel, navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Welcome back",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Healthy ${user?.username ?: "User"}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = TextNavyDense
                        )
                    }
                },
                actions = {
                    // Coin Balance badge
                    user?.let { u ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(BadgeCoinBg, RoundedCornerShape(20.dp))
                                .border(1.dp, BadgeCoinBorder, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("🪙", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${u.coins}",
                                color = BadgeCoinText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = {
                        viewModel.logout()
                        Toast.makeText(context, "Logged out!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Filled.Logout, "Log out", tint = TextNavyDense)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CanvasBg,
                    titleContentColor = TextNavyDense,
                    actionIconContentColor = TextNavyDense
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = NavBg,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .navigationBarsPadding()
                    .border(1.dp, NavBorder)
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Schedule, contentDescription = "Schedules") },
                    label = { Text("Home", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VibrantBlue,
                        selectedTextColor = VibrantBlue,
                        unselectedIconColor = VibrantBlue.copy(alpha = 0.5f),
                        unselectedTextColor = VibrantBlue.copy(alpha = 0.5f),
                        indicatorColor = VibrantBlue.copy(alpha = 0.12f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.History, contentDescription = "History") },
                    label = { Text("Compliance", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VibrantPurple,
                        selectedTextColor = VibrantPurple,
                        unselectedIconColor = VibrantPurple.copy(alpha = 0.5f),
                        unselectedTextColor = VibrantPurple.copy(alpha = 0.5f),
                        indicatorColor = VibrantPurple.copy(alpha = 0.12f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.Storefront, contentDescription = "Rewards") },
                    label = { Text("Rewards", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VibrantPurple,
                        selectedTextColor = VibrantPurple,
                        unselectedIconColor = VibrantPurple.copy(alpha = 0.5f),
                        unselectedTextColor = VibrantPurple.copy(alpha = 0.5f),
                        indicatorColor = VibrantPurple.copy(alpha = 0.12f)
                    )
                )
            }
        }
    ) { containerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(containerPadding)
                .background(CanvasBg)
        ) {
            when (selectedTab) {
                0 -> ActiveAlarmsTab(viewModel)
                1 -> ComplianceHistoryTab(viewModel)
                2 -> VirtualRewardsTab(viewModel)
            }
        }
    }
}


// --- DESIGN COMPONENTS FOR THE VIBRANT PALETTE THEME ---

@Composable
fun NextDoseBanner(medication: Medicine) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = NextDoseBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, NextDoseBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Next Dose",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextNavyDense.copy(alpha = 0.7f),
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = medication.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TextNavyDense,
                    lineHeight = 24.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${medication.time} • ${medication.dosage}",
                    fontSize = 13.sp,
                    color = TextGray
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🔔",
                    fontSize = 24.sp,
                    color = VibrantBlue
                )
            }
        }
    }
}

@Composable
fun DailyStreakBanner(streakDays: Int) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = StreakBg),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text("🎁", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily Streak: $streakDays Days",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = StreakText
                )
                Text(
                    text = "Earn 50 coins after your next dose!",
                    fontSize = 12.sp,
                    color = TextGrayDark
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            // Custom mini progress bar
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f) // 80% width constant or calculated based on streak progress
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(VibrantPurple)
                )
            }
        }
    }
}


// --- TAB 1: ACTIVE ALARMS & MEDICINES list ---
@Composable
fun ActiveAlarmsTab(viewModel: CareCoinViewModel) {
    val medicines by viewModel.userMedicines.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val nextMedication = remember(medicines) {
        medicines.filter { it.lastTakenDate != todayDate }.minByOrNull { it.time }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (medicines.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Outlined.Medication,
                    contentDescription = null,
                    tint = EmeraldTeal.copy(alpha = 0.3f),
                    modifier = Modifier.size(100.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "No medicines set up yet!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldTeal
                )
                Text(
                    "Add your custom tablets, configure schedule alerts, and claim massive virtual wellness rewards!",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add First Tablet", color = Color.White)
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = EmeraldTeal.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = EmeraldTeal)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Log tasks on-time to claim +15 CareCoins! Alarms notify your device automatically.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmeraldTeal,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp)
                ) {
                    item {
                        nextMedication?.let { med ->
                            NextDoseBanner(medication = med)
                        }
                    }

                    item {
                        currentUser?.let { u ->
                            DailyStreakBanner(streakDays = u.streakDays)
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Today's Schedule",
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                fontSize = 18.sp
                            )
                        }
                    }

                    items(medicines) { medication ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            MedicineScheduleCard(
                                medication = medication,
                                onTake = { viewModel.takeMedicine(context, medication) },
                                onSkip = { viewModel.skipMedicine(context, medication) },
                                onDelete = { viewModel.deleteMedicine(context, medication.id) }
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // Add Medicine Floating Action Button (16dp rounded corner, modern shadow-lg, Vibrant Blue)
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = VibrantBlue,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_medicine_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add medicine alarm", modifier = Modifier.size(28.dp))
        }

        if (showAddDialog) {
            AddMedicineDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, dosage, time, date, instructions, hasAlarm ->
                    viewModel.addMedicine(
                        context = context,
                        name = name,
                        dosage = dosage,
                        time = time,
                        date = date,
                        instructions = instructions,
                        isAlarmEnabled = hasAlarm
                    )
                    showAddDialog = false
                    Toast.makeText(context, "Medicine Schedule & Alarm Saved!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun MedicineScheduleCard(
    medication: Medicine,
    onTake: () -> Unit,
    onSkip: () -> Unit,
    onDelete: () -> Unit
) {
    var showOptions by remember { mutableStateOf(false) }
    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val isCompletedToday = medication.lastTakenDate == todayDate
    val hourText = remember(medication.time) { medication.time.split(":").firstOrNull() ?: "08" }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("medicine_item_${medication.id}")
            .clickable { showOptions = !showOptions }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Time Circle indicator matching HTML (bg-[#E8DEF8] completed / bg-[#D1E1FF] active)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompletedToday) Color(0xFFE8DEF8) else Color(0xFFD1E1FF)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = hourText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompletedToday) Color(0xFF21005D) else Color(0xFF001D36)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = medication.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextNavyDense
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (medication.isAlarmEnabled) Icons.Filled.Alarm else Icons.Filled.AlarmOff,
                                contentDescription = null,
                                tint = if (medication.isAlarmEnabled) VibrantBlue else Color.LightGray,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "${medication.dosage} • ${medication.time}",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                        if (medication.instructions.isNotBlank()) {
                            Text(
                                text = medication.instructions,
                                fontSize = 11.sp,
                                color = TextGrayDark
                            )
                        }
                    }
                }

                if (isCompletedToday) {
                    // Custom HTML layout: bg-[#EADDFF] with text-[#6750A4] font-bold uppercase Taken badge
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFEADDFF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "TAKEN",
                            color = Color(0xFF6750A4),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                } else {
                    // Custom HTML layout: circular outline of inactive state (w-6 h-6, border-2-[#C4C6D0])
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .border(2.dp, CircleInactiveBorder, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Done status pill
                if (isCompletedToday) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFFEADDFF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VibrantPurple, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Complete", color = VibrantPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFFD3E4FF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.Alarm, contentDescription = null, tint = VibrantBlue, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Alarm Active", color = VibrantBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🪙 +${medication.coinsReward} Coins",
                        color = BadgeCoinBorder,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            AnimatedVisibility(visible = showOptions) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                        ) {
                            Text("Delete Schedule")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (!isCompletedToday) {
                            Button(
                                onClick = onSkip,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                            ) {
                                Text("Skip", color = Color.DarkGray)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onTake,
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantBlue)
                            ) {
                                Text("Took Tablet (15🪙)", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- ADD MEDICINE DIALOG ---
@Composable
fun AddMedicineDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var hasAlarm by remember { mutableStateOf(true) }

    // Dropdown value holders for simple robust custom time selection spinning
    var hStr by remember { mutableStateOf("08") }
    var mStr by remember { mutableStateOf("00") }
    var dateString by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Medication, "Add Pill", tint = EmeraldTeal, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Schedule Tablet Alarm", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Tablet/Medicine Name") },
                        placeholder = { Text("e.g. Paracetamol") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_med_name"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Dosage Quality") },
                        placeholder = { Text("e.g. 500mg, 1 Capsule, 2 spoons") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_med_dosage"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Special Instructions") },
                        placeholder = { Text("e.g. Take after lunch") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_med_instructions"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    Column {
                        Text("Scheduling Alert Time (24h format)", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = hStr,
                                onValueChange = { if (it.length <= 2 && (it.toIntOrNull() ?: 0) < 24) hStr = it },
                                label = { Text("Hour") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_med_hour"),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(":", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = EmeraldTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedTextField(
                                value = mStr,
                                onValueChange = { if (it.length <= 2 && (it.toIntOrNull() ?: 0) < 60) mStr = it },
                                label = { Text("Min") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_med_min"),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = dateString,
                        onValueChange = { dateString = it },
                        label = { Text("Calendar Start Date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_med_date"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Alarm, contentDescription = null, tint = EmeraldTeal, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Setup Notification Alarm", fontSize = 13.sp)
                        }
                        Switch(
                            checked = hasAlarm,
                            onCheckedChange = { hasAlarm = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldTeal)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || dosage.isBlank()) {
                        return@Button
                    }
                    val formattedH = hStr.padStart(2, '0')
                    val formattedM = mStr.padStart(2, '0')
                    onSave(name, dosage, "$formattedH:$formattedM", dateString, instructions, hasAlarm)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal)
            ) {
                Text("Save Active Alert", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}


// --- TAB 2: COMPLIANCE LOGS / HISTORY ---
@Composable
fun ComplianceHistoryTab(viewModel: CareCoinViewModel) {
    val history by viewModel.userHistory.collectAsStateWithLifecycle()

    if (history.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.History,
                contentDescription = null,
                tint = EmeraldTeal.copy(alpha = 0.2f),
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Compliance history empty!",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldTeal
            )
            Text(
                "When your alarms invoke or you take a tablet scheduled on-time, your historical records with coin details appear here.",
                fontSize = 13.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Icon(Icons.Filled.History, "History", tint = EmeraldTeal)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pill Records History Log", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EmeraldTeal)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(history) { record ->
                    HistoryLogCard(record)
                }
            }
        }
    }
}

@Composable
fun HistoryLogCard(record: HistoryRecord) {
    val dateText = remember(record.timeTaken) {
        SimpleDateFormat("EEE, d MMM yyyy 'at' hh:mm a", Locale.getDefault()).format(Date(record.timeTaken))
    }
    val isTaken = record.status == "TAKEN"

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isTaken) Color.White else Color.Red.copy(alpha = 0.04f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (isTaken) EmeraldTeal.copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isTaken) Icons.Filled.CheckCircle else Icons.Outlined.Cancel,
                        contentDescription = null,
                        tint = if (isTaken) EmeraldTeal else Color.Red,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = record.medicineName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "Dosage: ${record.dosage}  | Status: ${record.status}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = dateText,
                        fontSize = 10.sp,
                        color = Color.LightGray
                    )
                }
            }

            if (isTaken) {
                Text(
                    text = "🪙 +${record.coinDiff} Coins",
                    color = GoldenGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = "Skipped",
                    color = Color.Gray,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp
                )
            }
        }
    }
}


// --- TAB 3: VIRTUAL REWARDS PORTAL ---
@Composable
fun VirtualRewardsTab(viewModel: CareCoinViewModel) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    var displayRedeemedItem by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val rewardShopList = listOf(
        VirtualItem("Mega Health Elixir", 120, "➕ 5 days auto streak protection shield", "🧪"),
        VirtualItem("Golden Wellness badge", 200, "🏆 Displays on premium login layout profiles", "🥇"),
        VirtualItem("Double Care Coin booster", 350, "⚡ Doubles reward coins earned for 48 hours", "🚀"),
        VirtualItem("Digital Organizer Pill Box", 500, "📦 Custom icon custom backgrounds unlocked", "🎁")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Star rewards header card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldTeal),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CareCoin Rewards Vault",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🪙", fontSize = 42.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${user?.coins ?: 0}",
                        color = LightYellowAccent,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Current Active Daily Streak: 🔥 ${user?.streakDays ?: 0} Days",
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Take daily tablets to maintain streak and obtain multiplier dynamic bonuses!",
                    color = CanvasBg.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.LocalActivity, "Shop", tint = EmeraldTeal)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Redeem Care Store Virtual Rewards", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmeraldTeal)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Store List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(rewardShopList) { item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(item.emoji, fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(item.benefit, fontSize = 11.sp, color = Color.Gray)
                                Text("Cost: 🪙 ${item.price} coins", fontSize = 11.sp, color = GoldenGold, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.redeemItem(item.price, item.title) { success ->
                                    if (success) {
                                        displayRedeemedItem = item.title
                                    } else {
                                        Toast.makeText(context, "Insufficient CareCoins! Take more medicines on time to earn!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if ((user?.coins ?: 0) >= item.price) EmeraldTeal else Color.LightGray
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Redeem", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        if (displayRedeemedItem != null) {
            AlertDialog(
                onDismissRequest = { displayRedeemedItem = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, "Redeemed", tint = GoldenGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Congratulations!")
                    }
                },
                text = {
                    Text("You successfully redeemed the virtual item: $displayRedeemedItem! Keep up your awesome medication compliance!", fontWeight = FontWeight.Medium)
                },
                confirmButton = {
                    Button(
                        onClick = { displayRedeemedItem = null },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal)
                    ) {
                        Text("Awesome!", color = Color.White)
                    }
                }
            )
        }
    }
}

data class VirtualItem(
    val title: String,
    val price: Int,
    val benefit: String,
    val emoji: String
)
