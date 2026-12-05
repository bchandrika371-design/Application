package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.GrowthLogEntity
import com.example.data.model.UserPlantEntity
import com.example.data.model.WateringLogEntity
import com.example.ui.components.BotanicalPillBadge
import com.example.ui.theme.RainBlueBadge
import com.example.ui.theme.RainBlueSurface
import com.example.ui.theme.TerracottaSecondary
import com.example.ui.theme.ThrivingGreen
import com.example.util.DateUtils
import java.util.Calendar

@Composable
fun CalendarGrowthScreen(
    userPlants: List<UserPlantEntity>,
    wateringLogs: List<WateringLogEntity>,
    growthLogs: List<GrowthLogEntity>,
    isRainingToday: Boolean,
    onAddGrowthLog: (plantId: Int, heightCm: Float, leafCount: Int, healthStatus: String, notes: String, photoUri: String?) -> Unit
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Watering Calendar, 1 = Growth Tracker

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_watering_calendar")
            ) {
                Text("Watering Calendar")
            }
            SegmentedButton(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = { Icon(Icons.Default.ShowChart, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_growth_tracker")
            ) {
                Text("Growth Tracker")
            }
        }

        if (selectedSection == 0) {
            WateringCalendarSection(
                userPlants = userPlants,
                wateringLogs = wateringLogs,
                isRainingToday = isRainingToday
            )
        } else {
            GrowthTrackerSection(
                userPlants = userPlants,
                growthLogs = growthLogs,
                onAddGrowthLog = onAddGrowthLog
            )
        }
    }
}

@Composable
private fun WateringCalendarSection(
    userPlants: List<UserPlantEntity>,
    wateringLogs: List<WateringLogEntity>,
    isRainingToday: Boolean
) {
    val todayCal = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    val todayEpoch = remember { DateUtils.todayEpochDay() }
    var selectedDayEpoch by remember { mutableLongStateOf(todayEpoch) }

    val logsByDay = remember(wateringLogs) {
        wateringLogs.groupBy { it.epochDay }
    }

    val dueDaysSet = remember(userPlants, currentYear, currentMonth, todayEpoch) {
        val daysInM = DateUtils.daysInMonth(currentYear, currentMonth)
        val result = mutableSetOf<Long>()
        for (d in 1..daysInM) {
            val epoch = DateUtils.epochDayFor(currentYear, currentMonth, d)
            if (epoch >= todayEpoch) {
                val hasDue = userPlants.any { plant ->
                    val diff = epoch - plant.lastWateredEpochDay
                    diff > 0 && diff % plant.wateringIntervalDays.coerceAtLeast(1) == 0L
                }
                if (hasDue) result.add(epoch)
            }
        }
        result
    }

    val daysInMonth = DateUtils.daysInMonth(currentYear, currentMonth)
    val firstOffset = DateUtils.firstDayOfWeekInMonth(currentYear, currentMonth)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (currentMonth == 0) {
                                currentMonth = 11
                                currentYear -= 1
                            } else {
                                currentMonth -= 1
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                        }
                        Text(
                            text = DateUtils.formatMonthYear(currentYear, currentMonth),
                            style = MaterialTheme.typography.titleLarge
                        )
                        IconButton(onClick = {
                            if (currentMonth == 11) {
                                currentMonth = 0
                                currentYear += 1
                            } else {
                                currentMonth += 1
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val totalCells = firstOffset + daysInMonth
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - firstOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val epoch = DateUtils.epochDayFor(currentYear, currentMonth, dayNum)
                                    val dayLogs = logsByDay[epoch].orEmpty()
                                    val hasWatered = dayLogs.any { it.status == "WATERED" }
                                    val hasRainSkip = dayLogs.any { it.status == "RAIN_SKIPPED" } || (epoch == todayEpoch && isRainingToday)
                                    val hasFertilized = dayLogs.any { it.status == "FERTILIZED" }
                                    val isScheduledDue = epoch in dueDaysSet
                                    val isSelected = epoch == selectedDayEpoch
                                    val isToday = epoch == todayEpoch

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                    isToday -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .then(
                                                if (isScheduledDue && !isSelected) {
                                                    Modifier.border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                                } else Modifier
                                            )
                                            .clickable { selectedDayEpoch = epoch },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                if (hasWatered) Box(Modifier.size(5.dp).clip(CircleShape).background(ThrivingGreen))
                                                if (hasRainSkip) Box(Modifier.size(5.dp).clip(CircleShape).background(RainBlueBadge))
                                                if (hasFertilized) Box(Modifier.size(5.dp).clip(CircleShape).background(TerracottaSecondary))
                                                if (isScheduledDue && !hasWatered && !hasRainSkip) {
                                                    Box(Modifier.size(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)))
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot(ThrivingGreen, "Watered")
                        LegendDot(RainBlueBadge, "Rain-Skipped")
                        LegendDot(TerracottaSecondary, "Fertilized")
                        LegendDot(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), "Due")
                    }
                }
            }
        }

        item {
            Text(
                text = "Schedule & Logs for ${DateUtils.formatShortDate(selectedDayEpoch)}",
                style = MaterialTheme.typography.titleMedium
            )
        }

        val selectedLogs = logsByDay[selectedDayEpoch].orEmpty()
        val scheduledForSelected = if (selectedDayEpoch >= todayEpoch) {
            userPlants.filter { plant ->
                val diff = selectedDayEpoch - plant.lastWateredEpochDay
                diff >= 0 && (diff == 0L && selectedDayEpoch == todayEpoch && plant.wateringIntervalDays == 1 ||
                    (diff > 0 && diff % plant.wateringIntervalDays.coerceAtLeast(1) == 0L))
            }
        } else emptyList()

        if (selectedLogs.isEmpty() && scheduledForSelected.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No watering events or scheduled plants for this date.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(selectedLogs, key = { "log_${it.id}" }) { log ->
                val (bg, fg, icon) = when (log.status) {
                    "RAIN_SKIPPED" -> Triple(RainBlueSurface, RainBlueBadge, Icons.Default.Cloud)
                    "FERTILIZED" -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, Icons.Outlined.Science)
                    else -> Triple(MaterialTheme.colorScheme.primaryContainer, ThrivingGreen, Icons.Default.WaterDrop)
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = bg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(icon, contentDescription = log.status, tint = fg)
                        Column {
                            Text(log.plantName, style = MaterialTheme.typography.titleSmall)
                            Text("${log.status.replace('_', ' ')} • ${log.note}", style = MaterialTheme.typography.bodySmall, color = fg)
                        }
                    }
                }
            }

            items(scheduledForSelected, key = { "sched_${it.id}_$selectedDayEpoch" }) { plant ->
                val skipNote = if (selectedDayEpoch == todayEpoch && isRainingToday && plant.isOutdoor) {
                    "Rain today — no need to water!"
                } else {
                    "Scheduled every ${plant.wateringIntervalDays} day(s)"
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("${plant.nickname} (Upcoming)", style = MaterialTheme.typography.titleSmall)
                            Text(skipNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun GrowthTrackerSection(
    userPlants: List<UserPlantEntity>,
    growthLogs: List<GrowthLogEntity>,
    onAddGrowthLog: (plantId: Int, heightCm: Float, leafCount: Int, healthStatus: String, notes: String, photoUri: String?) -> Unit
) {
    var selectedPlantId by remember(userPlants) {
        mutableIntStateOf(userPlants.firstOrNull()?.id ?: -1)
    }
    var showLogDialog by remember { mutableStateOf(false) }

    val selectedPlant = userPlants.firstOrNull { it.id == selectedPlantId } ?: userPlants.firstOrNull()
    val plantLogs = remember(growthLogs, selectedPlant?.id) {
        growthLogs.filter { it.plantId == selectedPlant?.id }.sortedBy { it.dateEpochDay }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (userPlants.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Add a plant to your collection first to track its height, leaves, and bloom milestones.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Plant", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = { showLogDialog = true },
                        modifier = Modifier.testTag("open_log_growth_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Growth")
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(userPlants, key = { it.id }) { plant ->
                        FilterChip(
                            selected = plant.id == selectedPlant?.id,
                            onClick = { selectedPlantId = plant.id },
                            label = { Text(plant.nickname) }
                        )
                    }
                }
            }

            item {
                GrowthHeightChartCard(
                    plantName = selectedPlant?.nickname ?: "",
                    logs = plantLogs
                )
            }

            item {
                Text(
                    text = "Growth Journal (${plantLogs.size} entries)",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (plantLogs.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No growth measurements yet for ${selectedPlant?.nickname}. Tap 'Log Growth' to record height & leaf count.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(plantLogs.reversed(), key = { it.id }) { log ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!log.photoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = Uri.parse(log.photoUri),
                                    contentDescription = "Growth progress photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = DateUtils.formatShortDate(log.dateEpochDay),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    BotanicalPillBadge(
                                        text = log.healthStatus,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = "Height: ${log.heightCm} cm • Leaves: ${log.leafCount}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (log.notes.isNotBlank()) {
                                    Text(
                                        text = log.notes,
                                        style = MaterialTheme.typography.bodySmall,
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

    if (showLogDialog && selectedPlant != null) {
        AddGrowthLogDialog(
            plant = selectedPlant,
            lastLog = plantLogs.lastOrNull(),
            onSave = { heightCm, leafCount, health, notes, photoUri ->
                onAddGrowthLog(selectedPlant.id, heightCm, leafCount, health, notes, photoUri)
                showLogDialog = false
            },
            onDismiss = { showLogDialog = false }
        )
    }
}

@Composable
private fun GrowthHeightChartCard(
    plantName: String,
    logs: List<GrowthLogEntity>
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fillTop = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val fillBottom = Color.Transparent
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("$plantName Growth Curve", style = MaterialTheme.typography.titleMedium)
                    val deltaCm = if (logs.size >= 2) logs.last().heightCm - logs.first().heightCm else 0f
                    val deltaLeaves = if (logs.size >= 2) logs.last().leafCount - logs.first().leafCount else 0
                    Text(
                        text = if (logs.size >= 2) {
                            "+${"%.1f".format(deltaCm)} cm & +$deltaLeaves leaves recorded"
                        } else {
                            "Record 2+ logs to view growth trend"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                logs.lastOrNull()?.let { latest ->
                    BotanicalPillBadge(
                        text = "${latest.heightCm} cm",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            if (logs.size >= 2) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    val pad = 16.dp.toPx()
                    val w = size.width - pad * 2
                    val h = size.height - pad * 2

                    val minVal = (logs.minOf { it.heightCm } - 2f).coerceAtLeast(0f)
                    val maxVal = (logs.maxOf { it.heightCm } + 2f).coerceAtLeast(minVal + 1f)
                    val span = maxVal - minVal

                    for (i in 0..3) {
                        val y = pad + h * (i / 3f)
                        drawLine(gridColor, Offset(pad, y), Offset(pad + w, y), strokeWidth = 1.dp.toPx())
                    }

                    val points = logs.mapIndexed { index, entry ->
                        val x = pad + w * (index.toFloat() / (logs.size - 1))
                        val normY = (entry.heightCm - minVal) / span
                        val y = pad + h * (1f - normY)
                        Offset(x, y)
                    }

                    val linePath = Path().apply {
                        points.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                    }

                    val areaPath = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, pad + h)
                        lineTo(points.first().x, pad + h)
                        close()
                    }

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(listOf(fillTop, fillBottom))
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    points.forEach { pt ->
                        drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
                        drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Log at least 2 measurements to plot height progression.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AddGrowthLogDialog(
    plant: UserPlantEntity,
    lastLog: GrowthLogEntity?,
    onSave: (heightCm: Float, leafCount: Int, healthStatus: String, notes: String, photoUri: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var heightText by remember { mutableStateOf(((lastLog?.heightCm ?: 20f) + 2f).toString()) }
    var leafText by remember { mutableStateOf(((lastLog?.leafCount ?: 15) + 4).toString()) }
    var healthStatus by remember { mutableStateOf("Thriving") }
    var notes by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Growth: ${plant.nickname}", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("growth_height_input")
                )
                OutlinedTextField(
                    value = leafText,
                    onValueChange = { leafText = it },
                    label = { Text("Approx. Leaf Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("growth_leaf_input")
                )
                Text("Plant Health", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Thriving", "Blooming", "New Sprouts", "Needs Care")) { status ->
                        FilterChip(
                            selected = healthStatus == status,
                            onClick = { healthStatus = status },
                            label = { Text(status) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Care notes (fertilizer, new buds, pruning...)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (selectedPhotoUri == null) "Attach Progress Photo" else "Photo Attached ✓")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = heightText.toFloatOrNull() ?: 25f
                    val l = leafText.toIntOrNull() ?: 20
                    onSave(h, l, healthStatus, notes, selectedPhotoUri)
                },
                modifier = Modifier.testTag("save_growth_log_button")
            ) {
                Text("Save Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
