package com.example.data

import com.example.data.local.PlantCatalogLoader
import com.example.data.local.SessionPreferences
import com.example.data.local.UserSessionPrefs
import com.example.data.local.VrikshaDao
import com.example.data.model.CommunityPostEntity
import com.example.data.model.GrowthLogEntity
import com.example.data.model.PlantCatalogEntry
import com.example.data.model.PostCommentEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserPlantEntity
import com.example.data.model.WateringLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.UUID

class VrikshaRepository(
    private val dao: VrikshaDao,
    private val catalogLoader: PlantCatalogLoader,
    private val prefs: SessionPreferences
) {
    val sessionPrefs: Flow<UserSessionPrefs> = prefs.sessionPrefs
    val accounts: Flow<List<UserAccountEntity>> = dao.observeAccounts()
    val communityPosts: Flow<List<CommunityPostEntity>> = dao.observeCommunityPosts()

    fun observeAccount(id: String): Flow<UserAccountEntity?> = dao.observeAccountById(id)
    fun observeUserPlants(ownerId: String): Flow<List<UserPlantEntity>> = dao.observeUserPlants(ownerId)
    fun observeWateringLogs(ownerId: String): Flow<List<WateringLogEntity>> = dao.observeWateringLogs(ownerId)
    fun observeGrowthLogs(ownerId: String): Flow<List<GrowthLogEntity>> = dao.observeAllGrowthLogs(ownerId)
    fun observeComments(postId: Int): Flow<List<PostCommentEntity>> = dao.observeCommentsForPost(postId)

    suspend fun loadCatalog(): List<PlantCatalogEntry> = catalogLoader.loadCatalog()

    suspend fun seedInitialDataIfNeeded() = withContext(Dispatchers.IO) {
        if (dao.getAccountCount() == 0) {
            val defaultAccount = UserAccountEntity(
                id = SessionPreferences.DEFAULT_USER_ID,
                fullName = "Ananya Sharma",
                handle = "@ananya_terrace",
                city = "Bengaluru",
                bio = "Growing sacred Tulsi, hibiscus & monsoon greens on a sunny 4th-floor terrace.",
                avatarColorHex = 0xFF1E5631L
            )
            dao.upsertAccount(defaultAccount)

            val today = LocalDate.now().toEpochDay()

            val tulsiId = dao.insertUserPlant(
                UserPlantEntity(
                    ownerId = defaultAccount.id,
                    catalogId = 1,
                    nickname = "Courtyard Rama Tulsi",
                    commonName = "Tulsi (Rama Holy Basil)",
                    hindiName = "रामा तुलसी",
                    botanicalName = "Ocimum tenuiflorum",
                    category = "Sacred & Medicinal",
                    wateringIntervalDays = 2,
                    lastWateredEpochDay = today - 2,
                    isOutdoor = true,
                    soilMix = "Garden loam + 30% vermicompost + 20% sand",
                    fertilizerSchedule = "Vermicompost & Panchagavya every 30 days"
                )
            ).toInt()

            val hibiscusId = dao.insertUserPlant(
                UserPlantEntity(
                    ownerId = defaultAccount.id,
                    catalogId = 72,
                    nickname = "Balcony Gudhal",
                    commonName = "Gudhal (Red Hibiscus)",
                    hindiName = "गुड़हल",
                    botanicalName = "Hibiscus rosa-sinensis",
                    category = "Flowering",
                    wateringIntervalDays = 2,
                    lastWateredEpochDay = today - 2,
                    isOutdoor = true,
                    soilMix = "Red soil + vermicompost + cocopeat",
                    fertilizerSchedule = "Banana peel potash tea every 15 days"
                )
            ).toInt()

            val moneyPlantId = dao.insertUserPlant(
                UserPlantEntity(
                    ownerId = defaultAccount.id,
                    catalogId = 172,
                    nickname = "Study Money Plant",
                    commonName = "Money Plant (Golden Pothos)",
                    hindiName = "मनी प्लांट",
                    botanicalName = "Epipremnum aureum",
                    category = "Indoor & Foliage",
                    wateringIntervalDays = 4,
                    lastWateredEpochDay = today - 4,
                    isOutdoor = false,
                    soilMix = "Cocopeat + perlite + vermicompost",
                    fertilizerSchedule = "Diluted seaweed extract monthly"
                )
            ).toInt()

            // Seed realistic past growth logs so the Growth Tracker chart works immediately
            val growthEntries = listOf(
                GrowthLogEntity(ownerId = defaultAccount.id, plantId = tulsiId, dateEpochDay = today - 21, heightCm = 24f, leafCount = 38, healthStatus = "New Sprouts", notes = "Pinched manjari buds after monsoon showers."),
                GrowthLogEntity(ownerId = defaultAccount.id, plantId = tulsiId, dateEpochDay = today - 14, heightCm = 28.5f, leafCount = 46, healthStatus = "Thriving", notes = "Added a handful of vermicompost."),
                GrowthLogEntity(ownerId = defaultAccount.id, plantId = tulsiId, dateEpochDay = today - 7, heightCm = 33f, leafCount = 58, healthStatus = "Thriving", notes = "Bushy side shoots emerging nicely."),
                GrowthLogEntity(ownerId = defaultAccount.id, plantId = tulsiId, dateEpochDay = today - 1, heightCm = 37f, leafCount = 68, healthStatus = "Thriving", notes = "Fragrant healthy leaves; skipped watering during drizzle."),
                GrowthLogEntity(ownerId = defaultAccount.id, plantId = hibiscusId, dateEpochDay = today - 14, heightCm = 48f, leafCount = 42, healthStatus = "Blooming", notes = "First 3 crimson flowers opened!"),
                GrowthLogEntity(ownerId = defaultAccount.id, plantId = hibiscusId, dateEpochDay = today - 3, heightCm = 52f, leafCount = 50, healthStatus = "Blooming", notes = "Applied banana peel tea + neem oil spray."),
                GrowthLogEntity(ownerId = defaultAccount.id, plantId = moneyPlantId, dateEpochDay = today - 10, heightCm = 62f, leafCount = 26, healthStatus = "Thriving", notes = "Climbing steadily on moss stick.")
            )
            growthEntries.forEach { dao.insertGrowthLog(it) }

            // Seed past watering & rain-skip calendar entries
            listOf(
                WateringLogEntity(ownerId = defaultAccount.id, plantId = tulsiId, plantName = "Courtyard Rama Tulsi", epochDay = today - 6, status = "WATERED", note = "Morning soak"),
                WateringLogEntity(ownerId = defaultAccount.id, plantId = hibiscusId, plantName = "Balcony Gudhal", epochDay = today - 4, status = "RAIN_SKIPPED", note = "Auto-skipped during evening shower"),
                WateringLogEntity(ownerId = defaultAccount.id, plantId = tulsiId, plantName = "Courtyard Rama Tulsi", epochDay = today - 2, status = "FERTILIZED", note = "Vermicompost + light watering"),
                WateringLogEntity(ownerId = defaultAccount.id, plantId = moneyPlantId, plantName = "Study Money Plant", epochDay = today - 4, status = "WATERED", note = "Indoor pot watered")
            ).forEach { dao.insertWateringLog(it) }
        }

        if (dao.getCommunityPostCount() == 0) {
            val post1Id = dao.insertCommunityPost(
                CommunityPostEntity(
                    authorId = "gardener_rohan",
                    authorName = "Rohan Kulkarni",
                    authorHandle = "@rohan_pune_greens",
                    authorCity = "Pune",
                    caption = "Monsoon prep reel: how I switch my hibiscus & bougainvillea to 30% river sand + neem cake before July rains so roots never rot!",
                    plantTag = "Gudhal & Bougainvillea",
                    careTip = "Remove pot bottom saucers in monsoon and skip watering whenever rain exceeds 1mm.",
                    videoUri = null,
                    isSampleReel = true,
                    likesCount = 42,
                    repostsCount = 9,
                    commentsCount = 2
                )
            ).toInt()

            dao.insertComment(
                PostCommentEntity(
                    postId = post1Id,
                    authorName = "Meera Nair",
                    authorHandle = "@meera_kochi",
                    commentText = "Raising pots on brick spacers also helps drainage a lot during heavy Kerala showers!"
                )
            )
            dao.insertComment(
                PostCommentEntity(
                    postId = post1Id,
                    authorName = "Ananya Sharma",
                    authorHandle = "@ananya_terrace",
                    commentText = "Neem cake in the top 2 inches completely stopped mealybugs on my Gudhal."
                )
            )

            dao.insertCommunityPost(
                CommunityPostEntity(
                    authorId = "gardener_meera",
                    authorName = "Meera Nair",
                    authorHandle = "@meera_kochi",
                    authorCity = "Kochi",
                    caption = "Morning harvest video from my kitchen terrace — Curry leaf, Rama Tulsi & organic Bhindi thriving on homemade buttermilk + vermicompost tea.",
                    plantTag = "Kadi Patta & Tulsi",
                    careTip = "Pinch Tulsi flower spikes (manjari) weekly to double leafy growth.",
                    videoUri = null,
                    isSampleReel = true,
                    likesCount = 68,
                    repostsCount = 14,
                    commentsCount = 0
                )
            )
        }
    }

    suspend fun createOrSwitchAccount(
        fullName: String,
        handle: String,
        city: String,
        bio: String
    ): UserAccountEntity {
        val cleanHandle = if (handle.startsWith("@")) handle.trim() else "@${handle.trim()}"
        val account = UserAccountEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            fullName = fullName.trim(),
            handle = cleanHandle,
            city = city.trim(),
            bio = bio.trim().ifBlank { "Home gardener exploring Indian native plants." },
            avatarColorHex = listOf(0xFF1E5631L, 0xFFB85D3BL, 0xFF1F6E7DL, 0xFF5D4037L).random()
        )
        dao.upsertAccount(account)
        prefs.setActiveUserId(account.id)
        return account
    }

    suspend fun switchAccount(accountId: String) {
        prefs.setActiveUserId(accountId)
    }

    suspend fun setCityLocation(cityName: String, lat: Double, lon: Double) {
        prefs.setCityLocation(cityName, lat, lon)
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        prefs.setRemindersEnabled(enabled)
    }

    suspend fun setRainOverrideDemo(enabled: Boolean) {
        prefs.setRainOverrideDemo(enabled)
    }

    suspend fun addPlantFromCatalog(
        ownerId: String,
        entry: PlantCatalogEntry,
        nickname: String,
        isOutdoor: Boolean
    ) {
        val today = LocalDate.now().toEpochDay()
        dao.insertUserPlant(
            UserPlantEntity(
                ownerId = ownerId,
                catalogId = entry.id,
                nickname = nickname.trim().ifBlank { entry.commonName },
                commonName = entry.commonName,
                hindiName = entry.hindiName,
                botanicalName = entry.botanicalName,
                category = entry.category,
                wateringIntervalDays = entry.wateringDays,
                lastWateredEpochDay = today - entry.wateringDays,
                isOutdoor = isOutdoor,
                soilMix = entry.soilType,
                fertilizerSchedule = entry.fertilizer
            )
        )
    }

    suspend fun removeUserPlant(plantId: Int) {
        dao.deleteUserPlant(plantId)
    }

    suspend fun markPlantWatered(ownerId: String, plant: UserPlantEntity, status: String = "WATERED", note: String = "") {
        val today = LocalDate.now().toEpochDay()
        if (status == "WATERED" || status == "FERTILIZED") {
            dao.updateLastWatered(plant.id, today)
        }
        dao.insertWateringLog(
            WateringLogEntity(
                ownerId = ownerId,
                plantId = plant.id,
                plantName = plant.nickname,
                epochDay = today,
                status = status,
                note = note.ifBlank {
                    when (status) {
                        "RAIN_SKIPPED" -> "Skipped due to rain"
                        "FERTILIZED" -> "Fertilized & watered"
                        else -> "Watered on schedule"
                    }
                }
            )
        )
    }

    suspend fun logRainSkippedTodayIfNeeded(ownerId: String, outdoorPlants: List<UserPlantEntity>) {
        val today = LocalDate.now().toEpochDay()
        for (plant in outdoorPlants) {
            val existing = dao.countWateringLogForDay(ownerId, plant.id, today, "RAIN_SKIPPED")
            if (existing == 0) {
                dao.insertWateringLog(
                    WateringLogEntity(
                        ownerId = ownerId,
                        plantId = plant.id,
                        plantName = plant.nickname,
                        epochDay = today,
                        status = "RAIN_SKIPPED",
                        note = "Natural rain — outdoor watering skipped"
                    )
                )
            }
        }
    }

    suspend fun addGrowthLog(
        ownerId: String,
        plantId: Int,
        heightCm: Float,
        leafCount: Int,
        healthStatus: String,
        notes: String,
        photoUri: String?
    ) {
        dao.insertGrowthLog(
            GrowthLogEntity(
                ownerId = ownerId,
                plantId = plantId,
                dateEpochDay = LocalDate.now().toEpochDay(),
                heightCm = heightCm,
                leafCount = leafCount,
                healthStatus = healthStatus,
                notes = notes.trim(),
                photoUri = photoUri
            )
        )
    }

    suspend fun publishCommunityVideoPost(
        author: UserAccountEntity,
        caption: String,
        plantTag: String,
        careTip: String,
        videoUri: String
    ) {
        dao.insertCommunityPost(
            CommunityPostEntity(
                authorId = author.id,
                authorName = author.fullName,
                authorHandle = author.handle,
                authorCity = author.city,
                caption = caption.trim(),
                plantTag = plantTag.trim().ifBlank { "Home Garden" },
                careTip = careTip.trim().ifBlank { "Water deeply at root zone in early morning." },
                videoUri = videoUri,
                isSampleReel = false
            )
        )
    }

    suspend fun togglePostLike(post: CommunityPostEntity) {
        val nextLiked = !post.isLikedByMe
        val nextCount = (post.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        dao.updatePostLike(post.id, nextLiked, nextCount)
    }

    suspend fun togglePostRepost(post: CommunityPostEntity, activeUserName: String) {
        val nextReposted = !post.isRepostedByMe
        val nextCount = (post.repostsCount + if (nextReposted) 1 else -1).coerceAtLeast(0)
        dao.updatePostRepost(
            postId = post.id,
            reposted = nextReposted,
            newCount = nextCount,
            repostedBy = if (nextReposted) activeUserName else null
        )
    }

    suspend fun addComment(postId: Int, author: UserAccountEntity, text: String) {
        if (text.isBlank()) return
        dao.insertComment(
            PostCommentEntity(
                postId = postId,
                authorName = author.fullName,
                authorHandle = author.handle,
                commentText = text.trim()
            )
        )
        dao.incrementPostCommentCount(postId)
    }
}
