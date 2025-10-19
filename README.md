# Lesson 8: MVVM + Coroutines + Flow (Mock Repository)

## 📱 What You'll Build

By the end of this lesson, you'll have a fully functional Android app demonstrating modern MVVM architecture with real-time data loading, streaming, and search capabilities.

### App Screenshots

<table>
  <tr>
    <td><img src="screenshot/Screenshot_20251019_090940_AndroidKotlinLesson8.jpg" width="200"/></td>
    <td><img src="screenshot/Screenshot_20251019_090945_AndroidKotlinLesson8.jpg" width="200"/></td>
    <td><img src="screenshot/Screenshot_20251019_090950_AndroidKotlinLesson8.jpg" width="200"/></td>
    <td><img src="screenshot/Screenshot_20251019_090955_AndroidKotlinLesson8.jpg" width="200"/></td>
  </tr>
  <tr>
    <td align="center"><b>Load All Users</b><br/>Batch loading with progress</td>
    <td align="center"><b>Stream Users</b><br/>Real-time data streaming</td>
    <td align="center"><b>Load By ID</b><br/>Individual user loading</td>
    <td align="center"><b>Search</b><br/>Dynamic search results</td>
  </tr>
</table>

---

## 🎓 What You'll Learn

### Core Concepts
By completing this lesson, you will master:

1. **MVVM Architecture**
   - Separation of concerns (Model, View, ViewModel)
   - Single source of truth pattern
   - Unidirectional data flow
   - Lifecycle-aware components

2. **Kotlin Coroutines**
   - Launching coroutines with `viewModelScope`
   - Using `suspend` functions for async operations
   - Structured concurrency
   - Automatic cancellation and memory leak prevention

3. **StateFlow & MutableStateFlow**
   - Managing UI state with StateFlow
   - Private mutable state, public immutable exposure
   - Thread-safe state updates
   - State conflation for performance

4. **Flow API**
   - Creating cold streams with `flow { }`
   - Collecting flow emissions
   - Streaming data over time
   - Flow operators and transformations

5. **Jetpack Compose Integration**
   - Observing state with `collectAsState()`
   - Automatic recomposition on state changes
   - ViewModel integration with Compose
   - Building reactive UIs

6. **Repository Pattern**
   - Abstracting data sources
   - Mock data for testing and development
   - Simulating network delays
   - Easy swapping between mock and real APIs

---

## 🎯 Learning Objectives

This lesson demonstrates:
- **MVVM Architecture Pattern** (Model-View-ViewModel)
- **Kotlin Coroutines** for asynchronous operations
- **StateFlow & MutableStateFlow** for state management
- **Flow** for streaming data
- **collectAsState()** to observe StateFlow in Compose
- **Mock Repository** to simulate API calls with delays

---

## 📁 Project Structure

```
app/src/main/java/com/example/androidkotlinlesson8/
├── MainActivity.kt              # Entry point
├── data/
│   ├── User.kt                 # Data model
│   └── UiState.kt              # Sealed class for UI states
├── repository/
│   └── UserRepository.kt       # Mock data source with suspend functions
├── viewmodel/
│   └── UserViewModel.kt        # Business logic & state management
└── ui/
    ├── UserScreen.kt           # Main composable UI
    └── theme/                  # Theme files
```

---

## 🏗️ Architecture Components

### 1. **Data Layer** (`data/`)

#### `User.kt` - Data Model
```kotlin
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val age: Int
)
```

#### `UiState.kt` - State Management
A sealed class to represent different UI states:
- `Idle` - Initial state
- `Loading` - Loading data
- `Success<T>` - Data loaded successfully
- `Error` - Error occurred

### 2. **Repository Layer** (`repository/`)

#### `UserRepository.kt` - Mock Data Source
Simulates API calls with delays:
- `suspend fun getUsers()` - Loads all users (2s delay)
- `suspend fun getUserById(id)` - Loads single user (1.5s delay)
- `fun getUsersFlow()` - Streams users one by one (Flow)
- `suspend fun searchUsers(query)` - Search functionality (0.8s delay)

**Key Concept:** `suspend` functions allow asynchronous operations without blocking the main thread.

### 3. **ViewModel Layer** (`viewmodel/`)

#### `UserViewModel.kt` - Business Logic & State
Manages app state using StateFlow:

**MutableStateFlow** (private):
- Can be modified internally
- Holds the current state

**StateFlow** (public):
- Read-only for external observers
- Exposed to the UI layer

**Key Functions:**
- `loadUsers()` - Loads all users
- `loadUserById(id)` - Loads specific user
- `streamUsers()` - Streams users using Flow
- `searchUsers(query)` - Searches users

**Important:** All network operations run in `viewModelScope.launch { }` which automatically cancels when ViewModel is destroyed.

### 4. **UI Layer** (`ui/`)

#### `UserScreen.kt` - Compose UI
Four tabs demonstrating different patterns:

1. **Load All** - Load all users at once
2. **Stream** - Stream users one by one (Flow)
3. **Load By ID** - Load individual users
4. **Search** - Search functionality with debouncing

**Key Concept:** `collectAsState()` observes StateFlow and triggers recomposition when state changes.

---

## 🔑 Key Concepts Explained

### StateFlow vs MutableStateFlow

```kotlin
// In ViewModel:
private val _usersState = MutableStateFlow<UiState<List<User>>>(UiState.Idle)
val usersState: StateFlow<UiState<List<User>>> = _usersState.asStateFlow()

// In Composable:
val usersState by viewModel.usersState.collectAsState()
```

- **MutableStateFlow**: Can emit new values (used internally in ViewModel)
- **StateFlow**: Read-only view (exposed to UI)
- **collectAsState()**: Converts Flow to Compose State for recomposition

### Coroutines in ViewModel

```kotlin
viewModelScope.launch {
    _usersState.value = UiState.Loading
    try {
        val users = repository.getUsers() // suspend function
        _usersState.value = UiState.Success(users)
    } catch (e: Exception) {
        _usersState.value = UiState.Error(e.message ?: "Unknown error")
    }
}
```

- `viewModelScope`: Lifecycle-aware coroutine scope
- Automatically cancelled when ViewModel is cleared
- Prevents memory leaks

### Flow for Streaming Data

```kotlin
// Repository:
fun getUsersFlow(): Flow<User> = flow {
    mockUsers.forEach { user ->
        delay(500)
        emit(user)
    }
}

// ViewModel:
repository.getUsersFlow().collect { user ->
    _streamingUsers.value = _streamingUsers.value + user
}
```

Flow emits values over time, perfect for streaming data.

---

## 🎨 Features Demonstrated

### 1. Load All Users
- Shows Loading state with CircularProgressIndicator
- Simulates 2-second network delay
- Displays all users in a LazyColumn

### 2. Stream Users (Flow)
- Demonstrates Flow for streaming data
- Users appear one by one (500ms each)
- Shows real-time counter

### 3. Load By ID
- Five buttons to load users by ID
- Individual loading states
- Error handling for invalid IDs

### 4. Search
- Text input with search functionality
- Loading state during search
- Clear button to reset
- Empty state when no results found

---

## 🚀 How to Run

1. Open project in Android Studio
2. Wait for Gradle sync to complete
3. Run the app on an emulator or device
4. Try different tabs to see various patterns

---

## 📝 Learning Points

### MVVM Benefits
✅ Separation of concerns
✅ Testable business logic
✅ UI independent of data logic
✅ Lifecycle-aware components

### Coroutines Benefits
✅ Non-blocking asynchronous code
✅ Easy error handling
✅ Automatic cancellation
✅ Sequential code that's easy to read

### StateFlow Benefits
✅ Always has a value (no null)
✅ Conflates emissions (only latest matters)
✅ Thread-safe
✅ Perfect for UI state

### Flow Benefits
✅ Cold stream (only active when collected)
✅ Can emit multiple values over time
✅ Built-in operators for transformation
✅ Cancellable

---

## 🔍 Code Patterns to Study

1. **Sealed Classes for UI State**
   - Type-safe state representation
   - Exhaustive when expressions

2. **Repository Pattern**
   - Abstract data sources
   - Easy to swap implementations (mock vs real API)

3. **Single Source of Truth**
   - ViewModel holds the state
   - UI observes and reacts

4. **Unidirectional Data Flow**
   - UI sends events to ViewModel
   - ViewModel updates state
   - UI reacts to state changes

---

## 🎓 Next Steps

- Add dependency injection (Hilt/Koin)
- Implement real API calls with Retrofit
- Add local database with Room
- Implement pull-to-refresh
- Add pagination for large lists
- Implement offline-first architecture

---

## 📚 Additional Resources

- [Kotlin Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [StateFlow and SharedFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)
- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [ViewModel Overview](https://developer.android.com/topic/libraries/architecture/viewmodel)
