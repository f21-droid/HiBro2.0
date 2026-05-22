package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            MyApplicationTheme(darkTheme = viewModel.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        bottomBar = {
            BottomNavigationBar(
                currentTab = viewModel.currentTab,
                onTabSelected = { viewModel.currentTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = viewModel.currentTab,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(250)) + slideInHorizontally(
                        initialOffsetX = { if (targetState == "hub") -300 else 300 },
                        animationSpec = tween(250)
                    )).togetherWith(
                        fadeOut(animationSpec = tween(150)) + slideOutHorizontally(
                            targetOffsetX = { if (targetState == "hub") 300 else -300 },
                            animationSpec = tween(150)
                        )
                    )
                },
                label = "TabTransition"
            ) { targetTab ->
                when (targetTab) {
                    "hub" -> HiBroHubScreen(viewModel)
                    "chats" -> CozyChatsScreen(viewModel)
                    "workbench" -> HardwareWorkbenchScreen(viewModel)
                    "widgets" -> WorkspaceWidgetsScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(currentTab: String, onTabSelected: (String) -> Unit) {
    val isDark = isSystemInDarkTheme()
    val navBorderColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape
                )
                .border(
                    1.dp,
                    navBorderColor,
                    CircleShape
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomNavItem(
                selected = currentTab == "hub",
                onClick = { onTabSelected("hub") },
                icon = Icons.Default.Home,
                label = "HUB"
            )
            CustomNavItem(
                selected = currentTab == "chats",
                onClick = { onTabSelected("chats") },
                icon = Icons.Default.Forum,
                label = "CHATS"
            )
            CustomNavItem(
                selected = currentTab == "workbench",
                onClick = { onTabSelected("workbench") },
                icon = Icons.Default.Construction,
                label = "WORKBENCH"
            )
            CustomNavItem(
                selected = currentTab == "widgets",
                onClick = { onTabSelected("widgets") },
                icon = Icons.Default.Apps,
                label = "WORKSPACE"
            )
        }
    }
}

@Composable
fun RowScope.CustomNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(width = 12.dp, height = 3.dp)
                    .background(CyberGreen, CircleShape)
            )
            Spacer(modifier = Modifier.height(2.dp))
        } else {
            Spacer(modifier = Modifier.height(5.dp))
        }
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) CyberGreen else TechGray,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) CyberGreen else TechGray
        )
    }
}

// ==================== SCREEN 1: HIBRO HUB ====================
@Composable
fun PlayfulWidgetWrapper(
    isEditing: Boolean,
    widgetKey: String,
    index: Int,
    totalCount: Int,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    content: @Composable () -> Unit
) {
    // Playful iOS-style wiggle animation when in editing mode!
    val infiniteTransition = rememberInfiniteTransition(label = "widget_wiggle")
    val rotationAngle by if (isEditing) {
        infiniteTransition.animateFloat(
            initialValue = -1.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 140, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "wiggle_rot"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationZ = rotationAngle
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .border(
                    width = if (isEditing) 1.5.dp else 0.dp,
                    color = if (isEditing) CyberGreen.copy(alpha = 0.5f) else Color.Transparent,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(if (isEditing) 6.dp else 0.dp)
        ) {
            if (isEditing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RANK #${index + 1}: ${widgetKey.uppercase()}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = SolarLime
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (index > 0) {
                            IconButton(
                                onClick = onMoveUp,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(CozyDarkSurface, CircleShape)
                            ) {
                                Text("▲", fontSize = 11.sp, color = CyberGreen)
                            }
                        }
                        if (index < totalCount - 1) {
                            IconButton(
                                onClick = onMoveDown,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(CozyDarkSurface, CircleShape)
                            ) {
                                Text("▼", fontSize = 11.sp, color = CyberGreen)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEF4444).copy(alpha = 0.2f))
                                .clickable { onRemove() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "✕ REMOVE",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF4444)
                            )
                        }
                    }
                }
            }
            content()
        }
    }
}

@Composable
fun HiBroHubScreen(viewModel: MainViewModel) {
    val isDark = viewModel.isDarkMode
    val cardBorderColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    val cardShape = RoundedCornerShape(24.dp)

    val allPossibleWidgets = listOf(
        Pair("weather", "🌤️ Weather: HiBro Screen Face & Weather Simulator"),
        Pair("bluetooth", "📡 Bluetooth: AirPods & Watch Battery percent telemetry"),
        Pair("gemini", "💬 Gemini: AI Therapist Quick Chat Terminal"),
        Pair("notebook", "📓 NotebookLM: Specs context imports & counts"),
        Pair("calendar", "🗓️ Google Calendar: Timeline Schedule events"),
        Pair("messenger", "💬 Messenger: Collaborative quick-reply notifications"),
        Pair("word", "📖 Word: Solar Word of the Day dictionary definitions"),
        Pair("fact", "💡 Fun Fact: Electronics trivia & engineering details"),
        Pair("gospel", "📖 Gospel: WaveBlue comforting scriptures")
    )

    val inactiveWidgets = allPossibleWidgets.filter { !viewModel.dashboardWidgets.contains(it.first) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header & Theme Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "HiBro",
                        style = MaterialTheme.typography.displayLarge,
                        color = CyberGreen
                    )
                    Text(
                        text = "FUTURISTIC • MINIMALISTIC • COZY",
                        style = MaterialTheme.typography.labelMedium,
                        color = TechGray
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.isEditingWidgets = !viewModel.isEditingWidgets },
                        modifier = Modifier
                            .background(if (viewModel.isEditingWidgets) CyberGreen else (if (isDark) CozyDarkSurface else CozyLightSurface), CircleShape)
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Customize Dashboard Grid",
                            tint = if (viewModel.isEditingWidgets) Color.Black else CyberGreen
                        )
                    }

                    IconButton(
                        onClick = { viewModel.isDarkMode = !viewModel.isDarkMode },
                        modifier = Modifier
                            .background(if (isDark) CozyDarkSurface else CozyLightSurface, CircleShape)
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = if (viewModel.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Dark Mode",
                            tint = CyberGreen
                        )
                    }
                }
            }
        }

        // Live Dynamic Avatar & Weather Console
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, cardBorderColor, cardShape),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = cardShape
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header label
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SYSTEM ASSISTANT STATS",
                            style = MaterialTheme.typography.labelMedium,
                            color = TechGray
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(CyberGreen, CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // HiBro Graphic Canvas
                    HiBroScreenLogo(weatherMood = viewModel.weatherMood, faceText = viewModel.hibroFace)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "HiBro Status: Mood is closely synched to weather.",
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TechGray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Weather select row
                    Text(
                        text = "Simulate Meteorological Conditions:",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val conditions = listOf("Sunny", "Rainy", "Snowy", "Thunderstorm", "Foggy")
                        items(conditions) { cond ->
                            val active = viewModel.weatherMood == cond
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) CyberGreen else CozyDarkSurface)
                                    .border(
                                        1.dp,
                                        if (active) CyberGreen else TechGray.copy(alpha = 0.5f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.weatherMood = cond }
                                    .padding(vertical = 6.dp, horizontal = 12.dp)
                            ) {
                                Text(
                                    text = cond,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (active) Color.Black else Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Console Greeting
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DeepMintForest.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "💬",
                                fontSize = 24.sp
                            )
                            Text(
                                text = viewModel.weatherGreeting,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                color = CyberGreen
                            )
                        }
                    }
                }
            }
        }

        // Bluetooth Battery Percentages Widget
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, cardBorderColor, cardShape),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = cardShape
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "📡", fontSize = 18.sp)
                            Text(
                                text = "BLUETOOTH TELEMETRY",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (viewModel.bluetoothState == "Connected") CyberGreen else TechGray)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = viewModel.bluetoothState,
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (viewModel.bluetoothState == "Connected") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            BluetoothBatteryGauges(
                                label = "AirPods (L)",
                                percent = viewModel.airpodsLeftBattery,
                                icon = "🎧"
                            )
                            BluetoothBatteryGauges(
                                label = "AirPods (R)",
                                percent = viewModel.airpodsRightBattery,
                                icon = "🎧"
                            )
                            BluetoothBatteryGauges(
                                label = "Smartwatch",
                                percent = viewModel.watchBattery,
                                icon = "⌚"
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No telemetry synced yet.",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TechGray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.toggleBluetooth() },
                                enabled = !viewModel.isSimulatingBluetoothScan,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black)
                            ) {
                                if (viewModel.isSimulatingBluetoothScan) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.Black)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Scanning...", fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                } else {
                                    Text("Sync AirPods / Smartwatch", fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }

                    if (viewModel.bluetoothState == "Connected") {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(
                            onClick = { viewModel.toggleBluetooth() },
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            colors = ButtonDefaults.textButtonColors(contentColor = CyberGreen)
                        ) {
                            Text("Disconnect wireless devices", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // --- BENTO GRID: DAILY BULLETINS ---
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "📖 BENTO DAILY BULLETINS",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (viewModel.isDarkMode) Color.White else Color.Black,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Side-by-side Row for Word of the Day and Gospel, matching the Bento Grid HTML
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Word of the Day Bento Card
                    val wordPair = viewModel.wordOfTheDay[viewModel.currentWordIndex]
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(180.dp)
                            .border(1.dp, cardBorderColor, cardShape),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = cardShape
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "WORD OF THE DAY",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = SolarLime
                                )
                                IconButton(
                                    onClick = { viewModel.nextWord() },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Cached,
                                        contentDescription = "Cycle Word",
                                        tint = SolarLime,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = wordPair.first,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (viewModel.isDarkMode) Color.White else Color.Black
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = wordPair.second,
                                    fontSize = 11.sp,
                                    color = TechGray,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Gospel Bento Card
                    val gospelPair = viewModel.gospels[viewModel.currentGospelIndex]
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(180.dp)
                            .border(1.dp, cardBorderColor, cardShape),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = cardShape
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DAILY GOSPEL",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = WaveBlue
                                )
                                IconButton(
                                    onClick = { viewModel.nextGospel() },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Cached,
                                        contentDescription = "Cycle Gospel",
                                        tint = WaveBlue,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Joshua 1:9",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (viewModel.isDarkMode) Color.White else Color.Black
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = gospelPair.second,
                                    fontSize = 11.sp,
                                    color = TechGray,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Electronics Fun Fact Bento Card (takes full width)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cardBorderColor, cardShape),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = cardShape
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "💡 ELECTRONICS FUN FACT",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen
                            )
                            IconButton(
                                onClick = { viewModel.nextFact() },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cached,
                                    contentDescription = "Cycle Fact",
                                    tint = CyberGreen,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Did you know?",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (viewModel.isDarkMode) Color.White else Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = viewModel.funFacts[viewModel.currentFactIndex],
                            fontSize = 12.sp,
                            color = TechGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HiBroScreenLogo(weatherMood: String, faceText: String) {
    val isThunder = weatherMood == "Thunderstorm"
    val isRainy = weatherMood == "Rainy"
    val isSunny = weatherMood == "Sunny"
    val isSnowy = weatherMood == "Snowy"
    val isFoggy = weatherMood == "Foggy"

    // Map weather model settings to emotional status titles
    val moodTitle = when (weatherMood) {
        "Sunny" -> "UPBEAT & SUNNY"
        "Rainy" -> "MELANCHOLIC & RAINY"
        "Snowy" -> "CHILLY & COZY"
        "Thunderstorm" -> "HIGH-VOLTAGE ELECTRIC"
        "Foggy" -> "DREAMY & THINKING"
        else -> "CALM SECURE"
    }

    // Playful infinite repeat transitions for high-design terminal simulation
    val infiniteTransition = rememberInfiniteTransition(label = "hibro_face_vibe")

    // 1. Rotation for Solar rings (Sunny) or Wind drift
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "solar_rotation"
    )

    // 2. Chilly shivering vibration offset (Snowy) or Sunny bounce
    val bouncyOffset by infiniteTransition.animateFloat(
        initialValue = if (isSunny) -4f else if (isSnowy) -1f else 0f,
        targetValue = if (isSunny) 4f else if (isSnowy) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSnowy) 80 else 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    // 3. Melancholic drooping vertical offset (Rainy)
    val droopDisplacement by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isRainy) 8f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "droop"
    )

    // 4. Electrical high-frequency flickering factor (Thunderstorm opacity & flashes)
    val flickerFactor by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "electric_flicker"
    )

    val terminalAccentColor = when (weatherMood) {
        "Sunny" -> SolarLime
        "Rainy" -> Color(0xFF60A5FA) // Cozy light blue
        "Snowy" -> Color(0xFFE2E8F0) // Snowy slate white
        "Thunderstorm" -> SolarLime
        "Foggy" -> Color(0xFFA7F3D0) // Minty fog
        else -> CyberGreen
    }

    Box(
        modifier = Modifier
            .size(width = 240.dp, height = 130.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isThunder && flickerFactor > 0.8f) Color(0xFF2E1065) // Flash purple backing
                else Color.Black
            )
            .border(
                width = 2.dp,
                color = terminalAccentColor.copy(alpha = if (isThunder) flickerFactor else 0.8f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Draw decorative canvas vectors modeling dynamic meteorological effects
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 20f
            // Draw retro horizontal green scanner rows
            for (y in 0 until (size.height / gridSpacing).toInt()) {
                drawLine(
                    color = terminalAccentColor.copy(alpha = 0.08f),
                    start = Offset(0f, y * gridSpacing),
                    end = Offset(size.width, y * gridSpacing),
                    strokeWidth = 1f
                )
            }

            // Render environmental moods
            when (weatherMood) {
                "Sunny" -> {
                    // Draw radiating sunny halo circles
                    drawCircle(
                        color = terminalAccentColor.copy(alpha = 0.15f),
                        radius = 45f + bouncyOffset * 2f,
                        center = Offset(size.width / 2, size.height / 2),
                        style = Stroke(width = 2f)
                    )
                    // Rotating solar rays
                    val rayCount = 8
                    for (i in 0 until rayCount) {
                        val angle = (i * (360f / rayCount) + rotationAngle) * (Math.PI / 180).toFloat()
                        val startLen = 50f
                        val endLen = 65f
                        drawLine(
                            color = terminalAccentColor.copy(alpha = 0.25f),
                            start = Offset(
                                (size.width / 2) + Math.cos(angle.toDouble()).toFloat() * startLen,
                                (size.height / 2) + Math.sin(angle.toDouble()).toFloat() * startLen
                            ),
                            end = Offset(
                                (size.width / 2) + Math.cos(angle.toDouble()).toFloat() * endLen,
                                (size.height / 2) + Math.sin(angle.toDouble()).toFloat() * endLen
                            ),
                            strokeWidth = 3f
                        )
                    }
                }
                "Rainy" -> {
                    // Draw drops sweeping down in slope
                    for (i in 0..7) {
                        val startX = (i * 38 + System.currentTimeMillis() / 35f) % size.width
                        val startY = (i * 15 + System.currentTimeMillis() / 15f) % size.height
                        drawLine(
                            color = terminalAccentColor.copy(alpha = 0.35f),
                            start = Offset(startX, startY),
                            end = Offset(startX - 8f, startY + 16f),
                            strokeWidth = 2.5f
                        )
                        // Floor ripple ring splashes
                        if (startY > size.height - 25f) {
                            drawCircle(
                                color = terminalAccentColor.copy(alpha = 0.2f),
                                radius = 8f,
                                center = Offset(startX - 8f, size.height - 5f),
                                style = Stroke(width = 1f)
                            )
                        }
                    }
                }
                "Snowy" -> {
                    // Cozy falling soft snowflake crystal points
                    val snowPoints = listOf(
                        Offset(30f, 30f), Offset(70f, 80f), Offset(130f, 25f), 
                        Offset(160f, 100f), Offset(210f, 40f), Offset(100f, 110f)
                    )
                    snowPoints.forEachIndexed { idx, pt ->
                        val driftedX = (pt.x + bouncyOffset * (idx + 1) * 0.5f)
                        val driftedY = (pt.y + (System.currentTimeMillis() / 40f) % 100f) % size.height
                        drawCircle(
                            color = Color.White.copy(alpha = 0.5f),
                            radius = 3.5f,
                            center = Offset(driftedX, driftedY)
                        )
                    }
                }
                "Thunderstorm" -> {
                    // High-voltage lightning bolt vectors drawn across screen
                    if (flickerFactor > 0.5f) {
                        val startX = 50f + (System.currentTimeMillis() % 130)
                        drawLine(
                            color = terminalAccentColor.copy(alpha = 0.9f),
                            start = Offset(startX, 10f),
                            end = Offset(startX + 15f, size.height / 2f),
                            strokeWidth = 3.5f
                        )
                        drawLine(
                            color = terminalAccentColor.copy(alpha = 0.9f),
                            start = Offset(startX + 15f, size.height / 2f),
                            end = Offset(startX - 10f, size.height - 15f),
                            strokeWidth = 3.5f
                        )
                    }
                }
                "Foggy" -> {
                    // Moving layered vapor fog lines
                    for (i in 0..2) {
                        val offsetHorizontal = (i * 80 + System.currentTimeMillis() / 60) % size.width
                        drawRoundRect(
                            color = terminalAccentColor.copy(alpha = 0.12f),
                            topLeft = Offset(offsetHorizontal - 40f, 20f + i * 35f),
                            size = androidx.compose.ui.geometry.Size(90f, 12f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                        )
                    }
                }
            }
        }

        // Animated terminal character text layers
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(
                x = if (isSnowy) bouncyOffset.dp else 0.dp,
                y = bouncyOffset.dp + droopDisplacement.dp
            )
        ) {
            Text(
                text = faceText,
                fontSize = 25.sp,
                color = if (isThunder) SolarLime else terminalAccentColor,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Neon glowing mood badge
            Card(
                colors = CardDefaults.cardColors(containerColor = terminalAccentColor.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "[MOOD PIN: $moodTitle]",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = terminalAccentColor,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun BluetoothBatteryGauges(label: String, percent: Int, icon: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(60.dp),
            contentAlignment = Alignment.Center
        ) {
            // Background arc track
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = TechGray.copy(alpha = 0.2f),
                    startAngle = -220f,
                    sweepAngle = 260f,
                    useCenter = false,
                    style = Stroke(width = 5.dp.toPx())
                )
            }
            // Active percentage charging level
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = CyberGreen,
                    startAngle = -220f,
                    sweepAngle = 2.6f * percent,
                    useCenter = false,
                    style = Stroke(width = 5.dp.toPx())
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = icon, fontSize = 16.sp)
                Text(
                    text = "$percent%",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Text(
            text = label,
            fontSize = 10.sp,
            color = TechGray,
            fontFamily = FontFamily.Monospace,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DailyItemWidget(
    header: String,
    title: String,
    description: String,
    themeColor: Color,
    onNext: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = header,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = themeColor
            )
            IconButton(
                onClick = onNext,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Cached,
                    contentDescription = "Cycle Content",
                    tint = themeColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = description,
            fontSize = 13.sp,
            color = TechGray
        )
    }
}


// ==================== SCREEN 2: COZY CHATS ====================
@Composable
fun CozyChatsScreen(viewModel: MainViewModel) {
    var activeChatMode by remember { mutableStateOf("normal") } // "normal", "therapy"
    val normalHistory by viewModel.normalChatHistory.collectAsStateWithLifecycle()
    val therapyHistory by viewModel.therapyChatHistory.collectAsStateWithLifecycle()

    val currentHistory = if (activeChatMode == "normal") normalHistory else therapyHistory
    val isSending = if (activeChatMode == "normal") viewModel.isSendingNormalChat else viewModel.isSendingTherapyChat
    val inputVal = if (activeChatMode == "normal") viewModel.normalChatInput else viewModel.therapyChatInput

    val activeColor = if (activeChatMode == "normal") CyberGreen else SolarLime
    val systemInstructionHeader = if (activeChatMode == "normal") {
        "HI-BRO CHAT"
    } else {
        "SUPPORT THERAPY CHAT"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Toggle selection header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CozyDarkSurface)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeChatMode == "normal") CyberGreen else Color.Transparent)
                    .clickable { activeChatMode = "normal" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Normal Research Chat",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (activeChatMode == "normal") Color.Black else Color.White
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeChatMode == "therapy") SolarLime else Color.Transparent)
                    .clickable { activeChatMode = "therapy" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Cozy Therapy Chat",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (activeChatMode == "therapy") Color.Black else Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Header with status indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = systemInstructionHeader,
                    style = MaterialTheme.typography.titleLarge,
                    color = activeColor
                )
                Text(
                    text = if (activeChatMode == "normal") "Get coding help, facts, and creative feedback" else "Ground yourself with supportive brotherly thoughts",
                    fontSize = 11.sp,
                    color = TechGray
                )
            }
            TextButton(
                onClick = { viewModel.clearChat(activeChatMode) },
                colors = ButtonDefaults.textButtonColors(contentColor = TechGray)
            ) {
                Text("Clear History", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Message Thread list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (activeChatMode == "normal") DeepMintForest else CozyDarkSurface.copy(alpha = 0.5f))
                .border(
                    1.dp,
                    if (activeChatMode == "normal") CyberGreen.copy(alpha = 0.15f) else SolarLime.copy(alpha = 0.15f),
                    RoundedCornerShape(16.dp)
                )
                .padding(12.dp)
        ) {
            if (currentHistory.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (activeChatMode == "normal") "🤖" else "🌸",
                        fontSize = 40.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = if (activeChatMode == "normal") "Ask me anything, Bro!" else "I'm listening. Tell me what's on your mind today.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = activeColor,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Your conversation will be cached safely for complete offline access.",
                        fontSize = 10.sp,
                        color = TechGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, start = 20.dp, end = 20.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(currentHistory) { msg ->
                        val isUser = msg.role == "user"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                        ) {
                            Text(
                                text = if (isUser) "YOU" else "HIBRO",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (isUser) activeColor else TechGray,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 12.dp
                                        )
                                    )
                                    .background(
                                        if (isUser) activeColor.copy(alpha = 0.15f) else CozyDarkSurface
                                    )
                                    .border(
                                        1.dp,
                                        if (isUser) activeColor else TechGray.copy(alpha = 0.2f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(10.dp)
                                    .widthIn(max = 260.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (isSending) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), color = activeColor, strokeWidth = 1.5.dp)
                                Text(
                                    text = "HiBro is thinking...",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = TechGray
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Field
        val keyboard = LocalSoftwareKeyboardController.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputVal,
                onValueChange = {
                    if (activeChatMode == "normal") viewModel.normalChatInput = it
                    else viewModel.therapyChatInput = it
                },
                maxLines = 2,
                placeholder = {
                    Text(
                        text = if (activeChatMode == "normal") "Ask your AI companion..." else "Empty your thoughts here...",
                        fontSize = 12.sp
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    keyboard?.hide()
                    if (activeChatMode == "normal") viewModel.sendNormalMessage()
                    else viewModel.sendTherapyMessage()
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeColor,
                    unfocusedBorderColor = TechGray,
                    cursorColor = activeColor
                ),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )

            IconButton(
                onClick = {
                    keyboard?.hide()
                    if (activeChatMode == "normal") viewModel.sendNormalMessage()
                    else viewModel.sendTherapyMessage()
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(activeColor)
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send Message",
                    tint = Color.Black
                )
            }
        }
    }
}


fun getPinOffsetForComponent(comp: CircuitComponent, pinName: String, density: Density): Offset {
    val totalWidthDp = 130f
    val outerPaddingDp = 8f
    val pinRowPaddingDp = 4f
    val contentWidthDp = totalWidthDp - 2 * outerPaddingDp - 2 * pinRowPaddingDp // 106f
    
    val pins = comp.pinTerminals
    val pinIndex = pins.indexOf(pinName)
    if (pinIndex == -1) {
        return with(density) { Offset(totalWidthDp.dp.toPx() / 2f, 123f.dp.toPx()) }
    }
    
    val numPins = pins.size
    // Under SpaceAround layout, the center of pin index `pinIndex` is exactly:
    val pinXDp = (outerPaddingDp + pinRowPaddingDp) + (pinIndex + 0.5f) * (contentWidthDp / numPins)
    val pinYDp = 123f // Extremely precise vertical center of the pins row in the box
    
    return with(density) {
        Offset(pinXDp.dp.toPx(), pinYDp.dp.toPx())
    }
}

@Composable
fun SchematicSymbol(type: String, isGlowing: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeColor = if (isGlowing) SolarLime else CyberGreen
        val strokeWidth = 3f

        when (type) {
            "Resistor" -> {
                // Zig-zag US-standard resistor schematic squiggle
                val path = Path().apply {
                    moveTo(0f, h / 2)
                    lineTo(w * 0.15f, h / 2)
                    lineTo(w * 0.25f, h / 2 - 12f)
                    lineTo(w * 0.35f, h / 2 + 12f)
                    lineTo(w * 0.45f, h / 2 - 12f)
                    lineTo(w * 0.55f, h / 2 + 12f)
                    lineTo(w * 0.65f, h / 2 - 12f)
                    lineTo(w * 0.75f, h / 2 + 12f)
                    lineTo(w * 0.85f, h / 2)
                    lineTo(w, h / 2)
                }
                drawPath(path, color = strokeColor, style = Stroke(width = strokeWidth))
            }
            "LED_Green", "LED_Red" -> {
                // Realistic LED: triangle with cathode bar and emitting light arrows
                val colorLed = if (type == "LED_Green") Color(0xFF00FF66) else Color(0xFFFF3366)
                val currentStrokeColor = if (isGlowing) colorLed else strokeColor
                
                val triPath = Path().apply {
                    moveTo(w * 0.35f, h * 0.25f)
                    lineTo(w * 0.6f, h / 2)
                    lineTo(w * 0.35f, h * 0.75f)
                    close()
                }
                drawPath(triPath, color = currentStrokeColor, style = Stroke(width = strokeWidth))
                
                if (isGlowing) {
                    drawPath(triPath, color = colorLed.copy(alpha = 0.25f), style = Fill)
                }

                // Cathode bar block
                drawLine(
                    color = currentStrokeColor,
                    start = Offset(w * 0.6f, h * 0.25f),
                    end = Offset(w * 0.6f, h * 0.75f),
                    strokeWidth = strokeWidth
                )

                // Lead connections
                drawLine(color = currentStrokeColor, start = Offset(0f, h / 2), end = Offset(w * 0.35f, h / 2), strokeWidth = strokeWidth)
                drawLine(color = currentStrokeColor, start = Offset(w * 0.6f, h / 2), end = Offset(w, h / 2), strokeWidth = strokeWidth)

                // Emission Arrows (pointing outward)
                drawLine(color = currentStrokeColor, start = Offset(w * 0.42f, h * 0.23f), end = Offset(w * 0.52f, h * 0.10f), strokeWidth = 2f)
                drawLine(color = currentStrokeColor, start = Offset(w * 0.52f, h * 0.10f), end = Offset(w * 0.46f, h * 0.10f), strokeWidth = 2f)
                drawLine(color = currentStrokeColor, start = Offset(w * 0.52f, h * 0.10f), end = Offset(w * 0.52f, h * 0.16f), strokeWidth = 2f)

                drawLine(color = currentStrokeColor, start = Offset(w * 0.52f, h * 0.23f), end = Offset(w * 0.62f, h * 0.10f), strokeWidth = 2f)
                drawLine(color = currentStrokeColor, start = Offset(w * 0.62f, h * 0.10f), end = Offset(w * 0.56f, h * 0.10f), strokeWidth = 2f)
            }
            "Battery" -> {
                // Battery cell stack: alternate long-thin/positive and short-thick/negative poles
                val midX = w / 2
                drawLine(color = strokeColor, start = Offset(0f, h / 2), end = Offset(midX - 15f, h / 2), strokeWidth = strokeWidth)
                drawLine(color = strokeColor, start = Offset(midX + 15f, h / 2), end = Offset(w, h / 2), strokeWidth = strokeWidth)

                // Long positive plate(+ side)
                drawLine(color = strokeColor, start = Offset(midX - 15f, h * 0.2f), end = Offset(midX - 15f, h * 0.8f), strokeWidth = 2f)
                // Short negative plate(- side)
                drawLine(color = strokeColor, start = Offset(midX - 5f, h * 0.35f), end = Offset(midX - 5f, h * 0.65f), strokeWidth = 6f)
                // Long plate 2
                drawLine(color = strokeColor, start = Offset(midX + 5f, h * 0.2f), end = Offset(midX + 5f, h * 0.8f), strokeWidth = 2f)
                // Short plate 2
                drawLine(color = strokeColor, start = Offset(midX + 15f, h * 0.35f), end = Offset(midX + 15f, h * 0.65f), strokeWidth = 6f)
            }
            "Switch" -> {
                // Switch: Dual terminal circular rings and the slanted connection arm
                val terminalRadius = 5f
                val leftCircleCenter = Offset(w * 0.3f, h / 2)
                val rightCircleCenter = Offset(w * 0.7f, h / 2)

                drawLine(color = strokeColor, start = Offset(0f, h / 2), end = Offset(w * 0.3f - terminalRadius, h / 2), strokeWidth = strokeWidth)
                drawLine(color = strokeColor, start = Offset(w * 0.7f + terminalRadius, h / 2), end = Offset(w, h / 2), strokeWidth = strokeWidth)

                drawCircle(color = strokeColor, radius = terminalRadius, center = leftCircleCenter, style = Stroke(width = strokeWidth))
                drawCircle(color = strokeColor, radius = terminalRadius, center = rightCircleCenter, style = Stroke(width = strokeWidth))

                val angleRad = -30f * (3.14159265f / 180f)
                val bridgeLength = w * 0.45f
                val bridgeEndX = leftCircleCenter.x + bridgeLength * cos(angleRad)
                val bridgeEndY = leftCircleCenter.y + bridgeLength * sin(angleRad)

                drawLine(
                    color = strokeColor,
                    start = leftCircleCenter,
                    end = Offset(bridgeEndX, bridgeEndY),
                    strokeWidth = strokeWidth + 1f
                )
            }
            "Buzzer" -> {
                // Acoustic piezo component shape
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.25f, h * 0.25f),
                    size = Size(w * 0.5f, h * 0.5f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = strokeWidth)
                )
                drawLine(color = strokeColor, start = Offset(0f, h / 2), end = Offset(w * 0.25f, h / 2), strokeWidth = strokeWidth)
                drawLine(color = strokeColor, start = Offset(w * 0.75f, h / 2), end = Offset(w, h / 2), strokeWidth = strokeWidth)

                // Sound oscillation curves
                drawLine(color = strokeColor, start = Offset(w * 0.4f, h * 0.15f), end = Offset(w * 0.4f, h * 0.05f), strokeWidth = 2f)
                drawLine(color = strokeColor, start = Offset(w * 0.5f, h * 0.12f), end = Offset(w * 0.5f, h * 0.03f), strokeWidth = 2f)
                drawLine(color = strokeColor, start = Offset(w * 0.6f, h * 0.15f), end = Offset(w * 0.6f, h * 0.05f), strokeWidth = 2f)
            }
            "Arduino" -> {
                // High-precision board outline schematic
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.15f, h * 0.15f),
                    size = Size(w * 0.7f, h * 0.7f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = strokeWidth)
                )
                
                // Microchip processor in center
                val mcuLeft = w * 0.4f
                val mcuTop = h * 0.4f
                val mcuSize = w * 0.2f
                drawRect(
                    color = CozyDarkSurface,
                    topLeft = Offset(mcuLeft, mcuTop),
                    size = Size(mcuSize, mcuSize)
                )
                drawRect(
                    color = strokeColor.copy(alpha = 0.8f),
                    topLeft = Offset(mcuLeft, mcuTop),
                    size = Size(mcuSize, mcuSize),
                    style = Stroke(width = 2f)
                )
                for (i in 0..2) {
                    val offsetPin = mcuSize * (i + 1) / 4f
                    drawLine(color = strokeColor, start = Offset(mcuLeft - 4f, mcuTop + offsetPin), end = Offset(mcuLeft, mcuTop + offsetPin), strokeWidth = 1.5f)
                    drawLine(color = strokeColor, start = Offset(mcuLeft + mcuSize, mcuTop + offsetPin), end = Offset(mcuLeft + mcuSize + 4f, mcuTop + offsetPin), strokeWidth = 1.5f)
                }

                // Connection Port mockups
                drawRect(color = TechGray, topLeft = Offset(w * 0.07f, h * 0.3f), size = Size(w * 0.13f, h * 0.25f))
                drawRect(color = Color.DarkGray, topLeft = Offset(w * 0.07f, h * 0.62f), size = Size(w * 0.15f, h * 0.18f))
            }
            else -> {
                drawRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.25f, h * 0.25f),
                    size = Size(w * 0.5f, h * 0.5f),
                    style = Stroke(width = strokeWidth)
                )
            }
        }
    }
}


// ==================== SCREEN 3: HARDWARE WORKBENCH ====================
@Composable
fun HardwareWorkbenchScreen(viewModel: MainViewModel) {
    var workspaceTab by remember { mutableStateOf("schem") } // "schem", "ide"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Switch sub-sections
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CozyDarkSurface)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (workspaceTab == "schem") CyberGreen else Color.Transparent)
                        .clickable { workspaceTab = "schem" }
                        .padding(vertical = 6.dp, horizontal = 12.dp)
                ) {
                    Text(
                        text = "Schematics Editor",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (workspaceTab == "schem") Color.Black else Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (workspaceTab == "ide") CyberGreen else Color.Transparent)
                        .clickable { workspaceTab = "ide" }
                        .padding(vertical = 6.dp, horizontal = 12.dp)
                ) {
                    Text(
                        text = "Arduino IDE Code",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (workspaceTab == "ide") Color.Black else Color.White
                    )
                }
            }

            // Power button to run simulation!
            Button(
                onClick = { viewModel.runArduinoSimulation() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewModel.isSimulatingCircuit) Color.Red else CyberGreen,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (viewModel.isSimulatingCircuit) "STOP SIM" else "RUN PROJ",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (workspaceTab == "schem") {
            // Interactive Schematic Editor Canvas
            Column(modifier = Modifier.weight(1f)) {
                // Tinkercad Presets Selector Panel
                Text(
                    text = "⚡ Load Tinkercad Circuit Presets:",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberGreen
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Pair("blink", "🟢 Blink LED"),
                        Pair("alarm", "🚨 Alarm SPST"),
                        Pair("power", "⚡ 9V DC Power")
                    ).forEach { (presetKey, title) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CozyDarkSurface)
                                .border(1.dp, CyberGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .clickable { viewModel.loadTinkercadPreset(presetKey) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tool panel for adding items
                Text(
                    text = "Add Electro Components to Workbench:",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberGreen
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val components = listOf("Arduino", "LED_Green", "LED_Red", "Resistor", "Battery", "Switch", "Buzzer")
                    items(components) { compType ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CozyDarkSurface)
                                .border(1.dp, TechGray.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .clickable { viewModel.addComponentToCircuit(compType) }
                                .padding(vertical = 6.dp, horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+ $compType",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = SolarLime
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GRID WORKBENCH CANVAS (Drag Items, Link Pins!)",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TechGray
                    )
                    TextButton(
                        onClick = { viewModel.clearWires() },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Red),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Reset Wires", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                // Main editor workspace box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                        .border(1.dp, CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                ) {
                    val density = LocalDensity.current

                    // Wires Renderer Canvas Behind elements
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Drawing schematic Grid Pattern
                        val gridGap = 40f
                        for (x in 0..(size.width / gridGap).toInt()) {
                            drawLine(
                                color = CyberGreen.copy(alpha = 0.05f),
                                start = Offset(x * gridGap, 0f),
                                end = Offset(x * gridGap, size.height),
                                strokeWidth = 1f
                            )
                        }
                        for (y in 0..(size.height / gridGap).toInt()) {
                            drawLine(
                                color = CyberGreen.copy(alpha = 0.05f),
                                start = Offset(0f, y * gridGap),
                                end = Offset(size.width, y * gridGap),
                                strokeWidth = 1f
                            )
                        }

                        // Drawing Wiring Paths
                        viewModel.wireConnections.forEach { wire ->
                            val fromComp = viewModel.circuitComponents.firstOrNull { it.id == wire.fromComponentId }
                            val toComp = viewModel.circuitComponents.firstOrNull { it.id == wire.toComponentId }

                            if (fromComp != null && toComp != null) {
                                val fromOffset = getPinOffsetForComponent(fromComp, wire.fromTerminal, density)
                                val toOffset = getPinOffsetForComponent(toComp, wire.toTerminal, density)
                                val startX = fromComp.x + fromOffset.x
                                val startY = fromComp.y + fromOffset.y
                                val endX = toComp.x + toOffset.x
                                val endY = toComp.y + toOffset.y

                                // Dynamic trace color depending on electrical signal types
                                val fromTrim = wire.fromTerminal.trim().uppercase()
                                val toTrim = wire.toTerminal.trim().uppercase()
                                
                                val isGnd = fromTrim in listOf("GND", "CATHODE", "-", "NEGATIVE") ||
                                            toTrim in listOf("GND", "CATHODE", "-", "NEGATIVE")
                                val isVcc = fromTrim in listOf("5V", "3.3V", "ANODE", "+", "POSITIVE") ||
                                            toTrim in listOf("5V", "3.3V", "ANODE", "+", "POSITIVE")
                                
                                val wireColor = when {
                                    isGnd -> Color(0xFF555555) // Professional Ground Slate-Gray
                                    isVcc -> Color(0xFFFF3366) // Power VCC Hot Red
                                    else -> CyberGreen         // GPIO logic signal Green
                                }

                                // Orthogonal 90-degree Manhattan routing for realistic EDA schematics
                                val midX = (startX + endX) / 2
                                val path = Path().apply {
                                    moveTo(startX, startY)
                                    lineTo(midX, startY)
                                    lineTo(midX, endY)
                                    lineTo(endX, endY)
                                }

                                // Soft glowing trace simulation background glow for running electricity
                                if (viewModel.isSimulatingCircuit && !isGnd) {
                                    drawPath(
                                        path = path,
                                        color = if (isVcc) Color(0xFFFF5588) else SolarLime,
                                        alpha = if (viewModel.ledIsGlowingOnCanvas) 0.65f else 0.25f,
                                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                                    )
                                }

                                // Interactive Glowing stroke under signal wires when LED blinks
                                val isSignalActive = viewModel.ledIsGlowingOnCanvas && 
                                                    (wire.fromTerminal.contains("13") || wire.toTerminal.contains("13") ||
                                                     wire.fromTerminal == "Anode" || wire.toTerminal == "Anode" ||
                                                     wire.fromTerminal == "Positive" || wire.toTerminal == "Positive")
                                
                                if (isSignalActive && !isGnd) {
                                    drawPath(
                                        path = path,
                                        color = if (isVcc) Color(0xFFFF3366) else SolarLime,
                                        alpha = 0.45f,
                                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                                    )
                                }

                                // Draw orthogonal wiring path line
                                drawPath(
                                    path = path,
                                    color = wireColor,
                                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                                )

                                // Terminal circular point ends
                                drawCircle(
                                    color = wireColor,
                                    radius = 4f,
                                    center = Offset(startX, startY)
                                )
                                drawCircle(
                                    color = wireColor,
                                    radius = 4f,
                                    center = Offset(endX, endY)
                                )
                            }
                        }
                    }

                    // Render draggable Components on Canvas
                    viewModel.circuitComponents.forEach { comp ->
                        var isSelected = viewModel.selectedComponentId == comp.id
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(comp.x.roundToInt(), comp.y.roundToInt()) }
                                .pointerInput(comp.id) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        viewModel.updateComponentPosition(comp.id, dragAmount.x, dragAmount.y)
                                    }
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CozyDarkSurface else DeepMintForest)
                                .border(
                                    2.dp,
                                    if (isSelected) SolarLime else CyberGreen.copy(alpha = 0.6f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.selectedComponentId = comp.id }
                                .padding(8.dp)
                                .width(130.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = comp.type.uppercase(),
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = SolarLime,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { viewModel.removeComponent(comp.id) },
                                        modifier = Modifier.size(14.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove Component",
                                            tint = Color.Red,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                val renderingFlash = comp.type.startsWith("LED") && viewModel.ledIsGlowingOnCanvas
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = when (comp.type) {
                                            "Arduino" -> "💻"
                                            "LED_Green" -> "🟢"
                                            "LED_Red" -> "🔴"
                                            "Battery" -> "🔋"
                                            "Resistor" -> "〰️"
                                            "Switch" -> "🔌"
                                            "Buzzer" -> "🔊"
                                            else -> "⚙️"
                                        },
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = if (comp.value.isNotBlank()) comp.value else comp.label,
                                        fontSize = 9.sp,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Render vector schematic layout
                                SchematicSymbol(
                                    type = comp.type,
                                    isGlowing = renderingFlash,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .background(
                                            Color.Black.copy(alpha = 0.40f), 
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(4.dp)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                // Interactive Terminals to Wire up!
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    comp.pinTerminals.forEach { pin ->
                                        val activeWiring = viewModel.activeWiringTerminal
                                        val isPinSelected = activeWiring?.first == comp.id && activeWiring.second == pin
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(if (isPinSelected) SolarLime else CozyColors.terminalBackground)
                                                .clickable { viewModel.startConnectingWire(comp.id, pin) }
                                                .padding(horizontal = 3.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = pin,
                                                fontSize = 7.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = if (isPinSelected) Color.Black else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Wiring Color Legend Overlay HUD
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                            .border(0.5.dp, TechGray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(vertical = 4.dp, horizontal = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Traces:", fontSize = 7.sp, color = TechGray, fontFamily = FontFamily.Monospace)
                        
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(modifier = Modifier.size(5.dp).background(Color(0xFFFF3366), CircleShape))
                            Text("VCC (+)", fontSize = 7.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(modifier = Modifier.size(5.dp).background(Color(0xFF555555), CircleShape))
                            Text("GND (-)", fontSize = 7.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(modifier = Modifier.size(5.dp).background(CyberGreen, CircleShape))
                            Text("GPIO/Signal", fontSize = 7.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Active wiring hint banner if a terminal is selected
                    val activeWiring = viewModel.activeWiringTerminal
                    if (activeWiring != null) {
                        val fromComp = viewModel.circuitComponents.firstOrNull { it.id == activeWiring.first }
                        val labelName = fromComp?.label ?: activeWiring.first
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(8.dp)
                                .background(SolarLime.copy(alpha = 0.95f), RoundedCornerShape(4.dp))
                                .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                                .padding(vertical = 4.dp, horizontal = 10.dp)
                        ) {
                            Text(
                                text = "🔗 Wire Start: [${labelName}] pin [${activeWiring.second}] ➔ Select any pin on another device to connect!",
                                color = Color.Black,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Component value update menu details
                val selectedComp = viewModel.circuitComponents.firstOrNull { it.id == viewModel.selectedComponentId }
                if (selectedComp != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CozyDarkSurface)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Adjust ${selectedComp.label} Value:",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = CyberGreen
                            )
                            var editingText by remember(selectedComp.id) { mutableStateOf(selectedComp.value) }
                            TextField(
                                value = editingText,
                                onValueChange = {
                                    editingText = it
                                    viewModel.updateComponentValue(selectedComp.id, it)
                                },
                                maxLines = 1,
                                textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                                placeholder = { Text("e.g. 220 Ohm, PIN A0", fontSize = 10.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberGreen,
                                    unfocusedBorderColor = TechGray
                                )
                            )
                        }
                    }
                }
            }
        } else {
            // Arduino Code IDE sub-tab
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "VIRTUAL SKETCH TERMINAL",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TechGray
                    )
                    // Quick load template row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Templates:", fontSize = 10.sp, color = TechGray)
                        Text(
                            text = "Blink",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = SolarLime,
                            modifier = Modifier
                                .clickable { viewModel.loadSketchTemplate("blink") }
                                .padding(4.dp)
                        )
                        Text(
                            text = "Pulse",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = SolarLime,
                            modifier = Modifier
                                .clickable { viewModel.loadSketchTemplate("pulse") }
                                .padding(4.dp)
                        )
                        Text(
                            text = "Song",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = SolarLime,
                            modifier = Modifier
                                .clickable { viewModel.loadSketchTemplate("buzzer") }
                                .padding(4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Editable IDE code block
                TextField(
                    value = viewModel.sketchCode,
                    onValueChange = { viewModel.sketchCode = it },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, CyberGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        color = CyberGreen,
                        fontSize = 12.sp
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Black,
                        unfocusedContainerColor = Color.Black,
                        cursorColor = CyberGreen
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Compile output logs consoles
                Text(
                    text = "HARDWARE SIMULATOR TERMINAL OUT:",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TechGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(
                    modifier = Modifier
                        .height(100.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black)
                        .border(1.dp, TechGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (viewModel.simulationConsoleLogs.isEmpty()) {
                        item {
                            Text(
                                text = "Compiler status: standby. Click 'RUN PROJ' above.",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = TechGray
                            )
                        }
                    } else {
                        items(viewModel.simulationConsoleLogs) { log ->
                            Text(
                                text = log,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = if (log.startsWith("[SUCCESS]")) CyberGreen
                                else if (log.startsWith("[SERIAL]")) SolarLime
                                else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

object CozyColors {
    val terminalBackground = Color(0xFF283A31)
}


// ==================== SCREEN 4: WORKSPACE MULTI-WIDGETS ====================
@Composable
fun WorkspaceWidgetsScreen(viewModel: MainViewModel) {
    var selectedSubWidget by remember { mutableStateOf("all") } // "all", "notebook", "spotify", "calendar", "messenger"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Horizontal filtration chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val sections = listOf(
                Pair("all", "All Hubs"),
                Pair("notebook", "NotebookLM"),
                Pair("spotify", "Spotify"),
                Pair("calendar", "Calendar"),
                Pair("messenger", "Messenger")
            )
            items(sections) { sec ->
                val active = selectedSubWidget == sec.first
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) CyberGreen else CozyDarkSurface)
                        .clickable { selectedSubWidget = sec.first }
                        .padding(vertical = 6.dp, horizontal = 12.dp)
                ) {
                    Text(
                        text = sec.second,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (active) Color.Black else Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedSubWidget) {
                "notebook" -> NotebookLMWidgetSubView(viewModel)
                "spotify" -> SpotifyPlayerSubView(viewModel)
                "calendar" -> GoogleCalendarWidgetSubView(viewModel)
                "messenger" -> MessengerWidgetSubView(viewModel)
                "all" -> {
                    val cardBorderColor = if (viewModel.isDarkMode) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
                    val cardShape = RoundedCornerShape(24.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "🛠️ INTERACTIVE WORKSPACE NODES",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (viewModel.isDarkMode) Color.White else Color.Black,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Card 1: NotebookLM
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(130.dp)
                                    .clickable { selectedSubWidget = "notebook" }
                                    .border(1.dp, cardBorderColor, cardShape),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = cardShape
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("📓", fontSize = 28.sp)
                                    Column {
                                        Text("NotebookLM Node", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = CyberGreen)
                                        Text("Docs & context synthesis", fontSize = 9.sp, color = TechGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }

                            // Card 2: Spotify Player
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(130.dp)
                                    .clickable { selectedSubWidget = "spotify" }
                                    .border(1.dp, cardBorderColor, cardShape),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = cardShape
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("🎵", fontSize = 28.sp)
                                    Column {
                                        Text("Spotify Player", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = CyberGreen)
                                        Text(
                                            text = if (viewModel.isPlaying) "Playing: ${viewModel.currentTrack.title}" else "Audio is standby.",
                                            fontSize = 9.sp,
                                            color = TechGray,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Card 3: Google Calendar
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(130.dp)
                                    .clickable { selectedSubWidget = "calendar" }
                                    .border(1.dp, cardBorderColor, cardShape),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = cardShape
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("🗓️", fontSize = 28.sp)
                                    Column {
                                        Text("Google Calendar", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = CyberGreen)
                                        Text("Agendas & timeline sync", fontSize = 9.sp, color = TechGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }

                            // Card 4: Messenger
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(130.dp)
                                    .clickable { selectedSubWidget = "messenger" }
                                    .border(1.dp, cardBorderColor, cardShape),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = cardShape
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("💬", fontSize = 28.sp)
                                    Column {
                                        Text("Creator Messenger", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = CyberGreen)
                                        Text("Collaborators thread logs", fontSize = 9.sp, color = TechGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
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

// ---------------- SUB WIDGET: SPOTIFY PLAYER ----------------
@Composable
fun SpotifyPlayerSubView(viewModel: MainViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CyberGreen.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CozyDarkSurface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SPOTIFY WORKPLAYER", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = CyberGreen)
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(if (viewModel.isPlaying) Color.Green else TechGray, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Spinning Vinyl Animation!
            val infiniteTransition = rememberInfiniteTransition(label = "VinylSpin")
            val rotationAngle by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "AngleSpin"
            )

            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .graphicsLayer { rotationZ = if (viewModel.isPlaying) rotationAngle else 0f }
                    .border(4.dp, CozyColors.terminalBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Vinyl grooves lines drawings
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(color = CyberGreen.copy(alpha = 0.15f), style = Stroke(width = 1f), radius = 60.dp.toPx())
                    drawCircle(color = CyberGreen.copy(alpha = 0.15f), style = Stroke(width = 1f), radius = 45.dp.toPx())
                    drawCircle(color = CyberGreen.copy(alpha = 0.15f), style = Stroke(width = 1f), radius = 30.dp.toPx())
                }

                // Album Center sticker
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(CyberGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = viewModel.currentTrack.coverEmoji, fontSize = 20.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = viewModel.currentTrack.title,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Artist: ${viewModel.currentTrack.artist}",
                fontSize = 12.sp,
                color = TechGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Seek bar timeline progress
            val trackValPercent = viewModel.trackProgressSeconds.toFloat() / viewModel.currentTrack.durationSeconds.toFloat()
            LinearProgressIndicator(
                progress = { trackValPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = CyberGreen,
                trackColor = TechGray.copy(alpha = 0.2f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = viewModel.currentTrackProgressFormatted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = TechGray)
                Text(text = viewModel.currentTrackDurationFormatted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = TechGray)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Spotify playback interface controllers
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.prevTrack() }) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Prev Song", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                IconButton(
                    onClick = { viewModel.playPauseSpotify() },
                    modifier = Modifier
                        .background(CyberGreen, CircleShape)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = if (viewModel.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(onClick = { viewModel.nextTrack() }) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next Song", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

// ---------------- SUB WIDGET: GOOGLE CALENDAR ----------------
@Composable
fun GoogleCalendarWidgetSubView(viewModel: MainViewModel) {
    val events by viewModel.calendarEvents.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(CozyDarkSurface)
            .border(1.dp, CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text("GOOGLE CALENDAR TELEMETRY", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = CyberGreen)
        Spacer(modifier = Modifier.height(10.dp))

        // Simple event creator field
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = viewModel.newEventTitle,
                onValueChange = { viewModel.newEventTitle = it },
                placeholder = { Text("Event Title (e.g., Code Review)", fontSize = 11.sp) },
                maxLines = 1,
                modifier = Modifier
                    .weight(1.5f)
                    .height(44.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
            )
            TextField(
                value = viewModel.newEventTime,
                onValueChange = { viewModel.newEventTime = it },
                placeholder = { Text("Time (e.g. 3 PM)", fontSize = 11.sp) },
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
            )
            IconButton(
                onClick = { viewModel.addCalendarEvent() },
                modifier = Modifier
                    .background(CyberGreen, RoundedCornerShape(8.dp))
                    .size(44.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Agenda", tint = Color.Black)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (events.isEmpty()) {
                item {
                    Text("No agendas booked. Schedule things offline freely!", color = TechGray, fontSize = 11.sp)
                }
            } else {
                items(events) { ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.3f))
                            .border(1.dp, TechGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("🗓️", fontSize = 20.sp)
                            Column {
                                Text(text = ev.title, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "Agenda Time: ${ev.time}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = SolarLime)
                            }
                        }
                        IconButton(onClick = { viewModel.deleteCalendarEvent(ev.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Event", tint = Color.Red.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

// ---------------- SUB WIDGET: NOTEBOOKLM SYNTHESIS ----------------
@Composable
fun NotebookLMWidgetSubView(viewModel: MainViewModel) {
    val docList by viewModel.notebookDocs.collectAsStateWithLifecycle()
    val notebookChats by viewModel.notebookHistory.collectAsStateWithLifecycle()

    var activeNotebookView by remember { mutableStateOf("sources") } // "sources", "chat"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(CozyDarkSurface)
            .border(1.dp, CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("NOTEBOOKLM COMPASS", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = CyberGreen)

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black)
            ) {
                Text(
                    text = "Sources",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (activeNotebookView == "sources") CyberGreen else Color.White,
                    modifier = Modifier
                        .clickable { activeNotebookView = "sources" }
                        .padding(6.dp)
                )
                Text(
                    text = "SourceChat",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (activeNotebookView == "chat") CyberGreen else Color.White,
                    modifier = Modifier
                        .clickable { activeNotebookView = "chat" }
                        .padding(6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (activeNotebookView == "sources") {
            // Document creation pane
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.Black)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Add Technical File Workspace:", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = SolarLime)
                        Spacer(modifier = Modifier.height(6.dp))
                        TextField(
                            value = viewModel.newDocTitle,
                            onValueChange = { viewModel.newDocTitle = it },
                            placeholder = { Text("Title (e.g. Resistor values datasheet)", fontSize = 11.sp) },
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextField(
                            value = viewModel.newDocContent,
                            onValueChange = { viewModel.newDocContent = it },
                            placeholder = { Text("Contents of paper / notes...", fontSize = 11.sp) },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { viewModel.addNotebookDoc() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Upload Content Source Offline", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("ACTIVE SOURCE DIRECTORIES:", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = TechGray)
                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (docList.isEmpty()) {
                        item {
                            Text("No reference sources uploaded yet.", color = TechGray, fontSize = 11.sp)
                        }
                    } else {
                        items(docList) { doc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.2f))
                                    .border(1.dp, TechGray.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = doc.title, fontSize = 12.sp, color = CyberGreen, fontWeight = FontWeight.Bold)
                                    Text(text = doc.content, fontSize = 10.sp, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { viewModel.deleteNotebookDoc(doc.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove Source", tint = Color.Red.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Synthesis Chat
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Discuss specifically with reference documents using Gemini synthesis:",
                    fontSize = 10.sp,
                    color = TechGray
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (notebookChats.isEmpty()) {
                        item {
                            Text(
                                text = "Ask details about resistors or Ohm's Law cheat sheet context!",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = SolarLime,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    } else {
                        items(notebookChats) { chat ->
                            val isUser = chat.role == "user"
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                            ) {
                                Text(
                                    text = if (isUser) "YOU" else "NOTEBOOK SYNDICATE",
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = TechGray
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isUser) CyberGreen.copy(alpha = 0.15f) else Color.Black)
                                        .border(1.dp, if (isUser) CyberGreen else TechGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(text = chat.text, fontSize = 12.sp, color = Color.White)
                                }
                            }
                        }
                    }

                    if (viewModel.isNotebookGenerating) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), color = CyberGreen, strokeWidth = 1.5.dp)
                                Text("Synthesizing information...", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = TechGray)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = viewModel.notebookChatInput,
                        onValueChange = { viewModel.notebookChatInput = it },
                        placeholder = { Text("e.g. Explain Ohm's law details...", fontSize = 11.sp) },
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
                    )
                    IconButton(
                        onClick = { viewModel.askNotebookLM() },
                        modifier = Modifier
                            .background(CyberGreen, RoundedCornerShape(8.dp))
                            .size(44.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Query Notebook", tint = Color.Black)
                    }
                }
            }
        }
    }
}

// ---------------- SUB WIDGET: CREATOR MESSENGER ----------------
@Composable
fun MessengerWidgetSubView(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(CozyDarkSurface)
            .border(1.dp, CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text("CREATOR MESSENGER GRID", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = CyberGreen)
        Spacer(modifier = Modifier.height(10.dp))

        // Chat conversation log list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.messengerLog) { msg ->
                val isMe = msg.first == "You"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                ) {
                    Text(
                        text = msg.first,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = TechGray
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isMe) CyberGreen.copy(alpha = 0.15f) else Color.Black)
                            .border(1.dp, if (isMe) CyberGreen else TechGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(text = msg.second, fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Interactive simulated Quick reply templates!
        Text("Quick-Tap Replies to Alice & Bob:", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = SolarLime)
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val suggestions = Pair("Awesome! Let's build.", "Ready to deploy code! 🚀")
            Button(
                onClick = { viewModel.sendMessengerReply("Alice (Gerber Team)", suggestions.first) },
                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.terminalBackground),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(suggestions.first, fontSize = 10.sp, color = Color.White, maxLines = 1)
            }

            Button(
                onClick = { viewModel.sendMessengerReply("Bob (Cozy Lab)", suggestions.second) },
                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.terminalBackground),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(suggestions.second, fontSize = 10.sp, color = Color.White, maxLines = 1)
            }
        }
    }
}
