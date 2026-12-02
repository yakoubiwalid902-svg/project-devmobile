package com.example.project.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.project.data.model.ItemType
import com.example.project.data.model.User

@Composable
fun AppDrawerContent(
    currentRoute: String,
    currentUser: User?,
    onNavigateToCategory: (ItemType) -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // User Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser?.username?.take(1)?.uppercase() ?: "A",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            text = currentUser?.firstName ?: currentUser?.username ?: "Assistant Personnel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = currentUser?.email ?: "assistant@mobile.app",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Navigation",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
            )

            // Category Items
            ItemType.entries.forEach { itemType ->
                val isSelected = (itemType == ItemType.ALL && currentRoute == "dashboard") ||
                        (currentRoute == "items/${itemType.routeKey}")

                NavigationDrawerItem(
                    label = { Text(itemType.labelFr, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    icon = { Icon(getIconForItemType(itemType), contentDescription = itemType.labelFr) },
                    selected = isSelected,
                    onClick = {
                        onCloseDrawer()
                        onNavigateToCategory(itemType)
                    },
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1.0f))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            // Settings & Logout
            NavigationDrawerItem(
                label = { Text("Paramètres") },
                icon = { Icon(Icons.Default.Settings, contentDescription = "Paramètres") },
                selected = currentRoute == "settings",
                onClick = {
                    onCloseDrawer()
                    onNavigateToSettings()
                }
            )

            NavigationDrawerItem(
                label = { Text("Déconnexion", color = MaterialTheme.colorScheme.error) },
                icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Déconnexion", tint = MaterialTheme.colorScheme.error) },
                selected = false,
                onClick = {
                    onCloseDrawer()
                    onLogout()
                }
            )
        }
    }
}

fun getIconForItemType(type: ItemType): ImageVector {
    return when (type) {
        ItemType.ALL -> Icons.Default.Dashboard
        ItemType.TASK -> Icons.Default.CheckCircle
        ItemType.APPOINTMENT -> Icons.Default.CalendarToday
        ItemType.BILL -> Icons.AutoMirrored.Filled.ReceiptLong
        ItemType.MEDICINE -> Icons.Default.Medication
        ItemType.DEBT -> Icons.Default.AccountBalanceWallet
        ItemType.GOAL -> Icons.Default.Flag
    }
}
