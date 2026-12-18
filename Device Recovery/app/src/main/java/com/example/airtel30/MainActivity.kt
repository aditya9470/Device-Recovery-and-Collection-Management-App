package com.example.airtel30

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.airtel30.ui.theme.Airtel30Theme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Airtel30Theme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("get_detail") { CPRecoveryScreen(navController) }
        composable("submit_form") { WIFIRecoveryScreen(navController) }
    }
}

// --- Welcome Screen ---
@Composable
fun WelcomeScreen(navController: NavHostController) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
        delay(2000)
        navController.navigate("home") {
            popUpTo("welcome") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE53935), Color(0xFFB71C1C)))),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(visible = visible, enter = fadeIn(animationSpec = tween(1000))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.airtel_logo),
                    contentDescription = "Airtel Logo",
                    modifier = Modifier.size(150.dp).padding(bottom = 16.dp)
                )
                Text(
                    text = "Welcome to",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = "Device Recovery",
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --- Home Screen ---
@Composable
fun HomeScreen(navController: NavHostController) {
    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.linearGradient(listOf(Color(0xFFF5F5F5), Color(0xFFEEEEEE)))),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.airtel_logo),
                    contentDescription = "Airtel Logo",
                    modifier = Modifier.size(100.dp).padding(bottom = 8.dp)
                )
                Text(
                    text = "Recovery Dashboard",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB71C1C),
                    modifier = Modifier.padding(bottom = 40.dp)
                )

                StyledButton(text = "CP recovery") {
                    navController.navigate("get_detail")
                }

                StyledButton(text = "WIFI recovery") {
                    navController.navigate("submit_form")
                }
            }
        }
    }
}

// --- CP recovery Screen ---
@Composable
fun CPRecoveryScreen(navController: NavHostController) {
    var rtn by remember { mutableStateOf("") }
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            sendSMS(context, "51619", "CPR $rtn")
        } else {
            Toast.makeText(context, "Permission Denied to send SMS", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CP recovery") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(text = "Customer RTN number", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
            OutlinedTextField(
                value = rtn,
                onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) rtn = it },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            StyledButton(text = "Submit") {
                if (validateRTN(rtn, context)) {
                    checkAndSendSMS(context, permissionLauncher) {
                        sendSMS(context, "51619", "CPR $rtn")
                    }
                }
            }
        }
    }
}

// --- WIFI recovery Screen ---
@Composable
fun WIFIRecoveryScreen(navController: NavHostController) {
    var rtn by remember { mutableStateOf("") }
    var reqType by remember { mutableStateOf("CUSTOMER") }
    var devType by remember { mutableStateOf("FWA") }
    var indoor by remember { mutableStateOf("") }
    var outdoor by remember { mutableStateOf("") }
    var serial by remember { mutableStateOf("") }
    var other by remember { mutableStateOf("") }

    val context = LocalContext.current
    val requestOptions = listOf("CUSTOMER", "ENGINEER")
    val deviceOptions = listOf("FWA", "FTTH", "IPTV", "DTH")

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val reqCode = if (reqType == "CUSTOMER") "CUS" else "ENG"
            val devCode = when (devType) {
                "FWA" -> "FW"
                "FTTH" -> "FT"
                "IPTV" -> "IP"
                "DTH" -> "DT"
                else -> devType
            }
            val details = if (devType == "FWA") "$indoor $outdoor" else "$serial $other"
            val msg = "WFR $rtn $reqCode $devCode $details".trim()
            sendSMS(context, "51619", msg)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WIFI recovery") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Customer RTN number", fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = rtn,
                onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) rtn = it },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Text("REQUEST TYPE", fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                requestOptions.forEach { text ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .selectable(
                                selected = (text == reqType),
                                onClick = { reqType = text }
                            )
                            .padding(end = 16.dp)
                    ) {
                        RadioButton(selected = (text == reqType), onClick = { reqType = text })
                        Text(text = text)
                    }
                }
            }

            Text("DEVICE TYPE", fontWeight = FontWeight.Bold)
            Column {
                deviceOptions.chunked(2).forEach { rowOptions ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        rowOptions.forEach { text ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .selectable(
                                        selected = (text == devType),
                                        onClick = { devType = text }
                                    )
                                    .padding(end = 16.dp)
                            ) {
                                RadioButton(selected = (text == devType), onClick = { devType = text })
                                Text(text = text)
                            }
                        }
                    }
                }
            }

            if (devType == "FWA") {
                Text("IN", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = indoor,
                    onValueChange = { indoor = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter indoor unit") },
                    singleLine = true
                )

                Text("OUT", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = outdoor,
                    onValueChange = { outdoor = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter outdoor unit") },
                    singleLine = true
                )
            } else {
                Text("SERIAL number", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = serial,
                    onValueChange = { serial = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter SERIAL number") },
                    singleLine = true
                )

                Text("Other", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = other,
                    onValueChange = { other = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Alternate Customer Number or Others Remark If Any") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StyledButton(
                text = "Submit",
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                if (validateRTN(rtn, context)) {
                    val reqCode = if (reqType == "CUSTOMER") "CUS" else "ENG"
                    val devCode = when (devType) {
                        "FWA" -> "FW"
                        "FTTH" -> "FT"
                        "IPTV" -> "IP"
                        "DTH" -> "DT"
                        else -> devType
                    }
                    val details = if (devType == "FWA") "$indoor $outdoor" else "$serial $other"
                    val msg = "WFR $rtn $reqCode $devCode $details".trim()
                    checkAndSendSMS(context, permissionLauncher) {
                        sendSMS(context, "51619", msg)
                    }
                }
            }
        }
    }
}

// --- Common UI & Logic ---

@Composable
fun StyledButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth(0.7f)
            .height(55.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
    ) {
        Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

fun validateRTN(value: String, context: Context): Boolean {
    if (value.length != 10) {
        Toast.makeText(context, "10 numbers are required", Toast.LENGTH_SHORT).show()
        return false
    }
    if (value.startsWith("0")) {
        Toast.makeText(context, "First number cannot be 0", Toast.LENGTH_SHORT).show()
        return false
    }
    return true
}

fun checkAndSendSMS(context: Context, launcher: androidx.activity.result.ActivityResultLauncher<String>, onGranted: () -> Unit) {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
        onGranted()
    } else {
        launcher.launch(Manifest.permission.SEND_SMS)
    }
}

fun sendSMS(context: Context, phoneNumber: String, message: String) {
    try {
        val smsManager = context.getSystemService(SmsManager::class.java)
        smsManager.sendTextMessage(phoneNumber, null, message, null, null)
        Toast.makeText(context, "Message Sent to $phoneNumber", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to send message: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(title: @Composable () -> Unit, navigationIcon: @Composable (() -> Unit)? = null) {
    CenterAlignedTopAppBar(
        title = title,
        navigationIcon = navigationIcon ?: {},
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color(0xFFE53935),
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        )
    )
}
