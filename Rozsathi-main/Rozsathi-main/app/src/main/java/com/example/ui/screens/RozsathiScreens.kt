package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.BookingEntity
import com.example.data.database.UserEntity
import com.example.ui.RozsathiViewModel
import com.example.ui.Screen
import com.example.ui.theme.*
import kotlinx.coroutines.delay

// Reusable Bilingual Text system with robust centering and layout styling
@Composable
fun BilingualText(
    english: String,
    hindi: String,
    modifier: Modifier = Modifier,
    isHindiFirst: Boolean = false,
    fontSizeEng: TextUnit = 16.sp,
    fontSizeHin: TextUnit = 14.sp,
    colorEng: Color = Color.Unspecified,
    colorHin: Color = Color.Unspecified,
    fontWeightEng: FontWeight = FontWeight.Bold,
    fontWeightHin: FontWeight = FontWeight.Normal,
    lineSpacing: Dp = 2.dp,
    textAlign: TextAlign = TextAlign.Start
) {
    val hFirst = isHindiFirst
    val engColor = if (colorEng == Color.Unspecified) MaterialTheme.colorScheme.onSurface else colorEng
    val hinColor = if (colorHin == Color.Unspecified) MaterialTheme.colorScheme.onSurfaceVariant else colorHin
    Column(
        modifier = modifier,
        horizontalAlignment = if (textAlign == TextAlign.Center) Alignment.CenterHorizontally else Alignment.Start
    ) {
        if (hFirst) {
            Text(text = hindi, fontSize = fontSizeHin, fontWeight = fontWeightHin, color = hinColor, textAlign = textAlign, lineHeight = fontSizeHin * 1.2)
            Spacer(modifier = Modifier.height(lineSpacing))
            Text(text = english, fontSize = fontSizeEng, fontWeight = fontWeightEng, color = engColor, textAlign = textAlign, lineHeight = fontSizeEng * 1.2)
        } else {
            Text(text = english, fontSize = fontSizeEng, fontWeight = fontWeightEng, color = engColor, textAlign = textAlign, lineHeight = fontSizeEng * 1.2)
            Spacer(modifier = Modifier.height(lineSpacing))
            Text(text = hindi, fontSize = fontSizeHin, fontWeight = fontWeightHin, color = hinColor, textAlign = textAlign, lineHeight = fontSizeHin * 1.2)
        }
    }
}

// Global Category mapping
data class ServiceCategory(
    val id: String,
    val titleEng: String,
    val titleHin: String,
    val emoji: String,
    val descriptionEng: String,
    val descriptionHin: String,
    val startPrice: Int,
    val bannerUrl: String
)

val CATEGORIES = listOf(
    ServiceCategory("Rajmistri", "Rajmistri (Construction)", "राजमिस्त्री (मकान बनाना)", "🏗️", "House construction, plastering, wall tiles, concrete modeling", "मकान जोड़ाई, प्लास्टर, टाइल्स लगाना एवं ढलाई का काम", 350, "construction"),
    ServiceCategory("Pump Repair", "Motor/Pump Repair", "मोटर पंप सुधार", "🚜", "Borewell motor repairing, starter fixing, line repair", "समरसेबल मोटर सुधार, स्टार्टर वेल्डिंग और पंप का काम", 250, "waterpump"),
    ServiceCategory("Electrician", "Electrician", "बिजली मिस्त्री", "⚡", "House wiring, fan/cooler repairing, meter connections", "घर की वायरिंग, पंखा-कूलर मरम्मत, स्विच और बोर्ड ठीक करना", 180, "electrical"),
    ServiceCategory("Tractor Mechanic", "Tractor/Machine Mechanic", "ट्रैक्टर/मशीन रिपेयर", "🔧", "Tractor engine servicing, cultivator and machine adjustments", "ट्रैक्टर इंजन रिपेयर, कल्टीवेटर और कृषि यंत्रों की मरम्मत", 400, "tractor"),
    ServiceCategory("Plumber", "Plumber", "नल सुधार (प्लंबर)", "🚿", "Pipe fittings, tap leakages, bathroom tank installation", "नल नलसाजी, लीकेज बंद करना, पाइपलाइन और पानी टंकी फिटिंग", 150, "plumbing"),
    ServiceCategory("TV/Mobile Repair", "TV/Dish/Mobile Repair", "टीवी/मोबाइल सुधार", "📡", "DTH satellite tuning, Android faults, screen replacements", "डिश एंटीना सेटिंग, मोबाइल और टीवी की मरम्मत", 120, "electronic"),
    ServiceCategory("Welder/Lohar", "Welder/Lohar", "वेल्डिंग/लोहार", "🔥", "Iron gates fabrication, mesh grills, farm tools sharping", "लोहे के गेट-खिड़की बनाना, वेल्डिंग और लोहारी काम", 220, "welding"),
    ServiceCategory("Carpenter/Painter", "Painter/Carpenter", "बढ़ई/पेन्टर", "🎨", "Wood carvings, doors/tables, wall paint and distempering", "लकड़ी का दरवाजा, सोफा, मेज़ और गृह पुताई का काम", 200, "painting")
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun RozsathiAppContent(viewModel: RozsathiViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()
    val loggedInUser by viewModel.loggedInUser.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                is Screen.Splash -> SplashScreen(viewModel)
                is Screen.Welcome -> WelcomeScreen(viewModel)
                is Screen.Selection -> SelectionScreen(viewModel)
                is Screen.CustomerSignup -> CustomerSignupScreen(viewModel)
                is Screen.CustomerLogin -> CustomerLoginScreen(viewModel)
                is Screen.WorkerSignup -> WorkerSignupScreen(viewModel)
                is Screen.WorkerLogin -> WorkerLoginScreen(viewModel)
                is Screen.CustomerHome -> CustomerHomeScreen(viewModel)
                is Screen.WorkerListing -> WorkerListingScreen(viewModel, (currentScreen as Screen.WorkerListing).category)
                is Screen.WorkerProfile -> WorkerProfileScreen(viewModel, (currentScreen as Screen.WorkerProfile).workerPhone)
                is Screen.ServiceDetail -> ServiceDetailScreen(viewModel, (currentScreen as Screen.ServiceDetail).category, (currentScreen as Screen.ServiceDetail).workerPhone)
                is Screen.BookService -> BookServiceScreen(viewModel, (currentScreen as Screen.BookService).category, (currentScreen as Screen.BookService).workerPhone)
                is Screen.MyRequests -> MyRequestsScreen(viewModel)
                is Screen.WorkerDashboard -> WorkerDashboardScreen(viewModel)
                is Screen.WorkerEditProfile -> WorkerEditProfileScreen(viewModel)
                is Screen.CustomerProfile -> CustomerProfileScreen(viewModel)
            }
        }
    }
}

// ==========================================
// 1. SPLASH SCREEN
// ==========================================
@Composable
fun SplashScreen(viewModel: RozsathiViewModel) {
    var animStarted by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (animStarted) 1.1f else 0.8f,
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "Splash Scale"
    )

    LaunchedEffect(key1 = true) {
        animStarted = true
        delay(2200)
        viewModel.navigateTo(Screen.Welcome)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(scale)
        ) {
            // Elegant Rural Craft Logo Emblem
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(12.dp),
                modifier = Modifier
                    .size(120.dp)
                    .testTag("splash_logo")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🛠️", fontSize = 42.sp)
                        Text(
                            text = "साथी",
                            fontWeight = FontWeight.ExtraBold,
                            color = TealPrimary,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Rozsathi",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 38.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "\"Gaon ka apna Mistri App\"",
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primaryContainer,
                textAlign = TextAlign.Center
            )

            Text(
                text = "\"गांव का अपना मिस्त्री ऐप\"",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primaryContainer,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primaryContainer,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

// ==========================================
// 2. WELCOME SCREEN
// ==========================================
@Composable
fun WelcomeScreen(viewModel: RozsathiViewModel) {
    val context = LocalContext.current
    val isHindi by viewModel.isHindi.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.5f))

        // Large illustration representation
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(220.dp),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🏗️ ⚡ 🚿 🔧 🚜", fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "👷🏽‍♂️🔨🏡", fontSize = 48.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        BilingualText(
            english = "Ghar baithe Mistri bulayein",
            hindi = "घर बैठे मिस्त्री बुलाएं (प्लंबर, बिजली, राजमिस्त्री)",
            isHindiFirst = true,
            fontSizeEng = 20.sp,
            fontSizeHin = 26.sp,
            fontWeightHin = FontWeight.ExtraBold,
            fontWeightEng = FontWeight.Bold,
            colorEng = TealPrimary,
            colorHin = TealPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        BilingualText(
            english = "Plumber, Electrician, Rajmistri and much more nearby.",
            hindi = "ग्राम क्षेत्र का अपना विश्वसनीय नेटवर्क। आज ही संपर्क करें।",
            fontSizeEng = 14.sp,
            fontSizeHin = 13.sp,
            colorEng = MaterialTheme.colorScheme.onSurfaceVariant,
            colorHin = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(0.8f))

        Button(
            onClick = { viewModel.navigateTo(Screen.Selection) },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("welcome_login_register_button"),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Badge, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Customer login & signup", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("ग्राहक रजिस्ट्रेशन और लॉग-इन", fontSize = 12.sp, fontWeight = FontWeight.Normal)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { viewModel.navigateTo(Screen.Selection) },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("welcome_worker_button"),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Engineering, contentDescription = null, tint = TealPrimary)
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Worker login & signup", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                    Text("मिस्त्री रजिस्ट्रेशन और लॉग-इन", fontSize = 12.sp, fontWeight = FontWeight.Normal, color = TealPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Language quick toggle in footer
        TextButton(onClick = { viewModel.toggleLanguage() }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "हिन्दी / English बदलें (Language Toggle)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}


// ==========================================
// 3. LOGIN / SIGNUP SELECTION SCREEN
// ==========================================
@Composable
fun SelectionScreen(viewModel: RozsathiViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
        ) {
            IconButton(onClick = { viewModel.goBack() }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            BilingualText(
                english = "Choose App Mode",
                hindi = "ऐप मोड चुनें",
                fontSizeEng = 18.sp,
                fontSizeHin = 14.sp
            )
        }

        BilingualText(
            english = "Welcome to Rozsathi!",
            hindi = "रोज़साथी ऐप में आपका स्वागत है!",
            fontSizeEng = 22.sp,
            fontSizeHin = 18.sp,
            colorEng = TealPrimary,
            colorHin = TealPrimary,
            fontWeightEng = FontWeight.ExtraBold,
            fontWeightHin = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Are you a customer or a skilled worker?",
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            text = "आप ग्राहक (काम करवाने वाले) हैं या मिस्त्री (काम करने वाले)?",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(30.dp))

        // CUSTOMER CARD
        ElevatedCard(
            onClick = { viewModel.navigateTo(Screen.CustomerSignup) },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .testTag("select_customer_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = SuperWhite),
            elevation = CardDefaults.elevatedCardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(0.7f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = TealPrimaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "👤", fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Customer Mode",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TealPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Book plumbers, electricians, loaders.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "मिस्त्री बुक करें (नल, बिजली, मकान काम)",
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PersonSearch, contentDescription = null, modifier = Modifier.size(36.dp), tint = TealPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // WORKER CARD
        ElevatedCard(
            onClick = { viewModel.navigateTo(Screen.WorkerSignup) },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .testTag("select_worker_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = SuperWhite),
            elevation = CardDefaults.elevatedCardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(0.7f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = AmberTertiaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "🛠️", fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Worker Mode",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmAmberTertiary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Offer services and get booking requests.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "मिस्त्री रजिस्ट्रेशन करें और काम पाएं",
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Engineering, contentDescription = null, modifier = Modifier.size(36.dp), tint = WarmAmberTertiary)
                    }
                }
            }
        }
    }
}

private fun size(dp: Int): Modifier = Modifier.size(dp.dp)

// ==========================================
// 4. CUSTOMER AUTHENTICATION (SIGNUP & LOGIN)
// ==========================================
@Composable
fun CustomerSignupScreen(viewModel: RozsathiViewModel) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    val authError by viewModel.authError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp, bottom = 20.dp)
        ) {
            IconButton(onClick = { viewModel.goBack() }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            BilingualText(
                english = "Customer Registration",
                hindi = "ग्राहक नया रजिस्ट्रेशन",
                fontSizeEng = 18.sp,
                fontSizeHin = 14.sp
            )
        }

        BilingualText(
            english = "Create Customer Profile",
            hindi = "ग्राहक की प्रोफाइल बनाएं",
            fontSizeEng = 24.sp,
            fontSizeHin = 20.sp,
            colorEng = TealPrimary,
            colorHin = TealPrimary,
            fontWeightEng = FontWeight.ExtraBold,
            fontWeightHin = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (authError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = authError ?: "",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 14.sp
                )
            }
        }

        // FULL NAME
        Text(text = "Full Name / पूरा नाम *", fontWeight = FontWeight.Bold, color = TealPrimary, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = { Text("E.g. Ramesh Sahu (रमेश साहू)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cust_name_input"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // MOBILE NUMBER
        Text(text = "Mobile Number / मोबाइल नंबर *", fontWeight = FontWeight.Bold, color = TealPrimary, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.length <= 10) phone = it },
            placeholder = { Text("10 अंकों का फोन नंबर दर्ज करें") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cust_phone_input"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // VILLAGE NAME
        Text(text = "Village Name / गाँव का नाम *", fontWeight = FontWeight.Bold, color = TealPrimary, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = village,
            onValueChange = { village = it },
            placeholder = { Text("गांव और ब्लॉक का नाम लिखें") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cust_village_input"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // CREATE PROFILE BUTTON
        Button(
            onClick = {
                viewModel.authPhone.value = phone
                viewModel.verifyCustomerSignup(name, village)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("cust_register_submit"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Register Profile / रजिस्ट्रेशन पूरा करें", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("प्रोफाइल बनाएं", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ALREADY REGISTERED?
        TextButton(
            onClick = { viewModel.navigateTo(Screen.CustomerLogin) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            BilingualText(
                english = "Already registered? Login here",
                hindi = "पहले से खाता है? यहाँ लॉग-इन करें",
                fontSizeEng = 14.sp,
                fontSizeHin = 13.sp,
                colorEng = TealPrimary,
                colorHin = TealPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CustomerLoginScreen(viewModel: RozsathiViewModel) {
    val authPhone by viewModel.authPhone.collectAsState()
    var inputPhone by remember { mutableStateOf(authPhone) }
    var otpCode by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    val authError by viewModel.authError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp, bottom = 20.dp)
        ) {
            IconButton(onClick = { viewModel.goBack() }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            BilingualText(
                english = "Customer Login",
                hindi = "ग्राहक मोबाइल लॉगिन",
                fontSizeEng = 18.sp,
                fontSizeHin = 14.sp
            )
        }

        BilingualText(
            english = "Login with Mobile",
            hindi = "OTP द्वारा लॉग-इन करें",
            fontSizeEng = 24.sp,
            fontSizeHin = 20.sp,
            colorEng = TealPrimary,
            colorHin = TealPrimary,
            fontWeightEng = FontWeight.ExtraBold,
            fontWeightHin = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (authError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = authError ?: "",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (!otpSent) {
            Text(text = "Mobile Number / मोबाइल नंबर", fontWeight = FontWeight.Bold, color = TealPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = inputPhone,
                onValueChange = { if (it.length <= 10) inputPhone = it },
                placeholder = { Text("E.g. 9876543210") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cust_login_phone"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (inputPhone.length < 10) {
                        viewModel.authError.value = "Kripya valid phone number dalein."
                    } else {
                        viewModel.authPhone.value = inputPhone
                        viewModel.authError.value = null
                        otpSent = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("cust_send_otp_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Send Verification OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("ओटीपी भेजें", fontSize = 12.sp)
                }
            }
        } else {
            // OTP Entry mode
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Test OTP code sent to $inputPhone. Use code: 1234",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "टेस्ट नंबर पर ओटीपी भेजा गया है। कोड कोड दर्ज करें: 1234",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Enter 4-Digit OTP / ओटीपी कोड लिखें", fontWeight = FontWeight.Bold, color = TealPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = otpCode,
                onValueChange = { if (it.length <= 4) otpCode = it },
                placeholder = { Text("E.g. 1234") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cust_login_otp"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.verifyCustomerLogin(otpCode) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("cust_verify_login_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Verify OTP & Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("ओटीपी सत्यापित करें", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = { otpSent = false }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Change Mobile Number / मोबाइल बदलें", color = TealPrimary)
            }
        }
    }
}

// ==========================================
// 5. WORKER AUTHENTICATION (SIGNUP & LOGIN)
// ==========================================
@Composable
fun WorkerSignupScreen(viewModel: RozsathiViewModel) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var experience by remember { mutableFloatStateOf(3f) }
    var description by remember { mutableStateOf("") }

    var selectedCategory by remember { mutableStateOf(CATEGORIES[0].id) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val authError by viewModel.authError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Scrollable column since worker signup has many fields!
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    IconButton(onClick = { viewModel.goBack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    BilingualText(
                        english = "Worker Registration",
                        hindi = "मिस्त्री नया रजिस्ट्रेशन",
                        fontSizeEng = 18.sp,
                        fontSizeHin = 14.sp
                    )
                }

                BilingualText(
                    english = "Skilled Partner Signup",
                    hindi = "मिस्त्री रजिस्ट्रेशन प्रोफाइल",
                    fontSizeEng = 24.sp,
                    fontSizeHin = 20.sp,
                    colorEng = WarmAmberTertiary,
                    colorHin = WarmAmberTertiary,
                    fontWeightEng = FontWeight.ExtraBold,
                    fontWeightHin = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (authError != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = authError ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // name
            item {
                Text(text = "Full Name / पूरा नाम *", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("E.g. Vinod Patel (विनोद पटेल)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("work_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
                )
            }

            // phone
            item {
                Text(text = "Mobile Number / मोबाइल नंबर *", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 10) phone = it },
                    placeholder = { Text("10 अंकों का फोन नंबर दें") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("work_phone_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
                )
            }

            // village
            item {
                Text(text = "Village / Village Address *", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    placeholder = { Text("E.g. Ganiyari village (गांव और जिला)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("work_village_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
                )
            }

            // Category Selection
            item {
                Text(text = "Service Category / मिस्त्री श्रेणी *", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { categoryExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("work_category_dropdown"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors()
                    ) {
                        val currentLabel = CATEGORIES.find { it.id == selectedCategory }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = currentLabel?.let { "${it.emoji} ${it.titleEng} / ${it.titleHin}" } ?: "मिस्त्री काम चुनें", color = Color.Black)
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = WarmAmberTertiary)
                        }
                    }

                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        CATEGORIES.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Row {
                                        Text(cat.emoji + " ", fontSize = 18.sp)
                                        Column {
                                            Text(cat.titleEng, fontWeight = FontWeight.Bold)
                                            Text(cat.titleHin, fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }
                                },
                                onClick = {
                                    selectedCategory = cat.id
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Experience
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Experience (Years) / अनुभव (साल):", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                    Text(text = "${experience.toInt()} Years / साल", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = WarmAmberTertiary)
                }
                Slider(
                    value = experience,
                    onValueChange = { experience = it },
                    valueRange = 1f..30f,
                    colors = SliderDefaults.colors(
                        thumbColor = WarmAmberTertiary,
                        activeTrackColor = WarmAmberTertiary
                    ),
                    modifier = Modifier.testTag("work_experience_slider")
                )
            }

            // description
            item {
                Text(text = "Describe your work / अपने काम की जानकारी *", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("E.g. I do house wiring and inverter connection. (मैं घर की पाइप, वायरिंग और जनरेटर सेट आदि सुधारता हूँ।)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("work_desc_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
                )
            }

            // SUBMIT DESIGN CONTROL
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        viewModel.authPhone.value = phone
                        viewModel.verifyWorkerSignup(name, village, selectedCategory, experience.toInt(), description)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("work_register_submit"),
                    colors = ButtonDefaults.buttonColors(containerColor = WarmAmberTertiary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Create Worker Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("प्रोफाइल बनाएं", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = { viewModel.navigateTo(Screen.WorkerLogin) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    BilingualText(
                        english = "Already Registered? Login here",
                        hindi = "पहले से खाता है? यहाँ लॉग-इन करें",
                        fontSizeEng = 14.sp,
                        fontSizeHin = 13.sp,
                        colorEng = WarmAmberTertiary,
                        colorHin = WarmAmberTertiary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
fun WorkerLoginScreen(viewModel: RozsathiViewModel) {
    val authPhone by viewModel.authPhone.collectAsState()
    var inputPhone by remember { mutableStateOf(authPhone) }
    var otpCode by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    val authError by viewModel.authError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp, bottom = 20.dp)
        ) {
            IconButton(onClick = { viewModel.goBack() }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            BilingualText(
                english = "Worker Login",
                hindi = "मिस्त्री मोबाइल लॉगिन",
                fontSizeEng = 18.sp,
                fontSizeHin = 14.sp
            )
        }

        BilingualText(
            english = "Partner Login",
            hindi = "मिस्त्री लॉगिन",
            fontSizeEng = 24.sp,
            fontSizeHin = 20.sp,
            colorEng = WarmAmberTertiary,
            colorHin = WarmAmberTertiary,
            fontWeightEng = FontWeight.ExtraBold,
            fontWeightHin = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (authError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = authError ?: "",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (!otpSent) {
            Text(text = "Mobile Number / मोबाइल नंबर", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = inputPhone,
                onValueChange = { if (it.length <= 10) inputPhone = it },
                placeholder = { Text("E.g. 9876543210 (आपका मोबाइल)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("work_login_phone_input"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (inputPhone.length < 10) {
                        viewModel.authError.value = "Kripya valid phone number dalein."
                    } else {
                        viewModel.authPhone.value = inputPhone
                        viewModel.authError.value = null
                        otpSent = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("work_login_otp_send_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = WarmAmberTertiary)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Send Verification OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("ओटीपी भेजें", fontSize = 12.sp)
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Verify with code: 1234",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "लॉगिन करने के लिए '1234' कोड का उपयोग करें।",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Enter OTP / ओटीपी दर्ज करें", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = otpCode,
                onValueChange = { if (it.length <= 4) otpCode = it },
                placeholder = { Text("E.g. 1234") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("work_login_otp_entry"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.verifyWorkerLogin(otpCode) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("work_login_verify_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = WarmAmberTertiary)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Verify OTP & Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("सत्यापित करें", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = { otpSent = false }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Change Mobile / नंबर बदलें", color = WarmAmberTertiary)
            }
        }
    }
}

// ==========================================
// 6. CUSTOMER HOME SCREEN
// ==========================================
@Composable
fun CustomerHomeScreen(viewModel: RozsathiViewModel) {
    val user by viewModel.loggedInUser.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()

    Scaffold(
        bottomBar = {
            CustomerBottomNavigation(viewModel, activeTab = "Home")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Top Section Greeting
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(0.7f)) {
                    Text(
                        text = "📍 Pipariya Village (पिपिरिया गाँव)",
                        fontSize = 14.sp,
                        color = TealPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Namaste, ${user?.name ?: "Guest"} 👋",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TealPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "नमस्ते, ${user?.name ?: "मेहमान"} 👋",
                        fontSize = 15.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Small language toggle at top
                IconButton(
                    onClick = { viewModel.toggleLanguage() },
                    modifier = Modifier.background(TealPrimaryContainer, CircleShape)
                ) {
                    Icon(Icons.Filled.Language, contentDescription = "Language", tint = TealPrimary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tagline banner
            Card(
                colors = CardDefaults.cardColors(containerColor = TealPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(0.75f)) {
                        Text(
                            text = "Rozsathi: Gaon ka apna Mistri",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "घर बैठे मिस्त्री बुलाएं, समय बचाएं!",
                            color = TealPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = "👷🏽‍♂️💼", fontSize = 36.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subtitle categories header
            BilingualText(
                english = "Village Special Services",
                hindi = "गाँव के विशेष मिस्त्री श्रेणियां",
                fontSizeEng = 18.sp,
                fontSizeHin = 16.sp,
                colorEng = TealPrimary,
                colorHin = TealPrimary,
                fontWeightEng = FontWeight.ExtraBold,
                fontWeightHin = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Grid Categories list 8
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("categories_grid"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CATEGORIES) { cat ->
                    Card(
                        onClick = { viewModel.selectCategory(cat.id) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SuperWhite),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Circle frame for emoji
                            Surface(
                                shape = CircleShape,
                                color = TealPrimaryContainer.copy(alpha = 0.4f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(text = cat.emoji, fontSize = 24.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = cat.titleEng,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = cat.titleHin,
                                fontSize = 11.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. WORKER LISTING SCREEN
// ==========================================
@Composable
fun WorkerListingScreen(viewModel: RozsathiViewModel, category: String) {
    val workers by viewModel.workersInSelectedCategory.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()

    val catDetails = CATEGORIES.find { it.id == category } ?: CATEGORIES[0]

    Scaffold(
        bottomBar = {
            CustomerBottomNavigation(viewModel, activeTab = "Home")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                IconButton(onClick = { viewModel.goBack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                BilingualText(
                    english = "${catDetails.titleEng} Partners",
                    hindi = "${catDetails.titleHin} सूची",
                    fontSizeEng = 18.sp,
                    fontSizeHin = 14.sp,
                    fontWeightEng = FontWeight.ExtraBold
                )
            }

            // Category card price description
            Card(
                colors = CardDefaults.cardColors(containerColor = TealSecondaryContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = catDetails.emoji, fontSize = 34.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Starting Price / शुरूआती खर्च: ₹${catDetails.startPrice}/h",
                            fontWeight = FontWeight.ExtraBold,
                            color = TealPrimary
                        )
                        Text(
                            text = if (isHindi) catDetails.descriptionHin else catDetails.descriptionEng,
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BilingualText(
                english = "Available Workers",
                hindi = "उपलब्ध मिस्त्री भाई",
                fontSizeEng = 16.sp,
                fontSizeHin = 14.sp,
                fontWeightEng = FontWeight.Bold,
                colorEng = TealPrimary,
                colorHin = TealPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (workers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "❌ 👷🏽‍♂️", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No workers registered in this village category yet.",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "इस श्रेणी में अभी कोई मिस्त्री पंजीकृत नहीं हैं।",
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worker_list_column"),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(workers) { worker ->
                        ElevatedCard(
                            onClick = { viewModel.navigateTo(Screen.WorkerProfile(worker.phone)) },
                            colors = CardDefaults.elevatedCardColors(containerColor = SuperWhite),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.elevatedCardElevation(2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Worker avatar matching category
                                        Surface(
                                            shape = CircleShape,
                                            color = TealPrimaryContainer,
                                            modifier = Modifier.size(52.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(text = "👷🏽‍♂️", fontSize = 28.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = worker.name,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 16.sp
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    Icons.Filled.Verified,
                                                    contentDescription = "Verified",
                                                    tint = TealPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(
                                                text = "📍 ${worker.villageAddress}",
                                                fontSize = 13.sp,
                                                color = Color.Gray
                                            )
                                            Text(
                                                text = "Experience: ${worker.experienceYears} Years / ${worker.experienceYears} साल अनुभव",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TealSecondary
                                            )
                                        }
                                    }

                                    // Online status badge
                                    StatusBadge(isOnline = worker.isOnline)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Divider line
                                HorizontalDivider(color = Color(0xFFF0F0F0))

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.navigateTo(Screen.WorkerProfile(worker.phone)) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("btn_view_profile_${worker.phone}"),
                                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("View Profile", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("प्रोफाइल देखें", fontSize = 10.sp)
                                        }
                                    }

                                    Button(
                                        onClick = { viewModel.navigateTo(Screen.ServiceDetail(category, worker.phone)) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                        modifier = Modifier
                                            .weight(1.1f)
                                            .height(48.dp)
                                            .testTag("btn_book_now_${worker.phone}")
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Book Now", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("अभी बुक करें", fontSize = 10.sp)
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
}

@Composable
fun StatusBadge(isOnline: Boolean) {
    val bg = if (isOnline) Color(0xFFE2F6F1) else Color(0xFFFFECEB)
    val textC = if (isOnline) Color(0xFF007A65) else Color(0xFFCE3636)
    val textLabel = if (isOnline) "🟢 Online" else "🔴 Offline"

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = Modifier.padding(2.dp)
    ) {
        Text(
            text = textLabel,
            color = textC,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// ==========================================
// 8. WORKER PROFILE SCREEN
// ==========================================
@Composable
fun WorkerProfileScreen(viewModel: RozsathiViewModel, workerPhone: String) {
    val context = LocalContext.current
    var workerProfile by remember { mutableStateOf<UserEntity?>(null) }

    LaunchedEffect(key1 = workerPhone) {
        workerProfile = viewModel.getUserByPhone(workerPhone)
    }

    val worker = workerProfile
    val catDetails = CATEGORIES.find { it.id == markerCategory(worker?.category) } ?: CATEGORIES[0]

    Scaffold(
        bottomBar = {
            CustomerBottomNavigation(viewModel, activeTab = "Home")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                IconButton(onClick = { viewModel.goBack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                BilingualText(
                    english = "Worker Profile",
                    hindi = "मिस्त्री भाई का प्रोफाइल",
                    fontSizeEng = 18.sp,
                    fontSizeHin = 14.sp
                )
            }

            if (worker == null) {
                CircularProgressIndicator()
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SuperWhite),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Double circular image avatar
                                Surface(
                                    shape = CircleShape,
                                    color = TealPrimaryContainer,
                                    modifier = Modifier.size(90.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "👷🏽‍♂️", fontSize = 52.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = worker.name,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TealPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.Filled.Verified,
                                        contentDescription = "Verified Master",
                                        tint = TealPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Text(
                                    text = "📍 ${worker.villageAddress}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Status indicator
                                StatusBadge(isOnline = worker.isOnline)

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = catDetails.emoji, fontSize = 24.sp)
                                        Text(text = worker.category, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(text = "Category", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "⭐ 4.9", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = WarmAmberTertiary)
                                        Text(text = "Rating", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "${worker.experienceYears} साल", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TealPrimary)
                                        Text(text = "Experience", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }

                    // About Worker section
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SuperWhite),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                BilingualText(
                                    english = "About Worker",
                                    hindi = "मिस्त्री के बारे में जानकारी",
                                    fontSizeEng = 15.sp,
                                    fontSizeHin = 13.sp,
                                    colorEng = TealPrimary,
                                    colorHin = TealPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = worker.description,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Mobile call warning direct calling
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = AmberTertiaryContainer.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "📞", fontSize = 26.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = "Direct Calling Enabled", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmAmberTertiary)
                                    Text(text = "नि:शुल्क सीधी बात! मिस्त्री भाई से सीधे बात करें व समस्या बताएं।", fontSize = 11.sp, color = Color.DarkGray)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Buttons Call Worker and Book Now
                Card(
                    colors = CardDefaults.cardColors(containerColor = SuperWhite),
                    elevation = CardDefaults.cardElevation(8.dp),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Outlined direct call button
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${worker.phone}")
                                }
                                context.startActivity(intent)
                                Toast.makeText(context, "Direct call initiated... (सीधी कॉल शुरू)", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("btn_call_worker"),
                            colors = ButtonDefaults.outlinedButtonColors()
                        ) {
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = OrangeActive)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Call Worker", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OrangeActive)
                                Text("फ़ोन करें", fontSize = 11.sp, color = OrangeActive)
                            }
                        }

                        // Primary Book Now
                        Button(
                            onClick = { viewModel.navigateTo(Screen.ServiceDetail(catDetails.id, worker.phone)) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(56.dp)
                                .testTag("btn_book_worker")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Book Now", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("अभी बुक करें", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

val OrangeActive = Color(0xFFC75500)

private fun markerCategory(cat: String?): String {
    return cat ?: "Electrician"
}

// ==========================================
// 9. SERVICE DETAIL SCREEN
// ==========================================
@Composable
fun ServiceDetailScreen(viewModel: RozsathiViewModel, category: String, workerPhone: String) {
    var workerProfile by remember { mutableStateOf<UserEntity?>(null) }
    val isHindi by viewModel.isHindi.collectAsState()

    LaunchedEffect(key1 = workerPhone) {
        workerProfile = viewModel.getUserByPhone(workerPhone)
    }

    val worker = workerProfile
    val catDetails = CATEGORIES.find { it.id == category } ?: CATEGORIES[0]

    Scaffold(
        bottomBar = {
            CustomerBottomNavigation(viewModel, activeTab = "Home")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                IconButton(onClick = { viewModel.goBack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                BilingualText(
                    english = "Service Price Detail",
                    hindi = "सेवा विवरण व अनुमानित खर्च",
                    fontSizeEng = 18.sp,
                    fontSizeHin = 14.sp
                )
            }

            if (worker == null) {
                CircularProgressIndicator()
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Huge image and Category Banner
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = SuperWhite),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(TealPrimaryContainer, TealSecondaryContainer)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "👷🏽‍♂️ House Work 👷🏽‍♂️", fontSize = 16.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = catDetails.emoji, fontSize = 60.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = catDetails.titleEng, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TealPrimary)
                                }
                            }
                        }
                    }

                    // Price Chart Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SuperWhite),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                BilingualText(
                                    english = "Estimated Cost",
                                    hindi = "अनुमानित खर्च विवरण",
                                    fontSizeEng = 16.sp,
                                    fontSizeHin = 14.sp,
                                    colorEng = TealPrimary,
                                    colorHin = TealPrimary
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Starting Price / शुरूआती खर्च", fontWeight = FontWeight.Medium)
                                    Text(text = "₹${catDetails.startPrice} / Hour (घंटा)", fontWeight = FontWeight.ExtraBold, color = TealPrimary)
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = Color(0xFFEEEEEE))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Visit Charge / मिस्त्री आने का किराया", fontWeight = FontWeight.Medium)
                                    Text(text = "₹50 (गाँव क्षेत्र का तय)", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Note: final prices can be negotiated directly on phone with worker. (नोट: अन्तिम काम की रकम मिस्त्री भाई से फ़ोन पर सीधे बातचीत करके कम-ज़्यादा कर लें।)",
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(10.dp),
                                        color = TealSecondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Provider Card Details
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SuperWhite),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = TealPrimaryContainer,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "👷🏽‍♂️", fontSize = 24.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = worker.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(text = "Verified Rozsathi Agent | 📍 ${worker.villageAddress}", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action buttons
                Card(
                    colors = CardDefaults.cardColors(containerColor = SuperWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val context = LocalContext.current
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${worker.phone}")
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("detail_call_now"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = OrangeActive)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                textBold(text = "Call Worker", color = OrangeActive)
                                Text(text = "फ़ोन करें", fontSize = 11.sp, color = OrangeActive)
                            }
                        }

                        Button(
                            onClick = { viewModel.navigateTo(Screen.BookService(category, worker.phone)) },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(56.dp)
                                .testTag("detail_book_now"),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Book Service", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = "काम पक्का करें", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun textBold(text: String, color: Color) {
    Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
}

// ==========================================
// 10. BOOK SERVICE SCREEN (FORM)
// ==========================================
@Composable
fun BookServiceScreen(viewModel: RozsathiViewModel, category: String, workerPhone: String) {
    var workerProfile by remember { mutableStateOf<UserEntity?>(null) }
    val isHindi by viewModel.isHindi.collectAsState()

    LaunchedEffect(key1 = workerPhone) {
        workerProfile = viewModel.getUserByPhone(workerPhone)
    }

    val worker = workerProfile

    // Form states
    var problemDesc by remember { mutableStateOf("") }
    var userAddress by remember { mutableStateOf("") }
    var bookingDate by remember { mutableStateOf("28-May-2026") }
    var bookingTime by remember { mutableStateOf("11:00 AM") }
    var problemPhotoAttached by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            CustomerBottomNavigation(viewModel, activeTab = "Home")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                IconButton(onClick = { viewModel.goBack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                BilingualText(
                    english = "Confirm Request",
                    hindi = "मिस्त्री बुकिंग फॉर्म",
                    fontSizeEng = 18.sp,
                    fontSizeHin = 14.sp
                )
            }

            if (worker == null) {
                CircularProgressIndicator()
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Summary target card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = TealSecondaryContainer.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "👷🏽‍♂️", fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = "Booking: ${worker.name}", fontWeight = FontWeight.Bold)
                                    Text(text = "Category: ${worker.category} | 📍 ${worker.villageAddress}", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                    // Problem description input
                    item {
                        Text(text = "Describe your problem / समस्या का विवरण लिखें *", fontWeight = FontWeight.Bold, color = TealPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = problemDesc,
                            onValueChange = { problemDesc = it },
                            placeholder = { Text("E.g. Pipe tap is leaking, or board switch is not working (नल से पानी रिस रहा है, नया नल भी लगाना है)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .testTag("book_problem_input"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
                        )
                    }

                    // Upload problem photo simulation
                    item {
                        Text(text = "Upload Problem Photo / समस्या की फ़ोटो (Optional)", fontWeight = FontWeight.Bold, color = TealPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = {
                                problemPhotoAttached = !problemPhotoAttached
                                Toast.makeText(context, "Photo attached successfully (फ़ोटो जोड़ा गया!)", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("book_photo_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = TealPrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (problemPhotoAttached) "✔️ Photo Attached / फ़ोटो जोड़ी गई" else "Attach Photo from Mobile / गैलरी से फ़ोटो चुनें",
                                    color = TealPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Booking Address Input
                    item {
                        Text(text = "Home Address / काम होने का पता लिखें *", fontWeight = FontWeight.Bold, color = TealPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = userAddress,
                            onValueChange = { userAddress = it },
                            placeholder = { Text("E.g. House No 42, Ganiyari chawk, near temple (मकान नंबर, मंदिर के पास, गाँव का नाम)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("book_address_input"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
                        )
                    }

                    // Choose Date/Time Column Simulators
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Date / तारीख *", fontWeight = FontWeight.Bold, color = TealPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = {
                                        bookingDate = "29-May-2026"
                                        Toast.makeText(context, "Tomorrow selected! (कल की तिथि चुनी गई)", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("book_date_picker")
                                ) {
                                    Text(text = bookingDate, color = Color.Black)
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Time / समय *", fontWeight = FontWeight.Bold, color = TealPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = {
                                        bookingTime = "02:00 PM"
                                        Toast.makeText(context, "Afternoon time set! (दोपहर का समय)", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("book_time_picker")
                                ) {
                                    Text(text = bookingTime, color = Color.Black)
                                }
                            }
                        }
                    }

                    // Bottom Submit Booking request button
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (problemDesc.isBlank() || userAddress.isBlank()) {
                                    Toast.makeText(context, "Validation fails: Fill problem and Address! (विवरण और पता दर्ज करें)", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.createBooking(
                                        workerPhone = worker.phone,
                                        workerName = worker.name,
                                        category = worker.category,
                                        problemDescription = problemDesc,
                                        address = userAddress,
                                        date = bookingDate,
                                        time = bookingTime
                                    )
                                    Toast.makeText(context, "Booking requested! (बुकिंग की मांग भेजी गई)", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("book_submit_request"),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Submit Request / काम पक्का करें", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("मिस्त्री को बुलावा भेजें", fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// 11. MY REQUESTS SCREEN (CUSTOMER VIEW)
// ==========================================
@Composable
fun MyRequestsScreen(viewModel: RozsathiViewModel) {
    val bookings by viewModel.customerBookings.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()

    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            CustomerBottomNavigation(viewModel, activeTab = "Requests")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
            ) {
                BilingualText(
                    english = "My Booking Requests",
                    hindi = "मेरी मिस्त्री बुकिंग सूची",
                    fontSizeEng = 22.sp,
                    fontSizeHin = 18.sp,
                    colorEng = TealPrimary,
                    colorHin = TealPrimary,
                    fontWeightEng = FontWeight.ExtraBold
                )
            }

            if (bookings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "📋🍃", fontSize = 52.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No booking history found.",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "आपने अभी तक कोई मिस्त्री भाई बुक नहीं किया है।",
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("customer_bookings_list"),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(bookings) { booking ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SuperWhite),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = booking.workerName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TealPrimary)
                                        Text(text = "Category: ${booking.workerCategory}", fontSize = 13.sp, color = Color.Gray)
                                    }

                                    // Status Badge mapping
                                    BookingStatusBadge(status = booking.status)
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = Color(0xFFF9F9F9))
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(16.dp), tint = TealSecondary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Problem: ${booking.problemDescription}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Scheduled: ${booking.bookingDate} at ${booking.bookingTime}",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            val dialUri = Uri.parse("tel:${booking.workerPhone}")
                                            val i = Intent(Intent.ACTION_DIAL, dialUri)
                                            context.startActivity(i)
                                        },
                                        colors = ButtonDefaults.textButtonColors(contentColor = OrangeActive)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(text = "Call Worker / फ़ोन करें", fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    if (booking.status != "COMPLETED") {
                                        Button(
                                            onClick = { viewModel.completeBooking(booking.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = TealSecondaryContainer, contentColor = TealSecondary),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Text(text = "Mark Done / काम पूरा", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
}

@Composable
fun BookingStatusBadge(status: String) {
    val bg = when (status) {
        "PENDING" -> Color(0xFFFFF9E6)
        "ASSIGNED" -> Color(0xFFE3F2FD)
        else -> Color(0xFFE8F5E9)
    }

    val textC = when (status) {
        "PENDING" -> Color(0xFFAB6600)
        "ASSIGNED" -> Color(0xFF0F56B3)
        else -> Color(0xFF2E7D32)
    }

    val label = when (status) {
        "PENDING" -> "Pending / बाकी है"
        "ASSIGNED" -> "Assigned / मिस्त्री आ रहा है"
        else -> "Completed / पूरा हुआ"
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Text(
            text = label,
            color = textC,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// ==========================================
// 12. WORKER DASHBOARD SCREEN
// ==========================================
@Composable
fun WorkerDashboardScreen(viewModel: RozsathiViewModel) {
    val user by viewModel.loggedInUser.collectAsState()
    val orders by viewModel.workerBookings.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()

    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            WorkerBottomNavigation(viewModel, activeTab = "Dashboard")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Dashboard header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(0.7f)) {
                    Text(
                        text = "Ramnam, Partner!",
                        fontSize = 14.sp,
                        color = WarmAmberTertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user?.name ?: "Expert Agent",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = WarmAmberTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "मिस्त्री भाई का डैशबोर्ड 🛠️",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleLanguage() },
                    modifier = Modifier.background(AmberTertiaryContainer, CircleShape)
                ) {
                    Icon(Icons.Filled.Language, contentDescription = "Language", tint = WarmAmberTertiary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Online Offline Toggle Switch Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (user?.isOnline == true) Color(0xFFE2F6F1) else Color(0xFFFFECEB)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        BilingualText(
                            english = if (user?.isOnline == true) "Work Status: ONLINE" else "Work Status: OFFLINE",
                            hindi = if (user?.isOnline == true) "काम पर हूँ (बुकिंग चालू)" else "छुट्टी पर हूँ (आज बंद है)",
                            fontSizeEng = 15.sp,
                            fontSizeHin = 13.sp,
                            colorEng = if (user?.isOnline == true) Color(0xFF005A49) else Color(0xFF7A1C1C),
                            colorHin = if (user?.isOnline == true) Color(0xFF005A49) else Color(0xFF7A1C1C)
                        )
                    }

                    Switch(
                        checked = user?.isOnline ?: true,
                        onCheckedChange = { viewModel.toggleWorkerAvailability(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = TealPrimary,
                            uncheckedThumbColor = Color.DarkGray,
                            uncheckedTrackColor = Color.LightGray
                        ),
                        modifier = Modifier.testTag("worker_availability_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats row cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperWhite),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Total Jobs / कुल", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(text = "${orders.size}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = WarmAmberTertiary)
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperWhite),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Completed / पूर्ण", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(text = "${orders.count { it.status == "COMPLETED" }}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TealPrimary)
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperWhite),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Incoming / नये", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(text = "${orders.count { it.status == "PENDING" }}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = OrangeActive)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Booking Requests Header
            BilingualText(
                english = "Incoming Bookings",
                hindi = "ग्राहक बुकिंग अनुरोध",
                fontSizeEng = 18.sp,
                fontSizeHin = 14.sp,
                colorEng = WarmAmberTertiary,
                colorHin = WarmAmberTertiary,
                fontWeightEng = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (orders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🚜🏡", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No customer has ordered you yet.",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "आपको अभी कोई कार्य अनुरोध प्राप्त नहीं हुआ है।",
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("worker_orders_list"),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(orders) { order ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SuperWhite),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = order.customerName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(text = "📍 ${order.bookingAddress}", fontSize = 12.sp, color = Color.Gray)
                                    }

                                    BookingStatusBadge(status = order.status)
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Problem/विवरण: " + order.problemDescription,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "📅 Required on: ${order.bookingDate} at ${order.bookingTime}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (order.status == "PENDING") {
                                        Button(
                                            onClick = { viewModel.handleRequestAction(order.id, accept = false) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFECEB), contentColor = Color.Red),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(40.dp)
                                        ) {
                                            Text("Reject / मना करें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = { viewModel.handleRequestAction(order.id, accept = true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1.1f).height(40.dp)
                                        ) {
                                            Text("Accept / स्वीकार", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else if (order.status == "ASSIGNED") {
                                        // Active call client button
                                        Button(
                                            onClick = {
                                                val i = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.customerPhone}"))
                                                context.startActivity(i)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFDCC4), contentColor = WarmAmberTertiary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(40.dp)
                                        ) {
                                            Text(text = "📞 Call / ग्राहक को फ़ोन", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = { viewModel.completeBooking(order.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(40.dp)
                                        ) {
                                            Text("Complete / काम पूरा", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        // Completed message
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFE8F5E9),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "✔️ Job Completed successfully (काम पूरा हो चुका है।)",
                                                fontSize = 11.sp,
                                                color = Color(0xFF2E7D32),
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(10.dp)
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
}

// ==========================================
// 13. WORKER EDIT PROFILE SCREEN
// ==========================================
@Composable
fun WorkerEditProfileScreen(viewModel: RozsathiViewModel) {
    val user by viewModel.loggedInUser.collectAsState()

    var name by remember { mutableStateOf(user?.name ?: "") }
    var village by remember { mutableStateOf(user?.villageAddress ?: "") }
    var experience by remember { mutableFloatStateOf(user?.experienceYears?.toFloat() ?: 3f) }
    var description by remember { mutableStateOf(user?.description ?: "") }
    var category by remember { mutableStateOf(user?.category ?: "Electrician") }

    Scaffold(
        bottomBar = {
            WorkerBottomNavigation(viewModel, activeTab = "Profile")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                IconButton(onClick = { viewModel.goBack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                BilingualText(
                    english = "Edit Profile",
                    hindi = "मेरी मिस्त्री प्रोफाइल बदलाव",
                    fontSizeEng = 18.sp,
                    fontSizeHin = 14.sp
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(text = "Full Name / पूरा नाम *", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth().testTag("edit_work_name"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
                    )
                }

                item {
                    Text(text = "Village / गाँव का नाम *", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                    OutlinedTextField(
                        value = village,
                        onValueChange = { village = it },
                        modifier = Modifier.fillMaxWidth().testTag("edit_work_village"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
                    )
                }

                item {
                    Text(text = "Experience (Years) / अनुभव: ${experience.toInt()} Years", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                    Slider(
                        value = experience,
                        onValueChange = { experience = it },
                        valueRange = 1f..32f,
                        colors = SliderDefaults.colors(
                            thumbColor = WarmAmberTertiary,
                            activeTrackColor = WarmAmberTertiary
                        ),
                        modifier = Modifier.testTag("edit_work_exp")
                    )
                }

                item {
                    Text(text = "Work Category / मिस्त्री काम श्रेणी", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        placeholder = { Text("E.g. Electrician") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
                    )
                }

                item {
                    Text(text = "About your skill / काम का ब्यौरा लिखें", fontWeight = FontWeight.Bold, color = WarmAmberTertiary)
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarmAmberTertiary)
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.updateWorkerProfile(name, village, experience.toInt(), description, category) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("edit_work_submit"),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmAmberTertiary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Save Profile / बदलाव सुरक्षित करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 14. CUSTOMER PROFILE SCREEN
// ==========================================
@Composable
fun CustomerProfileScreen(viewModel: RozsathiViewModel) {
    val user by viewModel.loggedInUser.collectAsState()

    var name by remember { mutableStateOf(user?.name ?: "") }
    var village by remember { mutableStateOf(user?.villageAddress ?: "") }

    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            CustomerBottomNavigation(viewModel, activeTab = "Profile")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "My Customer Profile / ग्राहक प्रोफाइल",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TealPrimary,
                modifier = Modifier.padding(top = 16.dp, bottom = 20.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SuperWhite),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Phone Number / मोबाइल नंबर", fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(text = user?.phone ?: "Not registered", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = "Your Full Name / पूरा नाम", fontWeight = FontWeight.Bold, color = TealPrimary)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth().testTag("cust_profile_name"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Village Name / गाँव का नाम", fontWeight = FontWeight.Bold, color = TealPrimary)
                    OutlinedTextField(
                        value = village,
                        onValueChange = { village = it },
                        modifier = Modifier.fillMaxWidth().testTag("cust_profile_village"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.updateCustomerProfile(name, village)
                            Toast.makeText(context, "Profile Saved! (सुरक्षित हो गया)", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Save changes / बदलाव सुरक्षित करें", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Languages change help supports
            Card(
                colors = CardDefaults.cardColors(containerColor = SuperWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleLanguage() }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = TealPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Change Language / भाषा बदलें", fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Filled.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp))
                    }

                    HorizontalDivider(color = Color(0xFFFFFBFE))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                Toast.makeText(context, "Rozsathi Help team is calling... (सहायता समूह कॉल)", Toast.LENGTH_LONG).show()
                                val helpDial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1800 village help"))
                                context.startActivity(helpDial)
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = TealPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Help & Support / सहायता और सपोर्ट कॉल", fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp), tint = TealPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Logout BUTTON
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFECEB), contentColor = Color.Red),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("cust_logout"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ExitToApp, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Logout Session", fontWeight = FontWeight.Bold)
                        Text(text = "लॉग-आउट करें", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// CUSTOMER NAVIGATION BAR
// ==========================================
@Composable
fun CustomerBottomNavigation(viewModel: RozsathiViewModel, activeTab: String) {
    val context = LocalContext.current
    NavigationBar(
        containerColor = SuperWhite,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = activeTab == "Home",
            onClick = { viewModel.navigateTo(Screen.CustomerHome) },
            modifier = Modifier.testTag("nav_cust_home"),
            icon = { Icon(if (activeTab == "Home") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("मुख्य", fontSize = 9.sp)
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = TealPrimaryContainer
            )
        )

        NavigationBarItem(
            selected = activeTab == "Requests",
            onClick = { viewModel.navigateTo(Screen.MyRequests) },
            modifier = Modifier.testTag("nav_cust_requests"),
            icon = { Icon(if (activeTab == "Requests") Icons.Filled.ListAlt else Icons.Outlined.ListAlt, contentDescription = "Requests") },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Bookings", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("ऑर्डर", fontSize = 9.sp)
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = TealPrimaryContainer
            )
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                // Mimic alert message
                Toast.makeText(context, "No new notifications (कोई नई सूचना नहीं है)", Toast.LENGTH_SHORT).show()
            },
            icon = { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications") },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Notifs", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("सूचना", fontSize = 9.sp)
                }
            }
        )

        NavigationBarItem(
            selected = activeTab == "Profile",
            onClick = { viewModel.navigateTo(Screen.CustomerProfile) },
            modifier = Modifier.testTag("nav_cust_profile"),
            icon = { Icon(if (activeTab == "Profile") Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle, contentDescription = "Profile") },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("मेरी सेटिंग", fontSize = 9.sp)
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = TealPrimaryContainer
            )
        )
    }
}

// ==========================================
// WORKER NAVIGATION BAR
// ==========================================
@Composable
fun WorkerBottomNavigation(viewModel: RozsathiViewModel, activeTab: String) {
    NavigationBar(
        containerColor = SuperWhite,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = activeTab == "Dashboard",
            onClick = { viewModel.navigateTo(Screen.WorkerDashboard) },
            modifier = Modifier.testTag("nav_work_home"),
            icon = { Icon(if (activeTab == "Dashboard") Icons.Filled.Dashboard else Icons.Outlined.Dashboard, contentDescription = "Dashboard") },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("मुख्य पेज", fontSize = 9.sp)
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = WarmAmberTertiary,
                selectedTextColor = WarmAmberTertiary,
                indicatorColor = AmberTertiaryContainer
            )
        )

        NavigationBarItem(
            selected = activeTab == "Requests",
            onClick = { viewModel.navigateTo(Screen.WorkerDashboard) }, // dashboard lists requests
            modifier = Modifier.testTag("nav_work_requests"),
            icon = { Icon(Icons.Filled.FactCheck, contentDescription = "Requests") },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Requests", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("ऑर्डर कार्य", fontSize = 9.sp)
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = WarmAmberTertiary,
                selectedTextColor = WarmAmberTertiary,
                indicatorColor = AmberTertiaryContainer
            )
        )

        NavigationBarItem(
            selected = activeTab == "Profile",
            onClick = { viewModel.navigateTo(Screen.WorkerEditProfile) },
            modifier = Modifier.testTag("nav_work_profile"),
            icon = { Icon(if (activeTab == "Profile") Icons.Filled.Portrait else Icons.Outlined.Portrait, contentDescription = "Profile") },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("मेरी सूचना", fontSize = 9.sp)
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = WarmAmberTertiary,
                selectedTextColor = WarmAmberTertiary,
                indicatorColor = AmberTertiaryContainer
            )
        )

        NavigationBarItem(
            selected = false,
            onClick = { viewModel.logout() },
            icon = { Icon(Icons.Filled.Logout, contentDescription = "Logout") },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Logout", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("बाहर जाएं", fontSize = 9.sp)
                }
            }
        )
    }
}
