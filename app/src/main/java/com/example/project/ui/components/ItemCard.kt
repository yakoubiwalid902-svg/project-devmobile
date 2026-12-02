package com.example.project.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.project.data.model.AssistantItem
import com.example.project.data.model.ItemPriority
import com.example.project.data.model.ItemType
import com.example.project.ui.theme.StatusGreen
import com.example.project.ui.theme.StatusPurple
import java.util.Locale

@Composable
fun ItemCard(
    item: AssistantItem,
    onToggleStatus: (AssistantItem) -> Unit,
    onEdit: (AssistantItem) -> Unit,
    onDelete: (AssistantItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = item.status.equals("completed", ignoreCase = true)
    val itemType = item.getItemType()
    val priority = item.getItemPriority()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onEdit(item) },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status Check Toggle Button
            IconButton(onClick = { onToggleStatus(item) }) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (isCompleted) "Marquer comme non terminé" else "Marquer comme terminé",
                    tint = if (isCompleted) StatusGreen else MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Details
            Column(modifier = Modifier.weight(1.0f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Category Badge
                    SuggestionChip(
                        onClick = { },
                        label = {
                            Text(
                                text = itemType.labelFr,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = getCategoryColor(itemType).copy(alpha = 0.15f),
                            labelColor = getCategoryColor(itemType)
                        ),
                        border = null
                    )

                    // Priority Badge
                    SuggestionChip(
                        onClick = { },
                        label = {
                            Text(
                                text = priority.labelFr,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = getPriorityColor(priority).copy(alpha = 0.15f),
                            labelColor = getPriorityColor(priority)
                        ),
                        border = null
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val descriptionText = item.description
                if (!descriptionText.isNullOrBlank()) {
                    Text(
                        text = descriptionText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val dateText = item.dueDate
                    if (!dateText.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (item.amount != null && item.amount > 0) {
                        Text(
                            text = String.format(Locale.FRANCE, "%.2f DT", item.amount),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Edit & Delete Action Buttons
            Column {
                IconButton(onClick = { onEdit(item) }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Modifier",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { onDelete(item) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Supprimer",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun getCategoryColor(type: ItemType): Color {
    return when (type) {
        ItemType.TASK -> MaterialTheme.colorScheme.primary
        ItemType.APPOINTMENT -> StatusPurple
        ItemType.BILL -> MaterialTheme.colorScheme.error
        ItemType.MEDICINE -> StatusGreen
        ItemType.DEBT -> MaterialTheme.colorScheme.secondary
        ItemType.GOAL -> Color(0xFF2563EB)
        ItemType.ALL -> MaterialTheme.colorScheme.primary
    }
}

@Composable
fun getPriorityColor(priority: ItemPriority): Color {
    return when (priority) {
        ItemPriority.LOW -> StatusGreen
        ItemPriority.MEDIUM -> MaterialTheme.colorScheme.secondary
        ItemPriority.HIGH -> MaterialTheme.colorScheme.error
    }
}
