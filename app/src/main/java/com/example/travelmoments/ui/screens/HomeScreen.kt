package com.example.travelmoments.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.travelmoments.data.TravelMoment
import com.example.travelmoments.viewmodel.MomentsViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MomentsViewModel,
    onAddMoment: () -> Unit,
    onMomentClick: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allMoments by viewModel.moments.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var showGrouped by remember { mutableStateOf(false) }
    
    // Storage Access Framework launcher for export
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                        val jsonContent = createJsonBackup(allMoments)
                        outputStream.write(jsonContent.toByteArray())
                        outputStream.flush()
                    }
                    android.widget.Toast.makeText(
                        context, 
                        "Exported ${allMoments.size} moments successfully!", 
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    android.widget.Toast.makeText(
                        context, 
                        "Export failed: ${e.message}", 
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    // Filter moments based on search query
    val filteredMoments = remember(allMoments, searchQuery) {
        if (searchQuery.isBlank()) {
            allMoments
        } else {
            allMoments.filter { moment ->
                moment.placeName.contains(searchQuery, ignoreCase = true) ||
                moment.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Travel Moments") },
                actions = {
                    // Export/Backup button
                    IconButton(onClick = {
                        val fileName = "travel_moments_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
                        exportLauncher.launch(fileName)
                    }) {
                        Text(
                            text = "💾",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    // Toggle grouped view
                    IconButton(onClick = { showGrouped = !showGrouped }) {
                        Text(
                            text = if (showGrouped) "📋" else "📅",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMoment,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Moment"
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Search bar
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            // Content
            if (filteredMoments.isEmpty()) {
                EmptyState(
                    modifier = Modifier.fillMaxSize(),
                    searchActive = searchQuery.isNotBlank()
                )
            } else {
                if (showGrouped) {
                    GroupedMomentsList(
                        moments = filteredMoments,
                        onMomentClick = onMomentClick,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    MomentsList(
                        moments = filteredMoments,
                        onMomentClick = onMomentClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Search by place or description...") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search"
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search"
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun EmptyState(modifier: Modifier = Modifier, searchActive: Boolean = false) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (searchActive) "No moments found" else "No travel moments yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (searchActive) "Try a different search" else "Tap + to add your first memory",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MomentsList(
    moments: List<TravelMoment>,
    onMomentClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(moments, key = { it.id }) { moment ->
            MomentCard(
                moment = moment,
                onClick = { onMomentClick(moment.id) }
            )
        }
    }
}

@Composable
fun MomentCard(
    moment: TravelMoment,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Photo thumbnail
            AsyncImage(
                model = File(moment.photoPath),
                contentDescription = "Photo of ${moment.placeName}",
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            
            // Details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = moment.placeName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = formatDate(moment.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (moment.description.isNotEmpty()) {
                    Text(
                        text = moment.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun GroupedMomentsList(
    moments: List<TravelMoment>,
    onMomentClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    // Group moments by date range (trips within 7 days are considered same trip)
    val groupedMoments = remember(moments) {
        groupMomentsByTrip(moments)
    }
    
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        groupedMoments.forEach { (tripName, tripMoments) ->
            item {
                TripGroup(
                    tripName = tripName,
                    moments = tripMoments,
                    onMomentClick = onMomentClick
                )
            }
        }
    }
}

@Composable
fun TripGroup(
    tripName: String,
    moments: List<TravelMoment>,
    onMomentClick: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column {
            // Trip header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tripName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${moments.size} moment${if (moments.size != 1) "s" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (expanded) "▼" else "▶",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            // Trip moments (expandable)
            if (expanded) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moments.forEach { moment ->
                        MomentCard(
                            moment = moment,
                            onClick = { onMomentClick(moment.id) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private fun groupMomentsByTrip(moments: List<TravelMoment>): Map<String, List<TravelMoment>> {
    if (moments.isEmpty()) return emptyMap()
    
    val sorted = moments.sortedByDescending { it.date }
    val groups = mutableMapOf<String, MutableList<TravelMoment>>()
    
    var currentTripMoments = mutableListOf<TravelMoment>()
    var currentTripNumber = 1
    
    sorted.forEachIndexed { index, moment ->
        if (index == 0) {
            // First moment starts first trip
            currentTripMoments.add(moment)
        } else {
            val previousMoment = sorted[index - 1]
            val daysDiff = (previousMoment.date - moment.date) / (1000 * 60 * 60 * 24)
            
            if (daysDiff <= 7) {
                // Same trip - within 7 days of previous moment
                currentTripMoments.add(moment)
            } else {
                // New trip - save previous trip and start new one
                val tripStart = currentTripMoments.minOf { it.date }
                val tripEnd = currentTripMoments.maxOf { it.date }
                val tripName = formatTripName(tripStart, tripEnd, currentTripNumber)
                groups[tripName] = currentTripMoments
                
                // Start new trip
                currentTripNumber++
                currentTripMoments = mutableListOf(moment)
            }
        }
        
        // Add last trip
        if (index == sorted.size - 1) {
            val tripStart = currentTripMoments.minOf { it.date }
            val tripEnd = currentTripMoments.maxOf { it.date }
            val tripName = formatTripName(tripStart, tripEnd, currentTripNumber)
            groups[tripName] = currentTripMoments
        }
    }
    
    return groups.toMap()
}

private fun formatTripName(startDate: Long, endDate: Long, tripNumber: Int): String {
    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
    val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date(startDate))
    
    return if (startDate == endDate) {
        "${sdf.format(Date(startDate))}, $year - Trip $tripNumber"
    } else {
        "${sdf.format(Date(startDate))} - ${sdf.format(Date(endDate))}, $year - Trip $tripNumber"
    }
}

private fun createJsonBackup(moments: List<TravelMoment>): String {
    return buildString {
        append("{\n")
        append("  \"exportDate\": \"${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\",\n")
        append("  \"totalMoments\": ${moments.size},\n")
        append("  \"moments\": [\n")
        
        moments.forEachIndexed { index, moment ->
            append("    {\n")
            append("      \"id\": ${moment.id},\n")
            append("      \"placeName\": \"${moment.placeName.replace("\"", "\\\"")}\",\n")
            append("      \"description\": \"${moment.description.replace("\"", "\\\"")}\",\n")
            append("      \"date\": ${moment.date},\n")
            append("      \"dateFormatted\": \"${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(moment.date))}\",\n")
            append("      \"photoPath\": \"${moment.photoPath.replace("\\", "\\\\")}\"\n")
            append("    }${if (index < moments.size - 1) "," else ""}\n")
        }
        
        append("  ]\n")
        append("}")
    }
}
