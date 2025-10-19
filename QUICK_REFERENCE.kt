// QUICK REFERENCE: MVVM + Coroutines + Flow Patterns

// ============================================
// 1. STATEFLOW PATTERN IN VIEWMODEL
// ============================================

class MyViewModel : ViewModel() {
    // Private MutableStateFlow - can be modified internally
    private val _state = MutableStateFlow<UiState<Data>>(UiState.Idle)

    // Public StateFlow - read-only for UI
    val state: StateFlow<UiState<Data>> = _state.asStateFlow()

    fun loadData() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val data = repository.getData()
                _state.value = UiState.Success(data)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Error")
            }
        }
    }
}

// ============================================
// 2. COLLECTING STATEFLOW IN COMPOSE
// ============================================

@Composable
fun MyScreen(viewModel: MyViewModel = viewModel()) {
    // Convert StateFlow to Compose State
    val state by viewModel.state.collectAsState()

    // React to state changes
    when (state) {
        is UiState.Idle -> { /* Initial state */ }
        is UiState.Loading -> CircularProgressIndicator()
        is UiState.Success -> { /* Display data */ }
        is UiState.Error -> { /* Show error */ }
    }
}

// ============================================
// 3. SUSPEND FUNCTIONS IN REPOSITORY
// ============================================

class MyRepository {
    // Suspend function - can be called from coroutine
    suspend fun getData(): List<Item> {
        delay(1000) // Simulates network delay
        return mockData
    }

    // Returns Flow for streaming data
    fun getDataFlow(): Flow<Item> = flow {
        items.forEach { item ->
            delay(500)
            emit(item)
        }
    }
}

// ============================================
// 4. FLOW COLLECTION IN VIEWMODEL
// ============================================

fun streamData() {
    viewModelScope.launch {
        repository.getDataFlow().collect { item ->
            // Update state for each emitted item
            _items.value = _items.value + item
        }
    }
}

// ============================================
// 5. SEALED CLASS FOR UI STATE
// ============================================

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

// ============================================
// 6. VIEWMODELSCOPE BENEFITS
// ============================================

// ✅ Automatically cancelled when ViewModel is cleared
// ✅ No memory leaks
// ✅ No need to manually manage coroutine lifecycle

viewModelScope.launch {
    // This coroutine is cancelled automatically
    // when the ViewModel is destroyed
}

// ============================================
// 7. COMMON PATTERNS
// ============================================

// Pattern 1: Simple loading
fun load() {
    viewModelScope.launch {
        _state.value = UiState.Loading
        val result = repository.getData()
        _state.value = UiState.Success(result)
    }
}

// Pattern 2: With error handling
fun loadSafe() {
    viewModelScope.launch {
        _state.value = UiState.Loading
        try {
            val result = repository.getData()
            _state.value = UiState.Success(result)
        } catch (e: Exception) {
            _state.value = UiState.Error(e.message ?: "Unknown error")
        }
    }
}

// Pattern 3: Multiple operations
fun loadMultiple() {
    viewModelScope.launch {
        _state.value = UiState.Loading
        val users = repository.getUsers()
        val posts = repository.getPosts()
        _state.value = UiState.Success(users to posts)
    }
}

// Pattern 4: Conditional loading
fun loadIfNeeded() {
    if (_state.value is UiState.Idle) {
        load()
    }
}

// ============================================
// 8. COMPOSE STATE OBSERVATION
// ============================================

@Composable
fun ObserveMultipleStates(viewModel: MyViewModel) {
    val users by viewModel.users.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // UI automatically recomposes when any state changes
}

// ============================================
// 9. KEY DIFFERENCES
// ============================================

// StateFlow vs Flow:
// - StateFlow: Always has value, hot stream, conflates
// - Flow: Cold stream, no initial value, doesn't conflate

// MutableStateFlow vs StateFlow:
// - MutableStateFlow: Can emit new values (.value = x)
// - StateFlow: Read-only, for observing

// suspend fun vs Flow:
// - suspend: Single value (like a network call)
// - Flow: Multiple values over time (like streaming)

// ============================================
// 10. BEST PRACTICES
// ============================================

// ✅ DO: Use private MutableStateFlow, public StateFlow
private val _state = MutableStateFlow(...)
val state: StateFlow<...> = _state.asStateFlow()

// ✅ DO: Handle errors in ViewModel
try { ... } catch (e: Exception) { ... }

// ✅ DO: Use viewModelScope for coroutines
viewModelScope.launch { ... }

// ✅ DO: Use sealed classes for state
sealed class UiState { ... }

// ❌ DON'T: Expose MutableStateFlow to UI
val state: MutableStateFlow<...> // Bad!

// ❌ DON'T: Start coroutines in Composables
@Composable fun MyScreen() {
    CoroutineScope.launch { ... } // Bad!
}

// ❌ DON'T: Use GlobalScope
GlobalScope.launch { ... } // Bad! No lifecycle awareness

