package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.VrikshaRepository
import com.example.data.ai.AiPlantRecognitionRepository
import com.example.data.ai.LocalPlantRecognitionRepository
import com.example.data.ai.PlantRecognitionResult
import com.example.data.local.PlantCatalogLoader
import com.example.data.local.SessionPreferences
import com.example.data.local.VrikshaDatabase
import com.example.data.model.CommunityPostEntity
import com.example.data.model.GrowthLogEntity
import com.example.data.model.PlantCatalogEntry
import com.example.data.model.PostCommentEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserPlantEntity
import com.example.data.model.WateringLogEntity
import com.example.data.remote.IndianCity
import com.example.data.remote.WeatherRepository
import com.example.data.remote.WeatherStatus
import com.example.notifications.WateringReminderNotifier
import com.example.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogUiState(
    val isLoading: Boolean = true,
    val totalCount: Int = 0,
    val categories: List<String> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val filteredPlants: List<PlantCatalogEntry> = emptyList()
)

sealed interface RecognitionUiState {
    data object Idle : RecognitionUiState
    data object Loading : RecognitionUiState
    data class Success(val result: PlantRecognitionResult) : RecognitionUiState
    data class Error(val message: String) : RecognitionUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class VrikshaViewModel(
    private val repository: VrikshaRepository,
    private val weatherRepository: WeatherRepository,
    private val aiRepository: AiPlantRecognitionRepository,
    private val appContext: Context
) : ViewModel() {

    val sessionPrefs = repository.sessionPrefs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    val allAccounts: StateFlow<List<UserAccountEntity>> = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val activeAccount: StateFlow<UserAccountEntity?> = repository.sessionPrefs
        .flatMapLatest { prefs -> repository.observeAccount(prefs.activeUserId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userPlants: StateFlow<List<UserPlantEntity>> = repository.sessionPrefs
        .flatMapLatest { prefs -> repository.observeUserPlants(prefs.activeUserId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wateringLogs: StateFlow<List<WateringLogEntity>> = repository.sessionPrefs
        .flatMapLatest { prefs -> repository.observeWateringLogs(prefs.activeUserId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val growthLogs: StateFlow<List<GrowthLogEntity>> = repository.sessionPrefs
        .flatMapLatest { prefs -> repository.observeGrowthLogs(prefs.activeUserId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityPosts: StateFlow<List<CommunityPostEntity>> = repository.communityPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _weatherStatus = MutableStateFlow<WeatherStatus?>(null)
    val weatherStatus: StateFlow<WeatherStatus?> = _weatherStatus.asStateFlow()

    private val _isWeatherLoading = MutableStateFlow(false)
    val isWeatherLoading: StateFlow<Boolean> = _isWeatherLoading.asStateFlow()

    private val _allCatalog = MutableStateFlow<List<PlantCatalogEntry>>(emptyList())
    private val _selectedCategory = MutableStateFlow("All")
    private val _searchQuery = MutableStateFlow("")

    val catalogState: StateFlow<CatalogUiState> = combine(
        _allCatalog,
        _selectedCategory,
        _searchQuery
    ) { all, category, query ->
        if (all.isEmpty()) {
            CatalogUiState(isLoading = true)
        } else {
            val cats = listOf("All") + all.map { it.category }.distinct()
            val q = query.trim().lowercase()
            val filtered = all.filter { entry ->
                val matchesCat = category == "All" || entry.category == category
                val matchesQuery = q.isEmpty() ||
                    entry.commonName.lowercase().contains(q) ||
                    entry.hindiName.lowercase().contains(q) ||
                    entry.botanicalName.lowercase().contains(q) ||
                    entry.region.lowercase().contains(q) ||
                    entry.soilType.lowercase().contains(q)
                matchesCat && matchesQuery
            }
            CatalogUiState(
                isLoading = false,
                totalCount = all.size,
                categories = cats,
                selectedCategory = category,
                searchQuery = query,
                filteredPlants = filtered
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogUiState())

    private val _recognitionState = MutableStateFlow<RecognitionUiState>(RecognitionUiState.Idle)
    val recognitionState: StateFlow<RecognitionUiState> = _recognitionState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
            _allCatalog.value = repository.loadCatalog()
            refreshWeather()
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _isWeatherLoading.value = true
            val prefs = repository.sessionPrefs.first()
            val status = weatherRepository.fetchWeather(
                cityName = prefs.cityName,
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                rainOverrideDemo = prefs.rainOverrideDemo
            )
            _weatherStatus.value = status
            _isWeatherLoading.value = false

            if (status.shouldSkipOutdoorWatering) {
                val plants = userPlants.value
                val outdoor = plants.filter { it.isOutdoor }
                if (outdoor.isNotEmpty()) {
                    repository.logRainSkippedTodayIfNeeded(prefs.activeUserId, outdoor)
                }
            }
        }
    }

    fun selectCity(city: IndianCity) {
        viewModelScope.launch {
            repository.setCityLocation(city.name, city.latitude, city.longitude)
            refreshWeather()
            _snackbarMessage.value = "Weather updated for ${city.name}"
        }
    }

    fun updateCoordinates(cityLabel: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            repository.setCityLocation(cityLabel, lat, lon)
            refreshWeather()
            _snackbarMessage.value = "Using device location: $cityLabel"
        }
    }

    fun toggleRainOverrideDemo(enabled: Boolean) {
        viewModelScope.launch {
            repository.setRainOverrideDemo(enabled)
            refreshWeather()
            _snackbarMessage.value = if (enabled) {
                "Rainy day mode enabled — outdoor watering automatically skipped!"
            } else {
                "Returned to live weather forecast."
            }
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setRemindersEnabled(enabled)
        }
    }

    fun sendSmartReminderNotification() {
        val weather = _weatherStatus.value
        val today = DateUtils.todayEpochDay()
        val plants = userPlants.value
        val due = plants.filter { today - it.lastWateredEpochDay >= it.wateringIntervalDays }
        val indoorDue = due.count { !it.isOutdoor }
        val outdoorDue = due.count { it.isOutdoor }
        val isRaining = weather?.shouldSkipOutdoorWatering == true
        val city = weather?.cityName ?: "your garden"

        val posted = WateringReminderNotifier.sendSmartCareNotification(
            context = appContext,
            cityName = city,
            isRaining = isRaining,
            indoorDueCount = indoorDue,
            outdoorSkippedCount = if (isRaining) plants.count { it.isOutdoor } else 0,
            outdoorDueCount = if (isRaining) 0 else outdoorDue
        )
        _snackbarMessage.value = if (posted) {
            "Care reminder notification sent!"
        } else {
            "Enable notification permission to receive system alerts."
        }
    }

    fun waterPlant(plant: UserPlantEntity, fertilized: Boolean = false) {
        viewModelScope.launch {
            val uid = repository.sessionPrefs.first().activeUserId
            val status = if (fertilized) "FERTILIZED" else "WATERED"
            repository.markPlantWatered(uid, plant, status = status)
            _snackbarMessage.value = if (fertilized) {
                "Logged organic fertilizer & watering for ${plant.nickname}"
            } else {
                "Watered ${plant.nickname}!"
            }
        }
    }

    fun skipPlantForRain(plant: UserPlantEntity) {
        viewModelScope.launch {
            val uid = repository.sessionPrefs.first().activeUserId
            repository.markPlantWatered(uid, plant, status = "RAIN_SKIPPED", note = "Rainwater hydrated today")
            _snackbarMessage.value = "${plant.nickname} marked Rain-Skipped for today"
        }
    }

    fun addPlantToGarden(entry: PlantCatalogEntry, nickname: String, isOutdoor: Boolean) {
        viewModelScope.launch {
            val uid = repository.sessionPrefs.first().activeUserId
            repository.addPlantFromCatalog(uid, entry, nickname, isOutdoor)
            _snackbarMessage.value = "Added ${entry.commonName} to your garden!"
        }
    }

    fun deleteUserPlant(plantId: Int) {
        viewModelScope.launch {
            repository.removeUserPlant(plantId)
            _snackbarMessage.value = "Removed plant from collection."
        }
    }

    fun updateCatalogSearch(query: String) {
        _searchQuery.value = query
    }

    fun selectCatalogCategory(category: String) {
        _selectedCategory.value = category
    }

    fun identifyPlant(bitmap: Bitmap?, hintQuery: String) {
        viewModelScope.launch {
            _recognitionState.value = RecognitionUiState.Loading
            try {
                val catalog = _allCatalog.value.ifEmpty { repository.loadCatalog() }
                val result = aiRepository.identifyPlant(bitmap, hintQuery, catalog)
                _recognitionState.value = RecognitionUiState.Success(result)
            } catch (e: Exception) {
                _recognitionState.value = RecognitionUiState.Error(
                    e.localizedMessage ?: "Could not analyze plant image."
                )
            }
        }
    }

    fun clearRecognition() {
        _recognitionState.value = RecognitionUiState.Idle
    }

    fun addGrowthLog(
        plantId: Int,
        heightCm: Float,
        leafCount: Int,
        healthStatus: String,
        notes: String,
        photoUri: String?
    ) {
        viewModelScope.launch {
            val uid = repository.sessionPrefs.first().activeUserId
            repository.addGrowthLog(uid, plantId, heightCm, leafCount, healthStatus, notes, photoUri)
            _snackbarMessage.value = "Growth log saved!"
        }
    }

    fun createAccount(name: String, handle: String, city: String, bio: String) {
        viewModelScope.launch {
            val created = repository.createOrSwitchAccount(name, handle, city, bio)
            val matchedCity = WeatherRepository.INDIAN_CITIES.firstOrNull {
                it.name.equals(city.trim(), ignoreCase = true)
            }
            if (matchedCity != null) {
                repository.setCityLocation(matchedCity.name, matchedCity.latitude, matchedCity.longitude)
                refreshWeather()
            }
            _snackbarMessage.value = "Welcome, ${created.fullName}! Account active."
        }
    }

    fun switchAccount(accountId: String) {
        viewModelScope.launch {
            repository.switchAccount(accountId)
            _snackbarMessage.value = "Switched gardener account."
        }
    }

    fun publishVideoPost(caption: String, plantTag: String, careTip: String, videoUri: String) {
        viewModelScope.launch {
            val author = activeAccount.value ?: return@launch
            repository.publishCommunityVideoPost(author, caption, plantTag, careTip, videoUri)
            _snackbarMessage.value = "Gardening video posted to community!"
        }
    }

    fun toggleLike(post: CommunityPostEntity) {
        viewModelScope.launch {
            repository.togglePostLike(post)
        }
    }

    fun toggleRepost(post: CommunityPostEntity) {
        viewModelScope.launch {
            val name = activeAccount.value?.fullName ?: "Gardener"
            repository.togglePostRepost(post, name)
            _snackbarMessage.value = if (!post.isRepostedByMe) "Reposted to feed!" else "Removed repost."
        }
    }

    fun commentsForPost(postId: Int): Flow<List<PostCommentEntity>> = repository.observeComments(postId)

    fun addComment(postId: Int, text: String) {
        viewModelScope.launch {
            val author = activeAccount.value ?: return@launch
            repository.addComment(postId, author, text)
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appCtx = context.applicationContext
                val db = VrikshaDatabase.getInstance(appCtx)
                val repo = VrikshaRepository(
                    dao = db.vrikshaDao(),
                    catalogLoader = PlantCatalogLoader(appCtx),
                    prefs = SessionPreferences(appCtx)
                )
                return VrikshaViewModel(
                    repository = repo,
                    weatherRepository = WeatherRepository(),
                    aiRepository = LocalPlantRecognitionRepository(),
                    appContext = appCtx
                ) as T
            }
        }
    }
}
