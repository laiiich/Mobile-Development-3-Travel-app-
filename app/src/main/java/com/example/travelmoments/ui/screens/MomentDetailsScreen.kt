package com.example.travelmoments.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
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
fun MomentDetailsScreen(
    momentId: Long,
    viewModel: MomentsViewModel,
    onNavigateBack: () -> Unit
) {
    var moment by remember { mutableStateOf<TravelMoment?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(momentId) {
        scope.launch {
            moment = viewModel.getMomentById(momentId)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Moment Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit"
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        moment?.let { currentMoment ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Photo
                AsyncImage(
                    model = File(currentMoment.photoPath),
                    contentDescription = "Photo of ${currentMoment.placeName}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                
                // Place name
                Text(
                    text = currentMoment.placeName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // Date
                Text(
                    text = formatDate(currentMoment.date),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Description
                if (currentMoment.description.isNotEmpty()) {
                    Divider()
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = currentMoment.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } ?: Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
    
    // Delete confirmation dialog
    if (showDeleteDialog && moment != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Moment") },
            text = { Text("Are you sure you want to delete this travel moment? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        moment?.let { currentMoment ->
                            viewModel.deleteMoment(currentMoment)
                            // Delete the photo file
                            File(currentMoment.photoPath).delete()
                        }
                        showDeleteDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Edit dialog
    if (showEditDialog && moment != null) {
        EditMomentDialog(
            moment = moment!!,
            onDismiss = { showEditDialog = false },
            onSave = { updatedMoment ->
                viewModel.updateMoment(updatedMoment)
                moment = updatedMoment
                showEditDialog = false
            }
        )
    }
}

@Composable
fun EditMomentDialog(
    moment: TravelMoment,
    onDismiss: () -> Unit,
    onSave: (TravelMoment) -> Unit
) {
    var placeName by remember { mutableStateOf(moment.placeName) }
    var description by remember { mutableStateOf(moment.description) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Moment") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = placeName,
                    onValueChange = { placeName = it },
                    label = { Text("Place Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (placeName.isNotBlank()) {
                        onSave(
                            moment.copy(
                                placeName = placeName,
                                description = description
                            )
                        )
                    }
                },
                enabled = placeName.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
