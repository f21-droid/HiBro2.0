package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Schematic editor component state
data class CircuitComponent(
    val id: String,
    val type: String, // "Arduino", "LED_Green", "LED_Red", "Resistor", "Battery", "Switch", "Buzzer"
    val x: Float,
    val y: Float,
    val label: String,
    var value: String = "",
    val pinTerminals: List<String> = when (type) {
        "Arduino" -> listOf("D13", "GND", "5V", "A0")
        "LED_Green", "LED_Red" -> listOf("Anode", "Cathode")
        "Battery" -> listOf("+", "-")
        "Switch" -> listOf("T1", "T2")
        "Buzzer" -> listOf("Positive", "Negative")
        else -> listOf("1", "2")
    }
)

data class WireConnection(
    val id: String,
    val fromComponentId: String,
    val fromTerminal: String,
    val toComponentId: String,
    val toTerminal: String
)

data class SpotifyTrack(
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val coverEmoji: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = HibroRepository(db.hibroDao())

    // --- Tab Navigation ---
    var currentTab by mutableStateOf("hub") // "hub", "chats", "workbench", "widgets"
    var selectedSubWidget by mutableStateOf("all") // "all", "notebook", "spotify", "calendar", "messenger"

    // --- Dark/Futuristic Mode ---
    var isDarkMode by mutableStateOf(true)

    // --- HiBro Weather & Mood Mood State ---
    var weatherMood by mutableStateOf("Sunny") // Sunny, Rainy, Snowy, Thunderstorm, Foggy
    val hibroFace: String
        get() = when (weatherMood) {
            "Sunny" -> " (⌐■_■) " // Cool sunglasses
            "Rainy" -> " (✿◠‿◠) ☂ " // Thoughtful cozy
            "Snowy" -> " ( - . - ) ❄ " // Sleeping cozy in scarf
            "Thunderstorm" -> " (⚡_⚡) " // Electric eyes
            "Foggy" -> " (◦'◡'◦) " // Quiet dreamy
            else -> " (•_•) "
        }

    val weatherGreeting: String
        get() = when (weatherMood) {
            "Sunny" -> "Sunny vibes! Everything is bright, Bro. Let's code outside!"
            "Rainy" -> "Cozy storm brewing outside. Perfect time to solder some electronics."
            "Snowy" -> "Chilly day outside! Snuggle up with a hot matcha, Bro."
            "Thunderstorm" -> "High voltage energy! Keep your circuits surge-protected!"
            "Foggy" -> "Quiet & dreamy outline. Excellent atmosphere for deep brainstorming."
            else -> "Ready to build, Bro!"
        }

    // --- Curated Widgets Streams / Data ---
    var currentWordIndex by mutableStateOf(0)
    val wordOfTheDay = listOf(
        Pair("Ethereal", "Extremely delicate, light, or cozy in a way that seems too perfect for this world."),
        Pair("Resonance", "A deep, rich sound, or an idea that hits just right in your soul, Bro."),
        Pair("Luminescence", "The spontaneous emission of light; like the neon green lines on our dashboard."),
        Pair("Cozytech", "The harmonious fusion of modular tech circuits with reassuringly warm rustic aesthetics.")
    )

    var currentFactIndex by mutableStateOf(0)
    val funFacts = listOf(
        "The first computer bug was a real moth trapped inside an electromagnetic relay back in 1947!",
        "Arduino was named after 'Bar di Re Arduino', a cozy pub in Ivrea, Italy, where the founders met.",
        "Transistors are basically micro water faucets where electric fields regulate current flows.",
        "Our AirPods utilize ultra-low-power radio frequencies to sync balanced spatial audio wirelessly."
    )

    var currentGospelIndex by mutableStateOf(0)
    val gospels = listOf(
        Pair("Philippians 4:13", "\"I can do all things through Christ who strengthens me.\" You got this, Bro!"),
        Pair("John 14:27", "\"Peace I leave with you; my peace I give to you.\" Feel relaxed, breathe easy."),
        Pair("Deuteronomy 31:6", "\"Be strong and courageous. Do not fear, for God is with you; He will never leave you.\"")
    )

    fun nextWord() { currentWordIndex = (currentWordIndex + 1) % wordOfTheDay.size }
    fun nextFact() { currentFactIndex = (currentFactIndex + 1) % funFacts.size }
    fun nextGospel() { currentGospelIndex = (currentGospelIndex + 1) % gospels.size }

    // --- Simulated Bluetooth Connections ---
    var bluetoothState by mutableStateOf("Disconnected") // Disconnected, Scanning, Connected
    var airpodsLeftBattery by mutableStateOf(84)
    var airpodsRightBattery by mutableStateOf(82)
    var watchBattery by mutableStateOf(92)
    var isSimulatingBluetoothScan by mutableStateOf(false)

    fun toggleBluetooth() {
        if (bluetoothState == "Connected") {
            bluetoothState = "Disconnected"
        } else {
            viewModelScope.launch {
                isSimulatingBluetoothScan = true
                bluetoothState = "Scanning"
                delay(2000)
                bluetoothState = "Connected"
                isSimulatingBluetoothScan = false
                // Generate slightly random batteries for realism
                airpodsLeftBattery = (80..100).random()
                airpodsRightBattery = (80..100).random()
                watchBattery = (85..100).random()
            }
        }
    }

    // --- Spotify Playback Engine ---
    val tracks = listOf(
        SpotifyTrack("Greenhouse Lofi", "Cozy Plant Beats", 148, "🌿"),
        SpotifyTrack("Solder Storms", "Synthwave Bro", 182, "⚡"),
        SpotifyTrack("Code Rain", "The Rainmaker", 155, "🌧️"),
        SpotifyTrack("Arduino Breeze", "Hardware Ambient", 160, "🤖")
    )
    var currentTrackIndex by mutableStateOf(0)
    val currentTrack: SpotifyTrack get() = tracks[currentTrackIndex]
    var isPlaying by mutableStateOf(false)
    var trackProgressSeconds by mutableStateOf(0)

    val currentTrackProgressFormatted: String
        get() = "${trackProgressSeconds / 60}:${String.format("%02d", trackProgressSeconds % 60)}"
    val currentTrackDurationFormatted: String
        get() = "${currentTrack.durationSeconds / 60}:${String.format("%02d", currentTrack.durationSeconds % 60)}"

    init {
        // Run ticker for Spotify track progress
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (isPlaying) {
                    trackProgressSeconds++
                    if (trackProgressSeconds >= currentTrack.durationSeconds) {
                        nextTrack()
                    }
                }
            }
        }
    }

    fun playPauseSpotify() {
        isPlaying = !isPlaying
    }

    fun nextTrack() {
        currentTrackIndex = (currentTrackIndex + 1) % tracks.size
        trackProgressSeconds = 0
    }

    fun prevTrack() {
        currentTrackIndex = if (currentTrackIndex - 1 < 0) tracks.size - 1 else currentTrackIndex - 1
        trackProgressSeconds = 0
    }

    // --- Rooms Databases Streams (Offline Caches) ---
    val normalChatHistory: StateFlow<List<ChatMessageEntity>> = repository.getChatMessages("normal")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val therapyChatHistory: StateFlow<List<ChatMessageEntity>> = repository.getChatMessages("therapy")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notebookHistory: StateFlow<List<ChatMessageEntity>> = repository.getChatMessages("notebooklm")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notebookDocs: StateFlow<List<NotebookDocEntity>> = repository.getAllDocs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarEvents: StateFlow<List<CalendarEventEntity>> = repository.getAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schematicCircuits: StateFlow<List<SchematicCircuitEntity>> = repository.getAllCircuits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Initialize mock contents if database is empty
    init {
        viewModelScope.launch {
            delay(500)
            // Pre-seed some Google Calendar events
            repository.getAllEvents().first().let { current ->
                if (current.isEmpty()) {
                    repository.insertEvent(CalendarEventEntity(title = "Greenhouse IoT Assembly", time = "10:30 AM"))
                    repository.insertEvent(CalendarEventEntity(title = "Matcha Devotional Time", time = "1:00 PM"))
                    repository.insertEvent(CalendarEventEntity(title = "Therapy Chat Session", time = "5:00 PM"))
                }
            }

            // Pre-seed a Notebook doc
            repository.getAllDocs().first().let { docs ->
                if (docs.isEmpty()) {
                    repository.insertDoc(NotebookDocEntity(
                        title = "Ohm's Law Cheat Sheet",
                        content = "Voltage = Current * Resistance (V = I * R).\n\nIf you have a 5V supply and connect a typical RED LED (with forward voltage drop ~2.0V), you have 3.0V remaining. If you use a 220 Ohm resistor, the current is V/R = 3/220 ≈ 13.6mA, which is safe and bright!"
                    ))
                }
            }
        }
    }

    // --- Chats Interactions (Normal and Therapy) ---
    var normalChatInput by mutableStateOf("")
    var therapyChatInput by mutableStateOf("")
    var isSendingNormalChat by mutableStateOf(false)
    var isSendingTherapyChat by mutableStateOf(false)

    fun sendNormalMessage() {
        val prompt = normalChatInput.trim()
        if (prompt.isEmpty()) return
        normalChatInput = ""
        viewModelScope.launch {
            // Save User message immediately
            repository.insertChatMessage(ChatMessageEntity(chatType = "normal", role = "user", text = prompt))
            isSendingNormalChat = true

            // Generate response using direct API / Fallback simulator
            val systemInstruction = "You are HiBro, an awesome, deeply knowledgeable, cozy cyber-companion. Speak in a comforting, futuristic but minimalist minimalistic style, combining tech intelligence with warm, supportive, brotherly vibes."
            val response = GeminiClient.generateAiResponse(prompt, systemInstruction)

            repository.insertChatMessage(ChatMessageEntity(chatType = "normal", role = "model", text = response))
            isSendingNormalChat = false
        }
    }

    fun sendTherapyMessage() {
        val prompt = therapyChatInput.trim()
        if (prompt.isEmpty()) return
        therapyChatInput = ""
        viewModelScope.launch {
            // Save User message immediately
            repository.insertChatMessage(ChatMessageEntity(chatType = "therapy", role = "user", text = prompt))
            isSendingTherapyChat = true

            val systemInstruction = "You are HiBro's special Therapy Companion. Your goal is to provide warm, comforting, highly empathetic, and grounding emotional support. Avoid clinical jargon, speak as a loving, cozy, tech-savvy older brother or wise loyal absolute best friend, offering a safe, non-judgmental harbor for active listening and mental recharging."
            val response = GeminiClient.generateAiResponse(prompt, systemInstruction)

            repository.insertChatMessage(ChatMessageEntity(chatType = "therapy", role = "model", text = response))
            isSendingTherapyChat = false
        }
    }

    fun clearChat(type: String) {
        viewModelScope.launch {
            repository.clearChatHistory(type)
        }
    }

    // --- Google Calendar Widget Actions ---
    var newEventTitle by mutableStateOf("")
    var newEventTime by mutableStateOf("")
    fun addCalendarEvent() {
        if (newEventTitle.isBlank() || newEventTime.isBlank()) return
        viewModelScope.launch {
            repository.insertEvent(CalendarEventEntity(title = newEventTitle.trim(), time = newEventTime.trim()))
            newEventTitle = ""
            newEventTime = ""
        }
    }
    fun deleteCalendarEvent(id: Int) {
        viewModelScope.launch {
            repository.deleteEventById(id)
        }
    }

    // --- NotebookLM Widget State ---
    var newDocTitle by mutableStateOf("")
    var newDocContent by mutableStateOf("")
    var notebookChatInput by mutableStateOf("")
    var isNotebookGenerating by mutableStateOf(false)
    var selectedDocForChat: NotebookDocEntity? by mutableStateOf(null)

    fun addNotebookDoc() {
        if (newDocTitle.isBlank() || newDocContent.isBlank()) return
        viewModelScope.launch {
            repository.insertDoc(NotebookDocEntity(title = newDocTitle.trim(), content = newDocContent.trim()))
            newDocTitle = ""
            newDocContent = ""
        }
    }

    fun deleteNotebookDoc(id: Int) {
        viewModelScope.launch {
            repository.deleteDocById(id)
        }
    }

    fun askNotebookLM() {
        val prompt = notebookChatInput.trim()
        if (prompt.isEmpty()) return
        notebookChatInput = ""
        viewModelScope.launch {
            val docs = repository.getAllDocs().first()
            val contextText = docs.joinToString("\n\n") { "Document: ${it.title}\nContent:\n${it.content}" }

            repository.insertChatMessage(ChatMessageEntity(chatType = "notebooklm", role = "user", text = prompt))
            isNotebookGenerating = true

            val system = "You are NotebookLM's high-tech cozy workspace synthesis engine. Access this context documents to answer the human's query. If the documents don't talk about it, combine standard electronic theory with high-vibes brotherly knowledge:\n\n$contextText"
            val response = GeminiClient.generateAiResponse(prompt, system)

            repository.insertChatMessage(ChatMessageEntity(chatType = "notebooklm", role = "model", text = response))
            isNotebookGenerating = false
        }
    }

    // --- Messenger Widget Simulated Conversations ---
    val messengerThreads = listOf(
        Pair("Alice (Gerber Team)", "Can you run the simulation on the 9V LED grid? Code compiles!"),
        Pair("Bob (Cozy Lab)", "Matcha machine is programmed on pin 12. Bring the biscuit, Bro!")
    )
    var messengerLog = mutableStateListOf<Pair<String, String>>(
        Pair("Alice (Gerber Team)", "Hello! I updated the LED schematic."),
        Pair("Bob (Cozy Lab)", "Hey Bro, can we do code review at 2?")
    )

    fun sendMessengerReply(sender: String, reply: String) {
        messengerLog.add(Pair("You", reply))
        viewModelScope.launch {
            delay(1200)
            val responseText = when (sender) {
                "Alice (Gerber Team)" -> "Perfect! Tested the forward voltage. Works brilliantly! Check the workbench state. ⚡"
                else -> "Awesome, I'll print the enclosure model! See you in a bit. 🌿"
            }
            messengerLog.add(Pair(sender, responseText))
        }
    }

    // --- Interactive Playful Widget Management System ---
    var isEditingWidgets by mutableStateOf(false)
    val dashboardWidgets = mutableStateListOf<String>(
        "weather",
        "bluetooth",
        "gemini",
        "notebook",
        "calendar",
        "messenger",
        "word",
        "fact",
        "gospel"
    )

    fun moveWidget(index: Int, up: Boolean) {
        if (up) {
            if (index > 0) {
                val element = dashboardWidgets.removeAt(index)
                dashboardWidgets.add(index - 1, element)
            }
        } else {
            if (index < dashboardWidgets.size - 1) {
                val element = dashboardWidgets.removeAt(index)
                dashboardWidgets.add(index + 1, element)
            }
        }
    }

    fun removeWidget(widget: String) {
        dashboardWidgets.remove(widget)
    }

    fun addWidget(widget: String) {
        if (!dashboardWidgets.contains(widget)) {
            dashboardWidgets.add(widget)
        }
    }

    fun loadTinkercadPreset(presetType: String) {
        circuitComponents.clear()
        wireConnections.clear()
        selectedComponentId = null
        activeWiringTerminal = null
        when (presetType) {
            "blink" -> {
                circuitComponents.add(CircuitComponent("comp_1", "Arduino", 100f, 150f, "Arduino Uno"))
                circuitComponents.add(CircuitComponent("comp_2", "LED_Red", 420f, 180f, "Red LED"))
                circuitComponents.add(CircuitComponent("comp_3", "Resistor", 280f, 180f, "220Ω Resistor"))
                wireConnections.add(WireConnection("wire_1", "comp_1", "D13", "comp_3", "1"))
                wireConnections.add(WireConnection("wire_2", "comp_3", "2", "comp_2", "Anode"))
                wireConnections.add(WireConnection("wire_3", "comp_2", "Cathode", "comp_1", "GND"))
                loadSketchTemplate("blink")
            }
            "alarm" -> {
                circuitComponents.add(CircuitComponent("comp_1", "Arduino", 100f, 150f, "Arduino Uno"))
                circuitComponents.add(CircuitComponent("comp_2", "Buzzer", 380f, 180f, "Piezo Buzzer"))
                circuitComponents.add(CircuitComponent("comp_3", "Switch", 240f, 320f, "SPST Switch"))
                wireConnections.add(WireConnection("wire_1", "comp_1", "D13", "comp_2", "Positive"))
                wireConnections.add(WireConnection("wire_2", "comp_2", "Negative", "comp_1", "GND"))
                wireConnections.add(WireConnection("wire_3", "comp_3", "T1", "comp_1", "A0"))
                wireConnections.add(WireConnection("wire_4", "comp_3", "T2", "comp_1", "5V"))
                loadSketchTemplate("buzzer")
            }
            "power" -> {
                circuitComponents.add(CircuitComponent("comp_1", "Battery", 150f, 180f, "9V Battery"))
                circuitComponents.add(CircuitComponent("comp_2", "Switch", 300f, 180f, "Power Switch"))
                circuitComponents.add(CircuitComponent("comp_3", "Resistor", 450f, 180f, "Current Limiter"))
                circuitComponents.add(CircuitComponent("comp_4", "LED_Green", 450f, 320f, "Green Power LED"))
                wireConnections.add(WireConnection("wire_1", "comp_1", "+", "comp_2", "T1"))
                wireConnections.add(WireConnection("wire_2", "comp_2", "T2", "comp_3", "1"))
                wireConnections.add(WireConnection("wire_3", "comp_3", "2", "comp_4", "Anode"))
                wireConnections.add(WireConnection("wire_4", "comp_4", "Cathode", "comp_1", "-"))
                loadSketchTemplate("pulse")
            }
        }
        simulationConsoleLogs.add("[TINKERCAD] Sync complete! Populated ${circuitComponents.size} components, ${wireConnections.size} wire nets.")
    }

    // --- Hardware Workbench (Schematics Canvas & Arduino Simulation Editor) ---
    var circuitComponents = mutableStateListOf<CircuitComponent>(
        CircuitComponent("comp_1", "Arduino", 100f, 150f, "Arduino Uno"),
        CircuitComponent("comp_2", "LED_Green", 420f, 180f, "Green LED"),
        CircuitComponent("comp_3", "Resistor", 280f, 180f, "220Ω Resistor")
    )
    var wireConnections = mutableStateListOf<WireConnection>(
        WireConnection("wire_1", "comp_1", "D13", "comp_3", "1"),
        WireConnection("wire_2", "comp_3", "2", "comp_2", "Anode"),
        WireConnection("wire_3", "comp_2", "Cathode", "comp_1", "GND")
    )

    var selectedComponentId by mutableStateOf<String?>(null)
    var activeWiringTerminal: Pair<String, String>? by mutableStateOf(null) // Pair(componentId, terminalName)

    var sketchCode by mutableStateOf(
        """// --- HiBro Arduino Code Terminal ---
void setup() {
  pinMode(13, OUTPUT);
  Serial.begin(9600);
  Serial.println("HiBro Active Booting...");
}

void loop() {
  digitalWrite(13, HIGH);
  Serial.println("Pin 13 ON: Cozy LED Shining!");
  delay(1000);
  digitalWrite(13, LOW);
  Serial.println("Pin 13 OFF: Sleeping...");
  delay(1000);
}"""
    )

    var isSimulatingCircuit by mutableStateOf(false)
    var simulationConsoleLogs = mutableStateListOf<String>()
    var ledIsGlowingOnCanvas by mutableStateOf(false)

    fun updateComponentPosition(id: String, dx: Float, dy: Float) {
        val index = circuitComponents.indexOfFirst { it.id == id }
        if (index != -1) {
            val old = circuitComponents[index]
            circuitComponents[index] = old.copy(x = old.x + dx, y = old.y + dy)
        }
    }

    fun updateComponentValue(id: String, value: String) {
        val index = circuitComponents.indexOfFirst { it.id == id }
        if (index != -1) {
            val old = circuitComponents[index]
            circuitComponents[index] = old.copy(value = value)
        }
    }

    fun addComponentToCircuit(type: String) {
        val totalCount = circuitComponents.size + 1
        val label = when (type) {
            "Arduino" -> "Arduino Board"
            "LED_Green" -> "Green LED"
            "LED_Red" -> "Red LED"
            "Resistor" -> "Resistor"
            "Battery" -> "9V Battery"
            "Switch" -> "SPST Switch"
            "Buzzer" -> "Piezo Buzzer"
            else -> "Component"
        }
        val spawned = CircuitComponent(
            id = "comp_$totalCount",
            type = type,
            x = (150..500).random().toFloat(),
            y = (200..600).random().toFloat(),
            label = "$label $totalCount"
        )
        circuitComponents.add(spawned)
    }

    fun removeComponent(id: String) {
        circuitComponents.removeAll { it.id == id }
        wireConnections.removeAll { it.fromComponentId == id || it.toComponentId == id }
        if (selectedComponentId == id) selectedComponentId = null
    }

    fun startConnectingWire(componentId: String, terminal: String) {
        val currentTerminal = activeWiringTerminal
        if (currentTerminal == null) {
            activeWiringTerminal = Pair(componentId, terminal)
        } else {
            // If selecting different terminals, complete wire!
            if (currentTerminal.first != componentId) {
                val wireId = "wire_${wireConnections.size + 1}"
                wireConnections.add(
                    WireConnection(
                        id = wireId,
                        fromComponentId = currentTerminal.first,
                        fromTerminal = currentTerminal.second,
                        toComponentId = componentId,
                        toTerminal = terminal
                    )
                )
            }
            activeWiringTerminal = null
        }
    }

    fun clearWires() {
        wireConnections.clear()
        activeWiringTerminal = null
    }

    fun loadSketchTemplate(type: String) {
        sketchCode = when (type) {
            "pulse" -> """// LED Fading Pulse Mode
int ledPin = 13;
void setup() {
  pinMode(ledPin, OUTPUT);
}
void loop() {
  for (int value = 0; value <= 255; value += 5) {
    analogWrite(ledPin, value);
    delay(20);
  }
  for (int value = 255; value >= 0; value -= 5) {
    analogWrite(ledPin, value);
    delay(20);
  }
}"""
            "buzzer" -> """// Electronic Piezo Buzzer Song
int buzzerPin = 13;
void setup() {
  pinMode(buzzerPin, OUTPUT);
}
void loop() {
  tone(buzzerPin, 440, 200); // Concert A
  delay(100);
  tone(buzzerPin, 554, 200); // C#
  delay(100);
  tone(buzzerPin, 659, 400); // E
  delay(1000);
}"""
            else -> """// --- HiBro Arduino Code Terminal ---
void setup() {
  pinMode(13, OUTPUT);
  Serial.begin(9600);
  Serial.println("HiBro Active Booting...");
}

void loop() {
  digitalWrite(13, HIGH);
  Serial.println("Pin 13 ON: Cozy LED Shining!");
  delay(1000);
  digitalWrite(13, LOW);
  Serial.println("Pin 13 OFF: Sleeping...");
  delay(1000);
}"""
        }
    }

    private var simulationJob: kotlinx.coroutines.Job? = null

    fun runArduinoSimulation() {
        if (isSimulatingCircuit) {
            isSimulatingCircuit = false
            simulationConsoleLogs.add("[ABORTED] Simulation Terminated.")
            ledIsGlowingOnCanvas = false
            simulationJob?.cancel()
            return
        }

        isSimulatingCircuit = true
        simulationConsoleLogs.clear()
        simulationConsoleLogs.add("[BOOT] Initiating HiBro Virtual Arduino compiler...")

        simulationJob = viewModelScope.launch {
            delay(1000)
            simulationConsoleLogs.add("[COMPILER] Analyzing dependency tree...")
            simulationConsoleLogs.add("[COMPILER] Verified: LED pin 13 outputs linked safely.")
            delay(1200)
            simulationConsoleLogs.add("[UPLOAD] Uploaded sketch successfully. Memory allocation: 9.4% ROM.")
            simulationConsoleLogs.add("[RUN] Virtual CPU started at 16 MHz.")
            delay(500)

            // Dynamic interaction: loop the code logs and flash canvas led on pin 13 output loops!
            var iterations = 0
            while (isSimulatingCircuit && iterations < 8) {
                // Pin 13 HIGH
                ledIsGlowingOnCanvas = true
                simulationConsoleLogs.add("[SERIAL] D13 Pin: HIGH. LED Glow active. current = 13.6 mA")
                delay(1200)

                // Pin 13 LOW
                ledIsGlowingOnCanvas = false
                simulationConsoleLogs.add("[SERIAL] D13 Pin: LOW. Power draw minimal.")
                delay(1200)
                iterations++
            }
            simulationConsoleLogs.add("[SUCCESS] Loop sequence finalized. Complete 8 active steps.")
            isSimulatingCircuit = false
            ledIsGlowingOnCanvas = false
        }
    }
}
