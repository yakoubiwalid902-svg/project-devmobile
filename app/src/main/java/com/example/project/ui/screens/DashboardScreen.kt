package com.example.project.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.project.data.model.AssistantItem
import com.example.project.data.model.ItemType
import com.example.project.data.model.User
import com.example.project.ui.common.UiState
import com.example.project.ui.components.ItemCard
import com.example.project.ui.components.ItemFormDialog
import com.example.project.ui.components.StatCard
import com.example.project.ui.components.getCategoryColor
import com.example.project.ui.theme.StatusGreen
import com.example.project.ui.viewmodel.DashboardStats
import com.example.project.ui.viewmodel.DashboardViewModel
import com.example.project.ui.viewmodel.ItemsViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    itemsViewModel: ItemsViewModel,
    currentUser: User?,
    onNavigateToCategory: (ItemType) -> Unit,
    onEditItem: (AssistantItem) -> Unit,
) {
    val uiState by dashboardViewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<AssistantItem?>(null) }

    val dateFormatted = remember {
        SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRANCE).format(Date())
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.FRANCE) else it.toString() }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Ajouter") },
                text = { Text("Ajouter") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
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
                            Button(onClick = { dashboardViewModel.loadDashboardData() }) {
                                Text("Réessayer")
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    val (totalCount, pendingCount, completedCount, todayItems, typeDistribution) = (uiState as UiState.Success<DashboardStats>).data

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header Welcome Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = MaterialTheme.shapes.large
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Bienvenue, ${currentUser?.firstName ?: currentUser?.username ?: "Ami"} 👋",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = dateFormatted,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }

                        // Summary Statistics Widgets Grid
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatCard(
                                    title = "Total",
                                    value = totalCount.toString(),
                                    icon = Icons.AutoMirrored.Filled.ListAlt,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    iconColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1.0f)
                                )
                                StatCard(
                                    title = "En attente",
                                    value = pendingCount.toString(),
                                    icon = Icons.Default.PendingActions,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    iconColor = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1.0f)
                                )
                                StatCard(
                                    title = "Terminés",
                                    value = completedCount.toString(),
                                    icon = Icons.Default.CheckCircle,
                                    containerColor = Color(0xFFD1FAE5),
                                    iconColor = StatusGreen,
                                    modifier = Modifier.weight(1.0f)
                                )
                            }
                        }

                        // Completion Progress Bar Widget
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
                                    val percentInt = (progressFraction * 100).toInt()

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Taux d'accomplissement global",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "$percentInt%",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    LinearProgressIndicator(
                                        progress = { progressFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                        }

                        // Category Distribution Meter Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Répartition par catégorie",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    typeDistribution.forEach { (type, count) ->
                                        Surface(
                                            onClick = { onNavigateToCategory(type) },
                                            modifier = Modifier.fillMaxWidth(),
                                            color = Color.Transparent
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Surface(
                                                        modifier = Modifier.size(12.dp),
                                                        shape = MaterialTheme.shapes.extraSmall,
                                                        color = getCategoryColor(type)
                                                    ) {}
                                                    Text(
                                                        text = type.labelFr,
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                }
                                                Badge(
                                                    containerColor = getCategoryColor(type).copy(alpha = 0.2f),
                                                    contentColor = getCategoryColor(type)
                                                ) {
                                                    Text(
                                                        text = count.toString(),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Today's Agenda Section
                        item {
                            Text(
                                text = "Agenda d'aujourd'hui",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        if (todayItems.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Box(
                                        modifier = Modifier.padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Aucune tâche urgente pour aujourd'hui ! 🎉",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(todayItems, key = { it.id }) { item ->
                                ItemCard(
                                    item = item,
                                    onToggleStatus = { dashboardViewModel.toggleItemStatus(it) },
                                    onEdit = { onEditItem(it) },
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

    // Add Item Dialog
    if (showAddDialog) {
        ItemFormDialog(
            initialCategory = ItemType.TASK,
            onDismiss = { showAddDialog = false }
        ) { request ->
            showAddDialog = false
            itemsViewModel.createItem(request) {
                dashboardViewModel.loadDashboardData()
            }
        }
    }

    // Delete Confirmation Dialog
    val toDelete = itemToDelete
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Confirmer la suppression") },
            text = { Text("Voulez-vous vraiment supprimer '${toDelete.title}' ?") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = toDelete.id
                        itemToDelete = null
                        itemsViewModel.deleteItem(id)
                        dashboardViewModel.loadDashboardData()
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
