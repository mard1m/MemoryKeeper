# 📖 MemoryKeeper - Personal Journal & Reflection App

[![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Room](https://img.shields.io/badge/Room-4285F4?style=for-the-badge&logo=google&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![MVVM](https://img.shields.io/badge/MVVM-FF6B6B?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/jetpack/guide)

> A beautiful, feature-rich Android journal application for collecting memories, thoughts, and reflections with advanced search, mood tracking, and image support.

## Features

### Core Functionality
- **CRUD Operations**: Create, Read, Update, and Delete journal entries
- **Advanced Search**: Real-time search through titles and content
- **Smart Filtering**: Filter by category, mood, or date
- **Mood Tracking**: 1-5 scale mood rating with emoji visualization
- **Image Support**: Attach photos from camera or gallery
- **Date Organization**: Automatic timestamping and chronological ordering
- **Local Storage**: Secure SQLite database with Room persistence


## Installation

### Prerequisites
- **Android Studio** (Arctic Fox or later)
- **Android SDK** (API level 24 or higher)
- **Java Development Kit (JDK)** 11 or later
- **Git** for cloning the repository

### Step-by-Step Setup

1. **Clone the Repository**
   ```bash
   git clone https://github.com/yourusername/memorykeeper-journal.git
   cd memorykeeper-journal
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to the cloned directory and select it

3. **Sync Project**
   - Wait for Gradle sync to complete
   - If prompted, update Gradle version and sync again

4. **Build and Run**
   - Connect an Android device or start an emulator
   - Click the "Run" button or press `Shift + F10`
   - Select your target device and wait for installation

### Build Configuration

The app is configured for:
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 34 (Android 14)
- **Compile SDK**: API 34
- **Kotlin Version**: 1.9.0

## How to Use

### Main Screen
- **View Entries**: All journal entries are displayed in a scrollable list
- **Search**: Use the search bar to find specific entries
- **Filter**: Tap filter chips to view entries by category or mood
- **Add New**: Tap the floating action button (+) to create a new entry

### Creating Entries
1. Tap the **+** button on the main screen
2. Enter a **title** for your journal entry
3. Write your **content** in the main text area
4. Set your **mood** using the 1-5 star rating
5. Choose a **category** from the dropdown
6. **Optional**: Add an image by tapping the camera or gallery button
7. Tap **Save** in the menu to store your entry

### Finding Entries
- **Quick Search**: Type in the search bar to find entries instantly
- **Category Filter**: Tap category chips to filter entries
- **Mood Filter**: Use mood filters to find entries by emotional state
- **Date Navigation**: Entries are automatically sorted by creation date

### Editing Entries
1. Tap on any entry in the list to view details
2. Tap the **Edit** button (pencil icon) in the menu
3. Modify any field as needed
4. Tap **Save** to update the entry

### Deleting Entries
1. **Long-press** on an entry in the list, or
2. **Tap** on an entry and select **Delete** from the menu
3. Confirm deletion in the dialog

### Image Management
- **Camera**: Take a new photo directly in the app
- **Gallery**: Select existing photos from your device
- **View**: Tap on images in entries to view them full-screen
- **Remove**: Use the remove button to delete attached images

## Testing

### Unit Testing
Run unit tests to verify core business logic:

```bash
# Run all unit tests
./gradlew test

# Run specific test class
./gradlew test --tests DateConverterTest

# Run tests with coverage
./gradlew testDebugUnitTestCoverage
```

### UI Testing with Espresso
Run UI tests to verify user interface functionality:

```bash
# Run all UI tests
./gradlew connectedAndroidTest

# Run specific test class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.memorykeeper.journal.MainActivityTest

# Run tests on specific device
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.memorykeeper.journal.ui.fragment.JournalListFragmentTest
```

### Building for Release
```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Build release bundle
./gradlew bundleRelease
```
