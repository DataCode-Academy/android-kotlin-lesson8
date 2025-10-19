package com.example.androidkotlinlesson8.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidkotlinlesson8.data.UiState
import com.example.androidkotlinlesson8.data.User
import com.example.androidkotlinlesson8.viewmodel.UserViewModel

@Composable
fun UserScreen(
    modifier: Modifier = Modifier,
    viewModel: UserViewModel = viewModel()
) {
    // Collect StateFlow as State in Compose
    val usersState by viewModel.usersState.collectAsState()
    val selectedUserState by viewModel.selectedUserState.collectAsState()
    val streamingUsers by viewModel.streamingUsers.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "MVVM + Coroutines + Flow",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Tab selector
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Load All") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Stream") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Load By ID") }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("Search") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Content based on selected tab
        when (selectedTab) {
            0 -> LoadAllUsersTab(usersState, viewModel)
            1 -> StreamUsersTab(streamingUsers, viewModel)
            2 -> LoadByIdTab(selectedUserState, viewModel)
            3 -> SearchTab(searchQuery, searchResults, viewModel) { searchQuery = it }
        }
    }
}

@Composable
fun LoadAllUsersTab(
    usersState: UiState<List<User>>,
    viewModel: UserViewModel
) {
    Column {
        Button(
            onClick = { viewModel.loadUsers() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Load All Users")
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (usersState) {
            is UiState.Idle -> {
                Text("Press button to load users", color = Color.Gray)
            }
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Success -> {
                UserList(users = usersState.data)
            }
            is UiState.Error -> {
                Text(
                    text = "Error: ${usersState.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun StreamUsersTab(
    streamingUsers: List<User>,
    viewModel: UserViewModel
) {
    Column {
        Button(
            onClick = { viewModel.streamUsers() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Stream Users (Flow)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (streamingUsers.isEmpty()) {
            Text("Press button to stream users one by one", color = Color.Gray)
        } else {
            Text(
                text = "Streaming... (${streamingUsers.size} loaded)",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            UserList(users = streamingUsers)
        }
    }
}

@Composable
fun LoadByIdTab(
    selectedUserState: UiState<User>,
    viewModel: UserViewModel
) {
    Column {
        Text("Select a user ID to load:", fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            for (id in 1..5) {
                Button(
                    onClick = { viewModel.loadUserById(id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("$id")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedUserState) {
            is UiState.Idle -> {
                Text("Select a user ID above", color = Color.Gray)
            }
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Success -> {
                UserCard(user = selectedUserState.data)
            }
            is UiState.Error -> {
                Text(
                    text = "Error: ${selectedUserState.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun SearchTab(
    searchQuery: String,
    searchResults: UiState<List<User>>,
    viewModel: UserViewModel,
    onQueryChange: (String) -> Unit
) {
    Column {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            label = { Text("Search users") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.searchUsers(searchQuery) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Search")
            }
            Button(
                onClick = {
                    onQueryChange("")
                    viewModel.clearSearch()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Clear")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (searchResults) {
            is UiState.Idle -> {
                Text("Enter a search query and press Search", color = Color.Gray)
            }
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Success -> {
                if (searchResults.data.isEmpty()) {
                    Text("No results found", color = Color.Gray)
                } else {
                    Text("Found ${searchResults.data.size} result(s):", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    UserList(users = searchResults.data)
                }
            }
            is UiState.Error -> {
                Text(
                    text = "Error: ${searchResults.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun UserList(users: List<User>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(users) { user ->
            UserCard(user = user)
        }
    }
}

@Composable
fun UserCard(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = user.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = user.email,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Age: ${user.age}",
                fontSize = 14.sp
            )
        }
    }
}
