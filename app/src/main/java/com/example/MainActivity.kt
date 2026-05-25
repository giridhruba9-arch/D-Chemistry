package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.PeriodicTableScreen
import com.example.ui.screens.ToolkitScreen
import com.example.ui.screens.VirtualLabScreen
import com.example.ui.screens.WorksheetGeneratorScreen
import com.example.ui.screens.AcademyScreen
import com.example.ui.theme.MyApplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private var mainViewModel: MainViewModel? = null

    override fun onStop() {
        super.onStop()
        mainViewModel?.lockApp()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            mainViewModel = viewModel
            val isDark by viewModel.isDarkTheme.collectAsState()
            val isSecured by viewModel.isSecuredScreen.collectAsState()
            val isAppLocked by viewModel.isAppLocked.collectAsState()

            LaunchedEffect(isSecured) {
                if (isSecured) {
                    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            MyApplicationTheme(darkTheme = isDark) {
                val currentTab by viewModel.currentTab.collectAsState()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 440.dp)
                            .background(MaterialTheme.colorScheme.background)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                            )
                    ) {
                        Scaffold(
                            topBar = {
                                CenterAlignedTopAppBar(
                                    title = {
                                        Text(
                                            text = when (currentTab) {
                                                0 -> "Periodic Table"
                                                1 -> "Chemistry Toolkit"
                                                2 -> "Virtual Lab"
                                                3 -> "Equations Practice"
                                                4 -> "Academy Modules"
                                                else -> "Chemistry"
                                            },
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    actions = {
                                        val userEmail by viewModel.userEmail.collectAsState()
                                        val userName by viewModel.userName.collectAsState()
                                        var showAuthDialog by remember { mutableStateOf(false) }

                                        IconButton(
                                            onClick = { showAuthDialog = true },
                                            modifier = Modifier.testTag("top_right_settings_profile")
                                        ) {
                                            if (userEmail != null) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                                                ) {
                                                    Text(
                                                        text = (userName ?: userEmail ?: "G").take(1).uppercase(),
                                                        color = MaterialTheme.colorScheme.onTertiary,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    Icons.Default.AccountCircle,
                                                    contentDescription = "Settings and Profile Login",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }

                                        if (showAuthDialog) {
                                            GoogleAccountAuthDialog(
                                                viewModel = viewModel,
                                                onDismiss = { showAuthDialog = false }
                                            )
                                        }
                                    },
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(LocalAbsoluteTonalElevation.current)
                                    )
                                )
                            },
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(LocalAbsoluteTonalElevation.current),
                                    modifier = Modifier.testTag("app_navigation_bar")
                                ) {
                                    NavigationBarItem(
                                        selected = currentTab == 0,
                                        onClick = { viewModel.selectTab(0) },
                                        icon = { Icon(Icons.Default.GridOn, contentDescription = "Periodic Table Icon") },
                                        label = { Text("Periodic Table", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_periodic_table")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 1,
                                        onClick = { viewModel.selectTab(1) },
                                        icon = { Icon(Icons.Default.Category, contentDescription = "Toolkit Icon") },
                                        label = { Text("Toolkit", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_toolkit")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 2,
                                        onClick = { viewModel.selectTab(2) },
                                        icon = { Icon(Icons.Default.Science, contentDescription = "Virtual Lab Icon") },
                                        label = { Text("Virtual Lab", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_virtual_lab")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 3,
                                        onClick = { viewModel.selectTab(3) },
                                        icon = { Icon(Icons.Default.Assignment, contentDescription = "Worksheet Generator Icon") },
                                        label = { Text("Practice", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_worksheet")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 4,
                                        onClick = { viewModel.selectTab(4) },
                                        icon = { Icon(Icons.Default.School, contentDescription = "Academy Icon") },
                                        label = { Text("Academy", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_academy")
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        ) { innerPadding ->
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (currentTab) {
                                    0 -> PeriodicTableScreen(viewModel = viewModel)
                                    1 -> ToolkitScreen(viewModel = viewModel)
                                    2 -> VirtualLabScreen(viewModel = viewModel)
                                    3 -> WorksheetGeneratorScreen(viewModel = viewModel)
                                    4 -> AcademyScreen(viewModel = viewModel)
                                }
                            }
                        }

                        if (!isAppLocked) {
                            ActiveColabFloatingPanel(viewModel = viewModel)
                        }

                        if (isAppLocked) {
                            AppLockScreenOverlay(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleAccountAuthDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    val userEmail by viewModel.userEmail.collectAsState()
    val userName by viewModel.userName.collectAsState()

    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        title = null,
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                // Google branded header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color.White, CircleShape)
                            .border(1.dp, Color.LightGray, CircleShape)
                    ) {
                        Text("G", fontWeight = FontWeight.ExtraBold, color = Color(0xFF4285F4), fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Google Account Settings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (userEmail != null) {
                    // Profile details logged-in state
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        Text(
                            text = (userName ?: userEmail ?: "G").take(1).uppercase(),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = userName ?: "Chemistry Explorer",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = userEmail ?: "",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Log out from your Google session.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Button(
                        onClick = {
                            viewModel.logout()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp).testTag("sign_out_button")
                    ) {
                        Text("Sign Out", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = MaterialTheme.colorScheme.primary)
                    }

                } else {
                    // Unlogged state, show Gmail Inputs
                    Text(
                        text = "Log in using your @gmail.com account to save academy scores and sync progress.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_name_field")
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { 
                            emailInput = it 
                            errorMessage = null
                        },
                        label = { Text("Gmail Address") },
                        placeholder = { Text("username@gmail.com") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        isError = errorMessage != null,
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_field")
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_field")
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (isSigningIn) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        Button(
                            onClick = {
                                val trimmedMail = emailInput.trim()
                                if (!trimmedMail.endsWith("@gmail.com")) {
                                    errorMessage = "Please enter a valid Gmail (@gmail.com) address."
                                    return@Button
                                }
                                if (nameInput.isBlank()) {
                                    errorMessage = "Name cannot be left blank."
                                    return@Button
                                }
                                isSigningIn = true
                                isSigningIn = false
                                viewModel.loginWithGoogle(trimmedMail, nameInput.trim())
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(42.dp).testTag("sign_in_button")
                        ) {
                            Text("Sign In with Google", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Advanced App Security Panel (Always accessible)
                Divider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )
                
                Text(
                    text = "🔒 Advanced Security Control",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // 1. Screenshot protection / FLAG_SECURE
                val hasSecureMode by viewModel.isSecuredScreen.collectAsState()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hide Screen Contents", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Blocks screenshots, screen recording, and multitasking previews for maximum confidentiality.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = hasSecureMode,
                        onCheckedChange = { viewModel.setSecurityFlag(it) },
                        modifier = Modifier.testTag("toggle_secure_mode")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2. PIN Passcode Setup
                val currentPinCode by viewModel.appPasscode.collectAsState()
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Local Passcode PIN Lock", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Secure access with a numerical 4-digit PIN lock when opening or resuming.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
                    
                    if (currentPinCode.isEmpty()) {
                        var pinSetupInput by remember { mutableStateOf("") }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = pinSetupInput,
                                onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pinSetupInput = it },
                                label = { Text("4-digit PIN", fontSize = 11.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("pin_setup_field")
                            )
                            Button(
                                onClick = {
                                    if (pinSetupInput.length == 4) {
                                        viewModel.setAppPasscode(pinSetupInput)
                                        pinSetupInput = ""
                                    }
                                },
                                enabled = pinSetupInput.length == 4,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("set_pin_button")
                            ) {
                                Text("Set", fontSize = 12.sp)
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "PIN: **** Active",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Button(
                                onClick = { viewModel.clearAppPasscode() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("remove_pin_button")
                            ) {
                                Text("Disable PIN", fontSize = 11.sp)
                            }
                        }
                    }
                }

                // 3. Real-time Science Co-Lab
                Divider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )

                Text(
                    text = "🧪 Real-Time Science Co-Lab",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "Share, sync, and co-experiment with other scientists on the same periodic elements, toolkit variables, and virtual lab beaker.",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val colabActive by viewModel.isColabActive.collectAsState()
                val colabRoom by viewModel.colabRoomId.collectAsState()
                val demoModeActive by viewModel.isColabDemoMode.collectAsState()
                val isSyncingColab by viewModel.colabSyncing.collectAsState()
                val clipboardLocal = androidx.compose.ui.platform.LocalClipboardManager.current
                var joinInputRoom by remember { mutableStateOf("") }
                var showCopiedToast by remember { mutableStateOf(false) }

                LaunchedEffect(showCopiedToast) {
                    if (showCopiedToast) {
                        delay(2000)
                        showCopiedToast = false
                    }
                }

                // Toggle Demo Partner Mode
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Simulated Dr. Alice (Demo Scientist)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Spawns a virtual partner to interactively chat, bookmark elements and perform beaker reactions.", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = demoModeActive,
                        onCheckedChange = { viewModel.setColabDemoMode(it) },
                        modifier = Modifier.testTag("toggle_colab_demo_mode")
                    )
                }

                if (!colabActive) {
                    // Host room
                    Button(
                        onClick = {
                            val generatedRoom = "CHEM-" + (1000..9999).random()
                            viewModel.startColabSession(generatedRoom, asHost = true)
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("host_colab_button")
                    ) {
                        Icon(androidx.compose.material.icons.Icons.Default.Share, contentDescription = "Host", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Host New Shared Session", fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)))
                        Text("  or join existing Room  ", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Box(modifier = Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Join input
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = joinInputRoom,
                            onValueChange = { if (it.length <= 12) joinInputRoom = it.uppercase() },
                            placeholder = { Text("Room ID / CHEM-XXXX", fontSize = 11.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("join_colab_field")
                        )
                        Button(
                            onClick = {
                                if (joinInputRoom.isNotBlank()) {
                                    viewModel.startColabSession(joinInputRoom, asHost = false)
                                    joinInputRoom = ""
                                }
                            },
                            enabled = joinInputRoom.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("join_colab_button")
                        ) {
                            Text("Join", fontSize = 12.sp)
                        }
                    }
                } else {
                    // Active session panel
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF4CAF50), CircleShape))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ROOM: $colabRoom", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                }
                                Text(
                                    text = if (isSyncingColab) "Syncing..." else "Real-time linked via API",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = {
                                        clipboardLocal.setText(androidx.compose.ui.text.AnnotatedString(colabRoom))
                                        showCopiedToast = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("copy_colab_code_btn")
                                ) {
                                    Text(if (showCopiedToast) "Copied!" else "Copy ID", fontSize = 10.sp)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.leaveColabSession() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp).testTag("leave_colab_btn")
                        ) {
                            Text("Disconnect & Stop Co-Lab", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun AppLockScreenOverlay(viewModel: MainViewModel) {
    var enteredPin by remember { mutableStateOf("") }
    var isIncorrectPinState by remember { mutableStateOf(false) }

    LaunchedEffect(enteredPin) {
        if (enteredPin.length == 4) {
            val success = viewModel.unlockApp(enteredPin)
            if (!success) {
                isIncorrectPinState = true
                enteredPin = ""
            } else {
                isIncorrectPinState = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(enabled = false) {}, // absorb clicks to lock interface
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(32.dp)
                .widthIn(max = 400.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Secured Application Lock Icon",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(64.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    .padding(14.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "D Chemistry Securité",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Text(
                text = if (isIncorrectPinState) "Incorrect PIN! Retrying..." else "Enter your 4-digit security PIN to unlock",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isIncorrectPinState) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            // Digital dots indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                for (i in 1..4) {
                    val filled = enteredPin.length >= i
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(
                                color = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                    )
                }
            }

            // High aesthetic calculator pad layout
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("", "0", "DEL")
                )
                
                rows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { char ->
                            if (char.isEmpty()) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.5f)
                                        .background(
                                            color = if (char == "DEL") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            if (char == "DEL") {
                                                if (enteredPin.isNotEmpty()) {
                                                    enteredPin = enteredPin.dropLast(1)
                                                }
                                            } else {
                                                isIncorrectPinState = false
                                                if (enteredPin.length < 4) {
                                                    enteredPin += char
                                                }
                                            }
                                        }
                                ) {
                                    if (char == "DEL") {
                                        Icon(
                                            imageVector = Icons.Default.Backspace,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    } else {
                                        Text(
                                            text = char,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveColabFloatingPanel(viewModel: MainViewModel) {
    val colabActive by viewModel.isColabActive.collectAsState()
    if (!colabActive) return

    val colabRoom by viewModel.colabRoomId.collectAsState()
    val colabMessages by viewModel.colabMessages.collectAsState()
    
    var isExpanded by remember { mutableStateOf(false) }
    var chatTextInput by remember { mutableStateOf("") }
    
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    // Scroll to bottom automatically as messages arrive
    LaunchedEffect(colabMessages.size, isExpanded) {
        if (isExpanded && colabMessages.isNotEmpty()) {
            listState.animateScrollToItem(colabMessages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        if (!isExpanded) {
            // Floating badge / button to expand Chat
            Button(
                onClick = { isExpanded = true },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("floating_colab_badge")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF4CAF50), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Co-Lab Chat (${colabMessages.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Open Chat",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            // Expanded Chat Console Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .width(320.dp)
                    .height(380.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(enabled = false) {} // block click propagation
                    .testTag("floating_colab_drawer")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(Color(0xFF4CAF50), CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Room: $colabRoom", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        
                        IconButton(
                            onClick = { isExpanded = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Chat",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Message Logs Area
                    androidx.compose.foundation.lazy.LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(colabMessages) { message ->
                            val isSystemMsg = message.sender == "System Alert" || message.sender == "System Log"
                            val isSelf = message.sender == "You"
                            
                            if (isSystemMsg) {
                                Text(
                                    text = message.text,
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(4.dp)
                                )
                            } else {
                                Column(
                                    horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = message.sender,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (isSelf) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(
                                                    topStart = 8.dp,
                                                    topEnd = 8.dp,
                                                    bottomStart = if (isSelf) 8.dp else 0.dp,
                                                    bottomEnd = if (isSelf) 0.dp else 8.dp
                                                )
                                            )
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = message.text,
                                            fontSize = 11.sp,
                                            color = if (isSelf) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Input Text Bar Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = chatTextInput,
                            onValueChange = { chatTextInput = it },
                            placeholder = { Text("Ask Alice or peer...", fontSize = 11.sp) },
                            singleLine = true,
                            maxLines = 1,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("colab_chat_input_text")
                        )

                        IconButton(
                            onClick = {
                                if (chatTextInput.isNotBlank()) {
                                    viewModel.sendColabMessage(chatTextInput)
                                    chatTextInput = ""
                                }
                            },
                            enabled = chatTextInput.isNotBlank(),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.size(36.dp).testTag("submit_colab_chat_msg_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
