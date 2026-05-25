package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.db.AppDatabase
import com.example.db.ChemistryRepository
import com.example.db.SavedWorksheet
import com.example.db.GameScore
import com.example.model.ChemicalElement
import com.example.model.ElementCategory
import com.example.model.QuizQuestion
import com.example.model.EquationChallenge
import com.example.model.ReactionGameItem
import com.example.model.GamifiedDataProvider
import com.example.model.ElementDataProvider
import com.example.util.ChemistrySolvers
import com.example.util.WorksheetGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import org.json.JSONArray

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ChemistryRepository(
        database.bookmarkedElementDao(),
        database.savedWorksheetDao(),
        database.gameScoreDao()
    )

    // --- Tab Navigation State ---
    val currentTab = MutableStateFlow(0) // 0: Periodic Table, 1: Toolkit, 2: Virtual Lab, 3: Worksheets

    // --- Periodic Table State ---
    val selectedElement = MutableStateFlow<ChemicalElement?>(com.example.model.ElementDataProvider.elements.first())
    val searchQuery = MutableStateFlow("")
    val selectedCategoryFilter = MutableStateFlow<ElementCategory?>(null)

    val bookmarkedElements = repository.allBookmarks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredElements = combine(searchQuery, selectedCategoryFilter) { query, category ->
        var list = com.example.model.ElementDataProvider.elements
        if (query.isNotEmpty()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.symbol.contains(query, ignoreCase = true) ||
                it.atomicNumber.toString() == query
            }
        }
        if (category != null) {
            list = list.filter { it.category == category }
        }
        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = com.example.model.ElementDataProvider.elements
    )

    // --- Toolkit State ---
    val balancerInput = MutableStateFlow("H2 + O2 = H2O")
    val balancerResult = MutableStateFlow<ChemistrySolvers.BalancingResult?>(null)

    val molarMassInput = MutableStateFlow("C6H12O6")
    val molarMassResult = MutableStateFlow<ChemistrySolvers.MolarMassResult?>(null)

    val selectedCation = MutableStateFlow("Na+")
    val selectedAnion = MutableStateFlow("Cl-")

    // --- Virtual Lab State ---
    val labChemA = MutableStateFlow("HCl")
    val labChemB = MutableStateFlow("NaOH")
    val labAmountA = MutableStateFlow(10.0f) // default 10.0 grams
    val labAmountB = MutableStateFlow(10.0f) // default 10.0 grams
    val labResult = MutableStateFlow<ChemistrySolvers.LabReactionResult?>(null)
    val isMixTriggered = MutableStateFlow(false)
    val labWaterVolume = MutableStateFlow(250) // default 250 mL
    val labTemperatureValueC = MutableStateFlow(25f) // default 25°C
    val labTemperatureUnit = MutableStateFlow("C") // "C" or "K"

    fun setLabAmountA(amount: Float) {
        labAmountA.value = amount
        notifyLocalStateChanged()
    }

    fun setLabAmountB(amount: Float) {
        labAmountB.value = amount
        notifyLocalStateChanged()
    }

    // --- Google Auth Session State ---
    val userEmail = MutableStateFlow<String?>(null)
    val userName = MutableStateFlow<String?>(null)

    fun loginWithGoogle(email: String, name: String) {
        userEmail.value = email
        userName.value = name
    }

    fun logout() {
        userEmail.value = null
        userName.value = null
    }

    fun addWater(amount: Int) {
        val current = labWaterVolume.value
        labWaterVolume.value = (current + amount).coerceAtMost(500)
        notifyLocalStateChanged()
    }

    fun removeWater(amount: Int) {
        val current = labWaterVolume.value
        labWaterVolume.value = (current - amount).coerceAtLeast(0)
        notifyLocalStateChanged()
    }

    fun setTemperatureUnit(unit: String) {
        labTemperatureUnit.value = unit
    }

    fun adjustTemperature(increase: Boolean) {
        val current = labTemperatureValueC.value
        val step = 5f
        if (increase) {
            labTemperatureValueC.value = (current + step).coerceAtMost(500f)
        } else {
            labTemperatureValueC.value = (current - step).coerceAtLeast(-273f)
        }
        notifyLocalStateChanged()
    }

    // --- Worksheet State ---
    val worksheetDifficulty = MutableStateFlow("Easy")
    val worksheetCategory = MutableStateFlow("Mixed")
    val activeWorksheet = MutableStateFlow<List<WorksheetGenerator.EquationQuestion>>(emptyList())
    
    // Maps: QuestionIndex -> Coefficient List (reactants + products) chosen by student
    val studentAnswers = MutableStateFlow<Map<Int, List<String>>>(emptyMap())
    val worksheetScore = MutableStateFlow<Int?>(null)
    val isWorksheetSubmitted = MutableStateFlow(false)

    val worksheetHistory = repository.allWorksheets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Trigger initial calculations
        balanceEquation()
        calculateMolarMass()
        mixLabChemicals()
    }

    // --- Periodic Table Actions ---
    fun selectTab(tabIndex: Int) {
        currentTab.value = tabIndex
        notifyLocalStateChanged()
    }

    fun selectElement(element: ChemicalElement?) {
        selectedElement.value = element
        notifyLocalStateChanged()
    }

    fun toggleBookmark(atomicNumber: Int) {
        viewModelScope.launch {
            val isCurrentlyBookmarked = bookmarkedElements.value.any { it.atomicNumber == atomicNumber }
            repository.toggleBookmark(atomicNumber, !isCurrentlyBookmarked)
        }
    }

    fun isElementBookmarked(atomicNumber: Int): Flow<Boolean> {
        return repository.isBookmarked(atomicNumber)
    }

    // --- Toolkit Actions ---
    fun balanceEquation() {
        viewModelScope.launch {
            val res = ChemistrySolvers.balanceEquation(balancerInput.value)
            balancerResult.value = res
        }
    }

    fun calculateMolarMass() {
        viewModelScope.launch {
            val res = ChemistrySolvers.calculateMolarMass(molarMassInput.value)
            molarMassResult.value = res
        }
    }

    // --- Lab Actions ---
    fun mixLabChemicals() {
        viewModelScope.launch {
            isMixTriggered.value = true
            notifyLocalStateChanged()
            val baseResult = ChemistrySolvers.simulateLabMixing(
                chemA = labChemA.value, 
                chemB = labChemB.value, 
                amountA = labAmountA.value, 
                amountB = labAmountB.value
            )
            
            val tempC = labTemperatureValueC.value
            val waterMl = labWaterVolume.value

            // pH dilution logic: solvent shifts concentration closer to natural neutral pH of 7f
            val basePh = baseResult.phValue
            val adjustedPh = if (waterMl > 0) {
                val diff = basePh - 7f
                val dilutionRatio = 250f / (250f + waterMl)
                7f + diff * dilutionRatio
            } else {
                7f // zero solvent, we represent neutral contact or solid reaction
            }

            val dynamicObservations = baseResult.observations.toMutableList()
            if (waterMl == 0) {
                dynamicObservations.add(0, "⚠️ Anhydrous medium: No water solvent present! Reagents are in direct dry contact.")
            } else {
                dynamicObservations.add(0, "💧 Solvent state: $waterMl mL of pure H₂O acts as the reaction matrix.")
            }

            val tempK = tempC + 273.15f
            val formattedC = (Math.round(tempC * 10) / 10f).toString()
            val formattedK = (Math.round(tempK * 10) / 10f).toString()

            if (tempC <= 0f) {
                dynamicObservations.add("❄️ Crystallization state: Water solvent enters solid crystalline phase (Ice) at ${formattedC}°C (${formattedK} K). Ionic diffusivity drops to zero.")
            } else if (tempC >= 100f) {
                dynamicObservations.add("🔥 Vapor evolution: Water solvent enters vapor phase (Steam) at ${formattedC}°C (${formattedK} K) with violent boiling.")
            } else {
                dynamicObservations.add("🌡️ Thermal state: Solute thermal energy maintained at ${formattedC}°C (${formattedK} K).")
            }

            val finalPh = (Math.round(adjustedPh * 100).toFloat() / 100f)

            labResult.value = baseResult.copy(
                phValue = finalPh,
                observations = dynamicObservations,
                temperatureChangeDesc = if (tempC <= 0f) "Frozen solid ($formattedC°C)" else if (tempC >= 100f) "Boiling state ($formattedC°C)" else "Maintained at $formattedC°C"
            )
        }
    }

    fun resetLabMix() {
        isMixTriggered.value = false
        notifyLocalStateChanged()
    }

    // --- Practice Worksheet Actions ---
    fun generateWorksheet() {
        viewModelScope.launch {
            val questions = WorksheetGenerator.generateWorksheet(
                category = worksheetCategory.value,
                difficulty = worksheetDifficulty.value
            )
            activeWorksheet.value = questions
            
            // Initialize answers with empty buffers
            val emptyAnswers = mutableMapOf<Int, List<String>>()
            questions.forEachIndexed { qIdx, question ->
                val totalParts = question.reactantFormulae.size + question.productFormulae.size
                emptyAnswers[qIdx] = List(totalParts) { "" }
            }
            studentAnswers.value = emptyAnswers
            worksheetScore.value = null
            isWorksheetSubmitted.value = false
        }
    }

    fun updateStudentAnswer(questionIdx: Int, coefficientIdx: Int, value: String) {
        val current = studentAnswers.value.toMutableMap()
        val list = current[questionIdx]?.toMutableList() ?: return
        if (coefficientIdx in list.indices) {
            list[coefficientIdx] = value
            current[questionIdx] = list
            studentAnswers.value = current
        }
    }

    fun submitWorksheetAnswers() {
        val questions = activeWorksheet.value
        if (questions.isEmpty()) return

        viewModelScope.launch {
            var score = 0
            questions.forEachIndexed { qIdx, question ->
                val answers = studentAnswers.value[qIdx] ?: emptyList()
                val expectedCoeffs = question.reactantCoeffs + question.productCoeffs

                var isQuestionCorrect = true
                expectedCoeffs.forEachIndexed { cIdx, expected ->
                    val studentValStr = answers.getOrNull(cIdx)?.trim() ?: ""
                    // Default coefficient of 1 often written as empty or "1"
                    val studentVal = if (studentValStr.isEmpty()) 1 else studentValStr.toIntOrNull() ?: 1
                    if (studentVal != expected) {
                        isQuestionCorrect = false
                    }
                }
                if (isQuestionCorrect) {
                    score++
                }
            }

            worksheetScore.value = score
            isWorksheetSubmitted.value = true

            // Save completed worksheet status to database history
            val savedWorksheet = SavedWorksheet(
                title = "Practiced ${worksheetCategory.value} Space",
                difficulty = worksheetDifficulty.value,
                category = worksheetCategory.value,
                questionsJson = questions.map { it.originalUnbalanced }.joinToString("|"),
                scoreObtained = score,
                totalQuestions = questions.size,
                isCompleted = true
            )
            repository.saveWorksheet(savedWorksheet)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearWorksheetHistory()
        }
    }

    // --- Dynamic Light and Dark Theme State ---
    val isDarkTheme = MutableStateFlow(true)
    fun toggleTheme() {
        isDarkTheme.value = !isDarkTheme.value
    }

    // --- Game Scores History ---
    val gameScores = repository.allGameScores
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun clearGameScores() {
        viewModelScope.launch {
            repository.clearGameScores()
            quizScore.value = 0
            equationScore.value = 0
            reactionScore.value = 0
        }
    }

    // --- Element Properties Quiz State ---
    val quizCurrentIndex = MutableStateFlow(0)
    val quizScore = MutableStateFlow(0)
    val quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizSelectedAnswer = MutableStateFlow<Int?>(null)
    val quizIsFinished = MutableStateFlow(false)

    fun startNewElementQuiz() {
        val questions = mutableListOf<QuizQuestion>()
        val elementsList = ElementDataProvider.elements
        if (elementsList.isNotEmpty()) {
            val count = minOf(5, elementsList.size)
            val selectedElements = elementsList.shuffled().take(count)
            
            selectedElements.forEach { correctElement ->
                val qType = Random.nextInt(4)
                val prompt: String
                val correctAnswer: String
                val explanation: String
                val optionsPool = mutableSetOf<String>()

                when (qType) {
                    0 -> {
                        prompt = "Identify the chemical symbol for ${correctElement.name}:"
                        correctAnswer = correctElement.symbol
                        explanation = "${correctElement.name} is represented by the symbol '${correctElement.symbol}'."
                        optionsPool.add(correctAnswer)
                        while (optionsPool.size < 4) {
                            optionsPool.add(elementsList.random().symbol)
                        }
                    }
                    1 -> {
                        prompt = "What is the atomic number of ${correctElement.name} (${correctElement.symbol})?"
                        correctAnswer = correctElement.atomicNumber.toString()
                        explanation = "${correctElement.name} has ${correctElement.atomicNumber} protons, making its atomic number ${correctElement.atomicNumber}."
                        optionsPool.add(correctAnswer)
                        while (optionsPool.size < 4) {
                            optionsPool.add(elementsList.random().atomicNumber.toString())
                        }
                    }
                    2 -> {
                        prompt = "To which periodic group/category does ${correctElement.name} belong?"
                        correctAnswer = correctElement.category.displayName
                        explanation = "${correctElement.name} is classified as a ${correctElement.category.displayName}."
                        optionsPool.add(correctAnswer)
                        while (optionsPool.size < 4) {
                            optionsPool.add(elementsList.random().category.displayName)
                        }
                    }
                    else -> {
                        prompt = "What phase of matter does ${correctElement.name} exist in at standard temperature and pressure (STP)?"
                        correctAnswer = correctElement.phase
                        explanation = "At Standard Temperature and Pressure, ${correctElement.name} is a ${correctElement.phase}."
                        optionsPool.add(correctAnswer)
                        while (optionsPool.size < 4) {
                            optionsPool.add(elementsList.random().phase)
                        }
                    }
                }

                val optionsList = optionsPool.toList().shuffled()
                val correctIndex = optionsList.indexOf(correctAnswer)
                questions.add(QuizQuestion(prompt, optionsList, correctIndex, explanation))
            }
        }
        quizCurrentIndex.value = 0
        quizScore.value = 0
        quizQuestions.value = questions
        quizSelectedAnswer.value = null
        quizIsFinished.value = false
    }

    fun selectQuizAnswer(index: Int) {
        if (quizSelectedAnswer.value == null) {
            quizSelectedAnswer.value = index
            if (index == quizQuestions.value.getOrNull(quizCurrentIndex.value)?.correctIndex) {
                quizScore.value += 1
            }
        }
    }

    fun nextQuizQuestion() {
        val current = quizCurrentIndex.value
        if (current < quizQuestions.value.size - 1) {
            quizCurrentIndex.value = current + 1
            quizSelectedAnswer.value = null
        } else {
            quizIsFinished.value = true
            viewModelScope.launch {
                repository.saveGameScore(
                    GameScore(
                        gameType = "ELEMENTS",
                        score = quizScore.value,
                        totalQuestions = quizQuestions.value.size
                    )
                )
            }
        }
    }

    // --- Balancing Equations Challenge State ---
    val equationCurrentChallenge = MutableStateFlow<EquationChallenge?>(null)
    val equationCurrentCoefficients = MutableStateFlow<List<Int>>(emptyList())
    val equationChecked = MutableStateFlow(false)
    val equationIsCorrect = MutableStateFlow(false)
    val equationScore = MutableStateFlow(0)
    val equationIsFinished = MutableStateFlow(false)

    fun startNewEquationChallenge() {
        val challenges = GamifiedDataProvider.equationChallenges
        if (challenges.isNotEmpty()) {
            val randomChallenge = challenges.random()
            equationCurrentChallenge.value = randomChallenge
            val numCoeffs = randomChallenge.reactants.size + randomChallenge.products.size
            equationCurrentCoefficients.value = List(numCoeffs) { 1 } // Default to 1
            equationChecked.value = false
            equationIsCorrect.value = false
            equationIsFinished.value = false
        }
    }

    fun updateEquationCoefficient(index: Int, increase: Boolean) {
        val coeffs = equationCurrentCoefficients.value.toMutableList()
        if (index in coeffs.indices) {
            val old = coeffs[index]
            if (increase) {
                coeffs[index] = old + 1
            } else if (old > 1) {
                coeffs[index] = old - 1
            }
            equationCurrentCoefficients.value = coeffs
        }
    }

    fun checkEquationAnswer() {
        val challenge = equationCurrentChallenge.value ?: return
        if (equationChecked.value) return
        
        val userCoeffs = equationCurrentCoefficients.value
        val correctCoeffs = challenge.correctCoefficients
        val correct = userCoeffs == correctCoeffs
        equationIsCorrect.value = correct
        equationChecked.value = true
        if (correct) {
            equationScore.value += 1
        }
        
        viewModelScope.launch {
            repository.saveGameScore(
                GameScore(
                    gameType = "EQUATIONS",
                    score = if (correct) 1 else 0,
                    totalQuestions = 1
                )
            )
        }
    }

    // --- Chemical Reactions Matcher State ---
    val reactionCurrentChallenge = MutableStateFlow<ReactionGameItem?>(null)
    val reactionSelectedAnswer = MutableStateFlow<Int?>(null)
    val reactionIsChecked = MutableStateFlow(false)
    val reactionIsCorrect = MutableStateFlow(false)
    val reactionScore = MutableStateFlow(0)
    val reactionIsFinished = MutableStateFlow(false)

    fun startNewReactionChallenge() {
        val reactionItems = GamifiedDataProvider.reactionGames
        if (reactionItems.isNotEmpty()) {
            reactionCurrentChallenge.value = reactionItems.random()
            reactionSelectedAnswer.value = null
            reactionIsChecked.value = false
            reactionIsCorrect.value = false
            reactionIsFinished.value = false
        }
    }

    fun selectReactionAnswer(optionIdx: Int) {
        if (!reactionIsChecked.value) {
            reactionSelectedAnswer.value = optionIdx
        }
    }

    fun checkReactionAnswer() {
        val item = reactionCurrentChallenge.value ?: return
        val selectedIdx = reactionSelectedAnswer.value ?: return
        if (reactionIsChecked.value) return

        val selectedText = item.options.getOrNull(selectedIdx) ?: ""
        val correct = selectedText == item.correctRight
        reactionIsCorrect.value = correct
        reactionIsChecked.value = true
        if (correct) {
            reactionScore.value += 1
        }

        viewModelScope.launch {
            repository.saveGameScore(
                GameScore(
                    gameType = "REACTIONS",
                    score = if (correct) 1 else 0,
                    totalQuestions = 1
                )
            )
        }
    }

    // --- Security states for standard desktop & applock operations ---
    val isSecuredScreen = MutableStateFlow(false)
    val isAppLocked = MutableStateFlow(false)
    val appPasscode = MutableStateFlow("") // Empty means no PIN set

    fun setSecurityFlag(enabled: Boolean) {
        isSecuredScreen.value = enabled
    }

    fun setAppPasscode(pin: String) {
        appPasscode.value = pin
        if (pin.isNotEmpty()) {
            isAppLocked.value = true
        }
    }

    fun clearAppPasscode() {
        appPasscode.value = ""
        isAppLocked.value = false
    }

    fun unlockApp(pin: String): Boolean {
        return if (pin == appPasscode.value) {
            isAppLocked.value = false
            true
        } else {
            false
        }
    }

    fun lockApp() {
        if (appPasscode.value.isNotEmpty()) {
            isAppLocked.value = true
        }
    }

    // --- Real-time Co-Lab Mode States & Actions ---
    data class ColabMessage(val sender: String, val text: String, val timestamp: String)

    val isColabActive = MutableStateFlow(false)
    val colabRoomId = MutableStateFlow("")
    val isHost = MutableStateFlow(true)
    val localClientId = "client_" + Random.nextInt(1000000)
    val colabMessages = MutableStateFlow<List<ColabMessage>>(emptyList())
    val colabPartnerName = MutableStateFlow<String?>("Dr. Alice (Peer)")
    val isColabDemoMode = MutableStateFlow(false)
    val colabSyncing = MutableStateFlow(false)

    private var colabJob: kotlinx.coroutines.Job? = null
    private val client = OkHttpClient()
    private var lastLocalUpdateVersion = 0L
    private var lastReceivedVersion = 0L

    fun startColabSession(roomId: String, asHost: Boolean) {
        leaveColabSession() // clear any existing session
        colabRoomId.value = roomId.trim().uppercase()
        isHost.value = asHost
        isColabActive.value = true
        colabPartnerName.value = if (isColabDemoMode.value) "Dr. Alice (Simulated)" else "Scientist Partner"
        
        // Add welcome message
        val welcomeMsg = ColabMessage(
            sender = "System Alert",
            text = "Welcome to Science Co-Lab Room ${roomId}! Tap any element or change any laboratory settings to sync in real-time.",
            timestamp = ""
        )
        colabMessages.value = listOf(welcomeMsg)

        // Reset version trackers
        lastLocalUpdateVersion = System.currentTimeMillis()
        lastReceivedVersion = 0L

        // Trigger an initial local state sync to save current state under this room code
        syncLocalStateToNetwork()

        // Start background polling coroutine
        colabJob = viewModelScope.launch(Dispatchers.IO) {
            while (isColabActive.value) {
                try {
                    pollNetworkState()
                } catch (e: Exception) {
                    // Silently handle exceptions to prevent crash, e.g. offline state
                }
                
                // If demo mode is active, occasionally simulate some partner activity
                if (isColabDemoMode.value) {
                    runDemoSimulationTicks()
                }

                delay(1500)
            }
        }
    }

    fun leaveColabSession() {
        colabJob?.cancel()
        colabJob = null
        isColabActive.value = false
        colabRoomId.value = ""
        colabMessages.value = emptyList()
    }

    fun setColabDemoMode(enabled: Boolean) {
        isColabDemoMode.value = enabled
        if (enabled) {
            colabPartnerName.value = "Dr. Alice (Simulated)"
            if (isColabActive.value) {
                appendColabMessage("System Alert", "Dr. Alice has joined your virtual chemistry bench!", "")
            }
        } else {
            colabPartnerName.value = "Scientist Partner"
        }
    }

    fun sendColabMessage(text: String) {
        if (text.isBlank()) return
        val senderName = userName.value ?: userEmail.value?.substringBefore("@") ?: "You"
        appendColabMessage("You", text, "")
        
        // Push update to network immediately
        syncLocalStateToNetwork()

        // If in Demo/Simulation mode, generate a beautiful chemistry response from Dr. Alice after a short delay
        if (isColabDemoMode.value) {
            viewModelScope.launch {
                delay(1200)
                val reply = generateDemoChemistryReply(text)
                appendColabMessage("Dr. Alice (Simulated)", reply, "")
                syncLocalStateToNetwork()
            }
        }
    }

    fun appendColabMessage(sender: String, text: String, timestamp: String) {
        val list = colabMessages.value.toMutableList()
        list.add(ColabMessage(sender, text, timestamp))
        colabMessages.value = list
    }

    fun notifyLocalStateChanged() {
        if (isColabActive.value) {
            syncLocalStateToNetwork()
        }
    }

    private fun syncLocalStateToNetwork() {
        if (!isColabActive.value || colabRoomId.value.isEmpty()) return
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                colabSyncing.value = true
                val obj = JSONObject()
                obj.put("clientId", localClientId)
                
                val currentVer = System.currentTimeMillis()
                lastLocalUpdateVersion = currentVer
                obj.put("version", currentVer)
                obj.put("currentTab", currentTab.value)
                obj.put("selectedElementSymbol", selectedElement.value?.symbol ?: "H")
                obj.put("labChemA", labChemA.value)
                obj.put("labChemB", labChemB.value)
                obj.put("labAmountA", labAmountA.value.toDouble())
                obj.put("labAmountB", labAmountB.value.toDouble())
                obj.put("labWaterVolume", labWaterVolume.value)
                obj.put("labTemperatureValueC", labTemperatureValueC.value.toDouble())
                obj.put("isMixTriggered", isMixTriggered.value)
                
                // Pack messages array
                val msgArray = JSONArray()
                colabMessages.value.forEach { msg ->
                    val mObj = JSONObject()
                    mObj.put("sender", msg.sender)
                    mObj.put("text", msg.text)
                    mObj.put("timestamp", msg.timestamp)
                    msgArray.put(mObj)
                }
                obj.put("messages", msgArray)

                val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
                val body = obj.toString().toRequestBody(mediaType)
                
                val request = Request.Builder()
                    .url("https://kvdb.io/dchemistry_co_lab_kv_box/${colabRoomId.value}")
                    .put(body)
                    .build()
                
                client.newCall(request).execute().use { response ->
                    // Done
                }
            } catch (e: Exception) {
                // Silently handle
            } finally {
                colabSyncing.value = false
            }
        }
    }

    private fun pollNetworkState() {
        if (!isColabActive.value || colabRoomId.value.isEmpty()) return
        
        val request = Request.Builder()
            .url("https://kvdb.io/dchemistry_co_lab_kv_box/${colabRoomId.value}")
            .get()
            .build()
        
        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                val bodyStr = response.body?.string() ?: return
                if (bodyStr.trim().isEmpty() || bodyStr.startsWith("Error")) return
                
                try {
                    val obj = JSONObject(bodyStr)
                    val senderId = obj.optString("clientId", "")
                    
                    // Don't apply our own updates to avoid feedback loops!
                    if (senderId == localClientId) return
                    
                    val remoteVer = obj.optLong("version", 0L)
                    if (remoteVer <= lastReceivedVersion) return
                    lastReceivedVersion = remoteVer

                    // Pull parameters and apply directly to Mutables
                    val remoteTab = obj.optInt("currentTab", currentTab.value)
                    val remoteSymbol = obj.optString("selectedElementSymbol", "")
                    val rChemA = obj.optString("labChemA", labChemA.value)
                    val rChemB = obj.optString("labChemB", labChemB.value)
                    val rAmtA = obj.optDouble("labAmountA", labAmountA.value.toDouble()).toFloat()
                    val rAmtB = obj.optDouble("labAmountB", labAmountB.value.toDouble()).toFloat()
                    val rWater = obj.optInt("labWaterVolume", labWaterVolume.value)
                    val rTemp = obj.optDouble("labTemperatureValueC", labTemperatureValueC.value.toDouble()).toFloat()
                    val rMixed = obj.optBoolean("isMixTriggered", isMixTriggered.value)
                    
                    // Messages
                    val messagesList = mutableListOf<ColabMessage>()
                    val msgArray = obj.optJSONArray("messages")
                    if (msgArray != null) {
                        for (i in 0 until msgArray.length()) {
                            val mObj = msgArray.optJSONObject(i) ?: continue
                            messagesList.add(
                                ColabMessage(
                                    sender = mObj.optString("sender"),
                                    text = mObj.optString("text"),
                                    timestamp = mObj.optString("timestamp")
                                )
                            )
                        }
                    }

                    // Apply main thread mutator updates
                    viewModelScope.launch {
                        if (currentTab.value != remoteTab) {
                            currentTab.value = remoteTab
                        }
                        if (remoteSymbol.isNotEmpty() && selectedElement.value?.symbol != remoteSymbol) {
                            val matched = com.example.model.ElementDataProvider.elements.firstOrNull { it.symbol == remoteSymbol }
                            if (matched != null) {
                                selectedElement.value = matched
                            }
                        }
                        if (labChemA.value != rChemA) labChemA.value = rChemA
                        if (labChemB.value != rChemB) labChemB.value = rChemB
                        if (labAmountA.value != rAmtA) labAmountA.value = rAmtA
                        if (labAmountB.value != rAmtB) labAmountB.value = rAmtB
                        if (labWaterVolume.value != rWater) labWaterVolume.value = rWater
                        if (labTemperatureValueC.value != rTemp) labTemperatureValueC.value = rTemp
                        if (isMixTriggered.value != rMixed) {
                            isMixTriggered.value = rMixed
                            if (rMixed) {
                                mixLabChemicals()
                            }
                        }
                        
                        // Merge or overwrite messages
                        if (messagesList.isNotEmpty() && messagesList != colabMessages.value) {
                            val remapList = messagesList.map { msg ->
                                if (msg.sender == "You") {
                                    ColabMessage(colabPartnerName.value ?: "Peer Scientist", msg.text, msg.timestamp)
                                } else if (msg.sender == (userName.value ?: userEmail.value?.substringBefore("@") ?: "You")) {
                                    ColabMessage("You", msg.text, msg.timestamp)
                                } else {
                                    msg
                                }
                            }
                            colabMessages.value = remapList
                        }
                    }
                } catch (jsonEx: Exception) {
                    // JSON formatting issues, safe to skip
                }
            }
        }
    }

    private fun generateDemoChemistryReply(query: String): String {
        val qLower = query.lowercase()
        return when {
            qLower.contains("hello") || qLower.contains("hi ") || qLower.contains("hey") -> {
                "Hello fellow scientist! Ready to run some awesome digital experiments? What should we try?"
            }
            qLower.contains("water") || qLower.contains("solvent") || qLower.contains("dilute") -> {
                "Water is an excellent polar solvent. Adding water shifts the concentration and moderates the reaction rate!"
            }
            qLower.contains("mix") || qLower.contains("react") || qLower.contains("beaker") -> {
                "Let's triggers the reaction. Click the 'Run chemical mix' beaker icon to synthesize or view thermal evolution!"
            }
            qLower.contains("gold") || qLower.contains("au") || qLower.contains("noble") -> {
                "Gold is highly unreactive and has gorgeous relativistic orbital properties. Truly a noble metal!"
            }
            qLower.contains("acid") || qLower.contains("hcl") -> {
                "Hydrochloric acid donates strong H+ protons. Watch out for rapid neutralizations with NaOH!"
            }
            qLower.contains("ph") -> {
                "pH corresponds back to logarithmized hydrogen ion activity. Extreme pH values change the colors of indicators."
            }
            qLower.contains("pin") || qLower.contains("lock") || qLower.contains("secure") -> {
                "Our application security is quite strong! It uses absolute portrait-only lockdowns and FLAG_SECURE overlay shields."
            }
            else -> {
                listOf(
                    "Fascinating inquiry. If we increase heat to ${labTemperatureValueC.value}°C, we should see enhanced ionic diffusion!",
                    "That perfectly matches standard thermodynamic behavior. What chemicals are we examining next?",
                    "Agreed! Chemistry is the core study of material transfer. Let's bookmark some interesting transition metals.",
                    "Excellent idea. Let me update our shared bench states in real-time."
                ).random()
            }
        }
    }

    private var lastSimulatedTickTime = 0L
    private fun runDemoSimulationTicks() {
        val now = System.currentTimeMillis()
        if (now - lastSimulatedTickTime < 18000L) return
        lastSimulatedTickTime = now

        viewModelScope.launch {
            val eventType = Random.nextInt(4)
            when (eventType) {
                0 -> {
                    val amt = listOf(50, -50).random()
                    val newVolume = (labWaterVolume.value + amt).coerceIn(50, 450)
                    labWaterVolume.value = newVolume
                    appendColabMessage(
                        sender = "System Log",
                        text = "🔬 Dr. Alice adjusted water solvent volume to ${newVolume} mL.",
                        timestamp = ""
                    )
                    syncLocalStateToNetwork()
                }
                1 -> {
                    val step = listOf(10f, -10f).random()
                    val newTemp = (labTemperatureValueC.value + step).coerceIn(-50f, 150f)
                    labTemperatureValueC.value = newTemp
                    appendColabMessage(
                        sender = "System Log",
                        text = "🔬 Dr. Alice calibrated temperatures to ${newTemp}°C.",
                        timestamp = ""
                    )
                    syncLocalStateToNetwork()
                }
                2 -> {
                    val chatComments = listOf(
                        "I'm reviewing our thermal conductivity values in the Virtual Lab right now.",
                        "Have you checked the group trends for lanthanoids in the Periodic Table under our search?",
                        "Let's try mixing an acid with a base and see the observations table!",
                        "Our chemical formulas balance perfectly in real-time!"
                    )
                    appendColabMessage("Dr. Alice (Simulated)", chatComments.random(), "")
                    syncLocalStateToNetwork()
                }
                3 -> {
                    val randomEl = com.example.model.ElementDataProvider.elements.random()
                    selectedElement.value = randomEl
                    appendColabMessage(
                        sender = "System Log",
                        text = "🔬 Dr. Alice inspected ${randomEl.name} (${randomEl.symbol}) in periodic detail.",
                        timestamp = ""
                    )
                    syncLocalStateToNetwork()
                }
            }
        }
    }
}
