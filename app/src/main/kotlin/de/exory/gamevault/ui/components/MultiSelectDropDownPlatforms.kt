package de.exory.gamevault.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import de.exory.gamevault.data.model.Genre
import de.exory.gamevault.data.model.Platform

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiSelectDropDownPlatforms(
    label: String,
    items: List<Platform>,
    selectedItems: Set<Platform>,
    onSelectionChanged: (Set<Platform>) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedText = if (selectedItems.isEmpty()) "" else selectedItems.joinToString { it.name }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, color = Color.White) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize()
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = item in selectedItems,
                                onCheckedChange = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(item.name)
                        }
                    },
                    onClick = {
                        val newSelection = selectedItems.toMutableSet()
                        if (item in newSelection) {
                            newSelection.remove(item)
                        } else {
                            newSelection.add(item)
                        }
                        onSelectionChanged(newSelection)
                    }
                )
            }
        }
    }
}