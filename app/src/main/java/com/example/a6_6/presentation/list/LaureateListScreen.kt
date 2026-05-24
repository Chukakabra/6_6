package com.example.a6_6.presentation.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.a6_6.domain.entity.Laureate
import com.example.a6_6.presentation.NobelViewModel

@Composable
fun LaureateListScreen(
    navController: NavController,
    viewModel: NobelViewModel
) {
    val state by viewModel.state.collectAsState()

    var selectedYear by remember { mutableStateOf("1901") }
    var selectedCategory by remember { mutableStateOf("physics") }
    var showYearDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    val categories = listOf(
        "physics" to "Physics",
        "chemistry" to "Chemistry",
        "literature" to "Literature",
        "peace" to "Peace",
        "medicine" to "Medicine",
        "economics" to "Economics"
    )

    val years = (2024 downTo 1901).map { it.toString() }

    Column(modifier = Modifier.fillMaxSize()) {
        // Filters
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showYearDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(selectedYear)
                }

                OutlinedButton(
                    onClick = { showCategoryDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(categories.find { it.first == selectedCategory }?.second ?: selectedCategory)
                }
            }
        }

        // Content
        when (state) {
            is LaureateListState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is LaureateListState.Empty -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No laureates found for $selectedYear $selectedCategory")
                }
            }
            is LaureateListState.Success -> {
                val laureates = (state as LaureateListState.Success).laureates
                LazyColumn(
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(laureates) { laureate ->
                        LaureateCard(laureate) {
                            navController.navigate("detail/${laureate.id}")
                        }
                    }
                }
            }
            is LaureateListState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error: ${(state as LaureateListState.Error).message}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadLaureates() }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }

    if (showYearDialog) {
        AlertDialog(
            onDismissRequest = { showYearDialog = false },
            title = { Text("Select Year") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    years.forEach { year ->
                        TextButton(
                            onClick = {
                                selectedYear = year
                                showYearDialog = false
                                viewModel.loadLaureates(year, selectedCategory)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(year, modifier = Modifier.fillMaxWidth())
                        }
                        Divider()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showYearDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Select Category") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    categories.forEach { (apiName, displayName) ->
                        TextButton(
                            onClick = {
                                selectedCategory = apiName
                                showCategoryDialog = false
                                viewModel.loadLaureates(selectedYear, apiName)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(displayName, modifier = Modifier.fillMaxWidth())
                        }
                        Divider()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun LaureateCard(laureate: Laureate, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = laureate.fullName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${laureate.year} - ${laureate.categoryFullName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = laureate.motivation,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}