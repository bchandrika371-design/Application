package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserPlantEntity
import com.example.data.remote.IndianCity
import com.example.data.remote.WeatherStatus
import com.example.ui.components.BotanicalPillBadge
import com.example.ui.components.CityPickerDialog
import com.example.ui.theme.RainBlueBadge
import com.example.ui.theme.RainBlueSurface
import com.example.ui.theme.ThrivingGreen
import com.example.util.DateUtils
import com.google.android.gms.location.LocationServices

@Composable
fun HomeGardenScreen(
    activeAccount: UserAccountEntity?,
    userPlants: List<UserPlantEntity>,
    weatherStatus: WeatherStatus?,
    isWeatherLoading: Boolean,
    rainOverrideDemo: Boolean,
    onOpenAccountDialog: () -> Unit,
    onSelectCity: (IndianCity) -> Unit,
    onUpdateCoordinates: (String, Double, Double) -> Unit,
    onRefreshWeather: () -> Unit,
    onToggleRainOverride: (Boolean) -> Unit,
    onSendReminderNotification: () -> Unit,
    onWaterPlant: (UserPlantEntity, Boolean) -> Unit,
    onSkipPlantForRain: (UserPlantEntity) -> Unit,
    onDeletePlant: (Int) -> Unit,
    onOpenCatalogTab: () -> Unit,
    onOpenGrowthTab: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSendReminderNotification()
        } else {
            onShowMessage("Notification permission denied. You can still view reminders in-app.")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchCoarseLocation(context, onUpdateCoordinates, onShowMessage)
        } else {
            onShowMessage("Location permission denied. Select an Indian city manually.")
        }
    }

    val today = remember { DateUtils.todayEpochDay() }
    val isRaining = weatherStatus?.shouldSkipOutdoorWatering == true

    val duePlants = remember(userPlants, today) {
        userPlants.filter { (today - it.lastWateredEpochDay) >= it.wateringIntervalDays }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Monsoon Garden Header
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_monsoon_garden),
                        contentDescription = "Sunlit Indian terrace and courtyard garden",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Black.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                            .align(Alignment.TopStart),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.45f),
                            contentColor = Color.White,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clickable { showCityPicker = true }
                                .testTag("city_picker_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = "City", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = weatherStatus?.cityName ?: "Bengaluru",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.92f),
                            contentColor = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clickable { onOpenAccountDialog() }
                                .testTag("home_account_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(activeAccount?.avatarColorHex ?: 0xFF1E5631L)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (activeAccount?.fullName ?: "G").take(1).uppercase(),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = activeAccount?.fullName?.split(" ")?.firstOrNull() ?: "Gardener",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Vriksha Care",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "${userPlants.size} plants in garden • 820+ Indian species catalog",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Rain-Aware Weather & Smart Skip Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isRaining) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isRaining) Icons.Default.Cloud else Icons.Default.WbSunny,
                                contentDescription = "Weather condition",
                                tint = if (isRaining) RainBlueBadge else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(30.dp)
                            )
                            Column {
                                Text(
                                    text = if (isRaining) {
                                        "Rain Detected — No Need to Water Outdoor Plants!"
                                    } else {
                                        "${weatherStatus?.weatherSummary ?: "Warm Garden Day"} in ${weatherStatus?.cityName ?: "Bengaluru"}"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val temp = weatherStatus?.temperatureC?.toInt() ?: 28
                                val humidity = weatherStatus?.humidityPercent ?: 65
                                val rainMm = weatherStatus?.precipitationMm ?: 0.0
                                Text(
                                    text = "$temp°C • Humidity $humidity% • Rain ${"%.1f".format(rainMm)} mm",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isWeatherLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        } else {
                            IconButton(
                                onClick = onRefreshWeather,
                                modifier = Modifier.testTag("refresh_weather_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh live weather")
                            }
                        }
                    }

                    if (isRaining) {
                        Surface(
                            color = RainBlueSurface,
                            contentColor = RainBlueBadge,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Smart Monsoon Rule: Outdoor plants are automatically marked Rain-Skipped today to protect roots from waterlogging. Check indoor pots only.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (!weatherStatus?.dailyForecasts.isNullOrEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(weatherStatus!!.dailyForecasts.take(5)) { day ->
                                Surface(
                                    color = if (day.isRainy) RainBlueSurface else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = day.dateIso.takeLast(5),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (day.isRainy) "Rain ${day.precipitationMm.toInt()}mm" else "${day.maxTempC.toInt()}°C",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (day.isRainy) RainBlueBadge else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Simulate Rainy Day",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "Preview auto-skip for outdoor watering",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = rainOverrideDemo,
                            onCheckedChange = onToggleRainOverride,
                            modifier = Modifier.testTag("simulate_rain_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onSendReminderNotification()
                                    } else {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    onSendReminderNotification()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("send_reminder_notification_button")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Care Alert", maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = onOpenGrowthTab,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_open_calendar_button")
                        ) {
                            Icon(Icons.Default.Thermostat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Calendar", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Today's Care Reminders
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Watering Reminders",
                    style = MaterialTheme.typography.titleLarge
                )
                BotanicalPillBadge(
                    text = "${duePlants.size} due",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        if (duePlants.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "All hydrated",
                            tint = ThrivingGreen,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "All caught up for today!",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Your plants are hydrated. Check the Watering Calendar for upcoming days.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(duePlants, key = { "due_${it.id}" }) { plant ->
                val skipBecauseRain = isRaining && plant.isOutdoor
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (skipBecauseRain) RainBlueSurface else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = plant.nickname,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${plant.hindiName} • ${if (plant.isOutdoor) "Outdoor" else "Indoor"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (skipBecauseRain) {
                                BotanicalPillBadge(
                                    text = "Rain-Skipped",
                                    containerColor = RainBlueBadge,
                                    contentColor = Color.White,
                                    icon = Icons.Default.Cloud
                                )
                            } else {
                                BotanicalPillBadge(
                                    text = "Needs Water",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    icon = Icons.Default.WaterDrop
                                )
                            }
                        }

                        if (skipBecauseRain) {
                            Text(
                                text = "Rain in ${weatherStatus?.cityName ?: "your area"} covers this outdoor plant — no need to water today.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RainBlueBadge
                            )
                            OutlinedButton(
                                onClick = { onSkipPlantForRain(plant) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Confirm Rain-Skip in Calendar")
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onWaterPlant(plant, false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("water_plant_button_${plant.id}")
                                ) {
                                    Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Water Now")
                                }
                                FilledTonalButton(
                                    onClick = { onWaterPlant(plant, true) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("+ Fertilizer")
                                }
                            }
                        }
                    }
                }
            }
        }

        // My Plant Collection Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Plant Collection",
                    style = MaterialTheme.typography.titleLarge
                )
                FilledTonalButton(
                    onClick = onOpenCatalogTab,
                    modifier = Modifier.testTag("add_plant_from_collection_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Plant")
                }
            }
        }

        if (userPlants.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Eco, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Your garden is waiting", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Explore 820+ Indian plants and add your first Tulsi, Hibiscus, or indoor foliage.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onOpenCatalogTab) {
                            Text("Browse 820+ Indian Plants")
                        }
                    }
                }
            }
        } else {
            items(userPlants, key = { "collection_${it.id}" }) { plant ->
                val daysSince = (today - plant.lastWateredEpochDay).coerceAtLeast(0)
                val daysLeft = (plant.wateringIntervalDays - daysSince).coerceAtLeast(0)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (plant.isOutdoor) Icons.Outlined.Park else Icons.Outlined.Home,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = plant.nickname,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${plant.commonName} (${plant.botanicalName})",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = { onDeletePlant(plant.id) }) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Remove ${plant.nickname}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Soil: ${plant.soilMix}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Fertilizer: ${plant.fertilizerSchedule}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BotanicalPillBadge(
                                text = if (daysLeft == 0L) "Due today" else "Next water in ${daysLeft}d",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (plant.isOutdoor) "Outdoor • Rain-Aware" else "Indoor",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCityName = weatherStatus?.cityName ?: "Bengaluru",
            onSelectCity = onSelectCity,
            onUseDeviceLocation = {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    fetchCoarseLocation(context, onUpdateCoordinates, onShowMessage)
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            onDismiss = { showCityPicker = false }
        )
    }
}

@SuppressLint("MissingPermission")
private fun fetchCoarseLocation(
    context: android.content.Context,
    onCoordinates: (String, Double, Double) -> Unit,
    onMessage: (String) -> Unit
) {
    try {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                onCoordinates("My Area (${"%.2f".format(loc.latitude)}, ${"%.2f".format(loc.longitude)})", loc.latitude, loc.longitude)
            } else {
                onMessage("GPS fix unavailable right now; pick an Indian city from the list.")
            }
        }.addOnFailureListener {
            onMessage("Could not read location; pick an Indian city from the list.")
        }
    } catch (e: Exception) {
        onMessage("Location services unavailable; select an Indian city manually.")
    }
}
