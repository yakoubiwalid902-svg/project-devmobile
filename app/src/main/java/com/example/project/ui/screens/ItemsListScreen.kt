package com.example.project.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.project.data.model.AssistantItem
import com.example.project.data.model.ItemType
import com.example.project.ui.common.UiState
import com.example.project.ui.components.ItemCard
import com.example.project.ui.components.ItemFormDialog
import com.example.project.ui.viewmodel.ItemsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemsListScreen(
    categoryType: ItemType,
    itemsViewModel: ItemsViewModel,
    onEditItem: (AssistantItem) -> Unit
) {
    val uiState by itemsViewModel.uiState.collectAsState()
    val searchQuery by itemsViewModel.searchQuery.collectAsState()
    val statusFilter by itemsViewModel.statusFilter.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<AssistantItem?>(null) }
    var itemToDelete by remember { mutableStateOf<AssistantItem?>(null) }

    LaunchedEffect(categoryType) {
        itemsViewModel.setCategoryType(categoryType)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title Header
            Text(
                text = if (categoryType == ItemType.ALL) "Tous les éléments" else categoryType.labelFr,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { itemsViewModel.setSearchQuery(it) },
                placeholder = { Text("Rechercher dans ${categoryType.labelFr.lowercase()}...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Rechercher") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { itemsViewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Effacer")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Status Filter Tab Segment
            PrimaryTabRow(
                selectedTabIndex = when (statusFilter) {
                    "pending" -> 1
                    "completed" -> 2
                    else -> 0
                }
            ) {
                Tab(
                    selected = statusFilter == "all",
                    onClick = { itemsViewModel.setStatusFilter("all") },
                    text = { Text("Tous") }
                )
                Tab(
                    selected = statusFilter == "pending",
                    onClick = { itemsViewModel.setStatusFilter("pending") },
                    text = { Text("En attente") }
                )
                Tab(
                    selected = statusFilter == "completed",
                    onClick = { itemsViewModel.setStatusFilter("completed") },
                    text = { Text("Terminés") }
                )
            }

            // Main List View
            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> {
                        val err = (uiState as UiState.Error).message
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = err, color = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(onClick = { itemsViewModel.loadItems() }) {
                                    Text("Réessayer")
                                }
                            }
                        }
                    }
                    is UiState.Success -> {
                        val itemsList = (uiState as UiState.Success<List<AssistantItem>>).data

                        if (itemsList.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Aucun élément trouvé",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Appuyez sur '+' pour en ajouter un nouveau.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(itemsList, key = { it.id }) { item ->
                                    ItemCard(
                                        item = item,
                                        onToggleStatus = { itemsViewModel.toggleItemStatus(it) },
                                        onEdit = {
                                            itemToEdit = it
                                            onEditItem(it)
                                        },
                                        onDelete = { itemToDelete = it }
                                    )
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }

    // Add Item Dialog
    if (showAddDialog) {
        ItemFormDialog(
            initialCategory = categoryType,
            onDismiss = { showAddDialog = false },
            onSubmit = { request ->
                showAddDialog = false
                itemsViewModel.createItem(request) {}
            }
        )
    }

    // Edit Item Dialog
    val editing = itemToEdit
    if (editing != null) {
        ItemFormDialog(
            itemToEdit = editing,
            initialCategory = categoryType,
            onDismiss = { itemToEdit = null },
            onSubmit = { request ->
                val id = editing.id
                itemToEdit = null
                itemsViewModel.updateItem(id, request) {}
            }
        )
    }

    // Delete Confirmation Dialog
    val deleting = itemToDelete
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Confirmer la suppression") },
            text = { Text("Voulez-vous supprimer '${deleting.title}' ?") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = deleting.id
                        itemToDelete = null
                        itemsViewModel.deleteItem(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}
