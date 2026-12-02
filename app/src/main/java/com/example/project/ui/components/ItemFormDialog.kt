package com.example.project.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.project.data.model.AssistantItem
import com.example.project.data.model.AssistantItemRequest
import com.example.project.data.model.ItemPriority
import com.example.project.data.model.ItemType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemFormDialog(
    itemToEdit: AssistantItem? = null,
    initialCategory: ItemType = ItemType.TASK,
    onDismiss: () -> Unit,
    onSubmit: (AssistantItemRequest) -> Unit
) {
    var title by remember { mutableStateOf(itemToEdit?.title ?: "") }
    var description by remember { mutableStateOf(itemToEdit?.description ?: "") }
    var selectedType by remember {
        mutableStateOf(
            itemToEdit?.getItemType() ?: if (initialCategory == ItemType.ALL) ItemType.TASK else initialCategory
        )
    }
    var selectedPriority by remember { mutableStateOf(itemToEdit?.getItemPriority() ?: ItemPriority.MEDIUM) }
    var dueDate by remember {
        mutableStateOf(
            itemToEdit?.dueDate ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
    }
    var amountStr by remember { mutableStateOf(itemToEdit?.amount?.toString() ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var typeDropdownExpanded by remember { mutableStateOf(false) }
    var priorityDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (itemToEdit == null) "Ajouter un élément" else "Modifier l'élément",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val err = errorMessage
                if (err != null) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Titre
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = null
                    },
                    label = { Text("Titre *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Type / Catégorie Dropdown
                ExposedDropdownMenuBox(
                    expanded = typeDropdownExpanded,
                    onExpandedChange = { typeDropdownExpanded = !typeDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedType.labelFr,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Catégorie") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = typeDropdownExpanded,
                        onDismissRequest = { typeDropdownExpanded = false }
                    ) {
                        ItemType.entries.filter { it != ItemType.ALL }.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.labelFr) },
                                onClick = {
                                    selectedType = category
                                    typeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Priorité Dropdown
                ExposedDropdownMenuBox(
                    expanded = priorityDropdownExpanded,
                    onExpandedChange = { priorityDropdownExpanded = !priorityDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedPriority.labelFr,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Priorité") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = priorityDropdownExpanded,
                        onDismissRequest = { priorityDropdownExpanded = false }
                    ) {
                        ItemPriority.entries.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.labelFr) },
                                onClick = {
                                    selectedPriority = p
                                    priorityDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Date d'échéance (YYYY-MM-DD)
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Date d'échéance (AAAA-MM-JJ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Montant (DT) (Optionnel pour factures / dettes)
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Montant (DT) (Optionnel)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        errorMessage = "Le titre est obligatoire."
                    } else {
                        val parsedAmount = amountStr.toDoubleOrNull()
                        val req = AssistantItemRequest(
                            title = title.trim(),
                            description = if (description.isBlank()) null else description.trim(),
                            type = selectedType.routeKey,
                            priority = selectedPriority.name.lowercase(Locale.getDefault()),
                            status = itemToEdit?.status ?: "pending",
                            dueDate = if (dueDate.isBlank()) null else dueDate.trim(),
                            amount = parsedAmount
                        )
                        onSubmit(req)
                    }
                }
            ) {
                Text(if (itemToEdit == null) "Ajouter" else "Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
