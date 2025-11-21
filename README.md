# Travel Moments


## 📱 Screenshots

### Home Screen
![Home Screen](home_screen.png)
*Browse all your travel moments with search functionality and trip grouping*

### Search & Filter
![Search Feature](search_bar.png)
*Real-time search to find moments by place name or keywords*

### Add New Moment
![Add Moment](add_moments.png)
*Capture photos and add details about your travel experiences*

### Trip Grouping
![Trip Grouping](trip_grouping.png)
*Automatically groups moments by trip with expandable sections*

### Moment Details
![Moment Details](moment_details.png)
*View full details with edit and delete options*

### Export Backup
![Export Backup](export_backup.png)
*Export all moments to JSON using Storage Access Framework*

## ✨ Features

### Core Features
- **Photo Capture**: Use CameraX to capture travel photos directly in the app
- **Persistent Storage**: Room database with reactive Flow-based queries
- **Navigation**: Seamless screen navigation with Jetpack Navigation Compose
- **Material 3 Design**: Modern UI with dynamic theming and elevated cards
- **Reactive UI**: StateFlow ensures real-time updates across all screens
- **Edit & Delete**: Modify existing moments or remove them with confirmation dialogs
- **Auto-filled Date**: Automatically captures timestamp when creating moments

### Advanced Features
- **Search Bar**: Filter moments by place name or description in real-time
- **Trip Grouping**: Automatically groups moments into trips (7-day date ranges) with expandable/collapsible sections
- **Cloud Backup**: Export all moments to JSON file using Storage Access Framework - choose where to save (e.g., Downloads)


## 🏗️ Architecture

### MVVM Pattern
```
UI Layer (Compose Screens)
    ↓
ViewModel (MomentsViewModel)
    ↓
Repository (MomentsRepository)
    ↓
Data Source (Room Database)
```

### Project Structure
```
com.example.travelmoments/
├── data/
│   ├── TravelMoment.kt          # Entity class
│   ├── TravelMomentDao.kt       # Database access object
│   ├── AppDatabase.kt           # Room database
│   └── MomentsRepository.kt     # Repository pattern
├── viewmodel/
│   └── MomentsViewModel.kt      # ViewModel for UI state
├── navigation/
│   ├── Screen.kt                # Navigation routes
│   └── AppNavigation.kt         # NavHost setup
├── ui/
│   ├── screens/
│   │   ├── HomeScreen.kt        # Main screen with list
│   │   ├── AddMomentScreen.kt   # Photo capture & input
│   │   └── MomentDetailsScreen.kt # Details with edit/delete
│   └── theme/                   # Material 3 theming
└── MainActivity.kt              # Entry point
```

## 🛠️ Technology Stack

### Core Libraries
- **Kotlin 2.0.21** - Modern programming language for Android
- **Jetpack Compose** - Declarative UI framework
- **Material 3** - Latest Material Design components

### Jetpack Components
- **Room 2.6.1** - Local database with KSP code generation
- **Navigation Compose 2.8.4** - Type-safe navigation
- **ViewModel** - Lifecycle-aware state management
- **StateFlow** - Reactive state management

### Additional Libraries
- **CameraX 1.4.1** - Camera integration
- **Coil 2.5.0** - Async image loading
- **FileProvider** - Secure file sharing
- **Storage Access Framework** - User-controlled file export

## 📋 Requirements

- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Compile SDK**: 36
- **Java Version**: 11


## 💡 Usage Guide

### Adding a Travel Moment
1. Tap the **+** floating action button on the home screen
2. Tap **"Take Photo"** to capture an image
3. Fill in the **Place Name** and **Description**
4. The **Date** is automatically filled with the current timestamp
5. Tap **"Save Moment"** to store it in the database

### Viewing & Managing Moments
- **View Details**: Tap any moment card to see full details
- **Edit**: On the details screen, tap the edit icon (✏️) to modify
- **Delete**: Tap the delete icon (🗑️) and confirm to remove

### Using Advanced Features

#### Search
- Use the search bar at the top of the home screen
- Type place names or keywords to filter moments in real-time
- Tap the X icon to clear the search

#### Trip Grouping
- Tap the 📅 icon in the top bar to toggle trip grouping
- Moments within 7 days are grouped as a single trip
- Tap trip headers to expand/collapse sections
- Shows trip date range and moment count

#### Export Backup
- Tap the 💾 icon in the top bar
- Choose where to save the JSON file (Downloads, Google Drive, etc.)
- File includes all moments with metadata and photo paths
- JSON format for easy parsing and backup restoration

## 📊 Database Schema

### TravelMoment Entity
```kotlin
@Entity(tableName = "travel_moments")
data class TravelMoment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val photoPath: String,
    val placeName: String,
    val description: String,
    val date: Long
)
```

### Database Operations
- **getAllMoments()**: Returns `Flow<List<TravelMoment>>` sorted by date (descending)
- **getMomentById(id)**: Retrieve single moment by ID
- **insertMoment(moment)**: Add new moment, returns generated ID
- **updateMoment(moment)**: Update existing moment
- **deleteMoment(moment)**: Remove moment from database

## 🔒 Permissions

### Required Permissions
- **CAMERA**: Capture photos for travel moments
- **WRITE_EXTERNAL_STORAGE**: For devices below Android 10 (API 29)

### Runtime Permissions
The app properly handles runtime permission requests for camera access.

## 📦 Dependencies

All dependencies are managed using Gradle Version Catalogs (`libs.versions.toml`):

```toml
[versions]
kotlin = "2.0.21"
agp = "8.7.3"
composeBom = "2024.09.00"
room = "2.6.1"
navigation = "2.8.4"
camerax = "1.4.1"
coil = "2.5.0"

[libraries]
# Core Android
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version = "1.15.0" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version = "2.8.7" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version = "1.9.3" }

# Jetpack Compose
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
# ... and more
```
