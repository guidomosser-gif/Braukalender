package com.braukalender.app.ui.shopping

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.braukalender.app.BrauViewModel
import com.braukalender.app.data.BeerEntity
import com.braukalender.app.data.ShoppingCheckEntity
import java.util.Locale

data class ShoppingEntry(
    val key: String,
    val label: String,
    val total: Double,
    val unit: String,
    val checked: Boolean
)

fun buildShoppingList(
    beers: List<BeerEntity>,
    ingredients: List<com.braukalender.app.data.IngredientEntity>,
    checks: List<ShoppingCheckEntity>
): List<ShoppingEntry> {
    val beerNames = beers.associate { it.id to it.name.ifBlank { "Sud #${it.id}" } }
    val grouped = ingredients
        .filter { it.name.isNotBlank() }
        .groupBy { it.name.trim().lowercase(Locale.GERMAN) + "|" + it.unit.trim().lowercase(Locale.GERMAN) }
    val checkedMap = checks.associate { it.key to it.checked }
    return grouped.map { (key, items) ->
        val first = items.first()
        val sources = items.mapNotNull { beerNames[it.beerId] }.distinct()
        val label = buildString {
            append(first.name.trim())
            if (sources.isNotEmpty()) append("  (${sources.joinToString(", ")})")
        }
        ShoppingEntry(
            key = key,
            label = label,
            total = items.sumOf { it.quantity },
            unit = first.unit.trim(),
            checked = checkedMap[key] == true
        )
    }.sortedWith(compareBy({ it.checked }, { it.label.lowercase(Locale.GERMAN) }))
}

fun shoppingListText(entries: List<ShoppingEntry>): String = buildString {
    appendLine("Einkaufsliste – Braukalender")
    entries.forEach { entry ->
        val mark = if (entry.checked) "[x]" else "[ ]"
        appendLine("$mark ${entry.label}: ${String.format(Locale.GERMAN, "%.2f", entry.total)} ${entry.unit}")
    }
}

private fun shareShoppingList(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Einkaufsliste – Braukalender")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Einkaufsliste teilen"))
}

@Composable
fun ShoppingListScreen(viewModel: BrauViewModel) {
    val beers by viewModel.beers.collectAsStateWithLifecycle(initialValue = emptyList())
    val ingredients by viewModel.allIngredients.collectAsStateWithLifecycle(initialValue = emptyList())
    val checks by viewModel.shoppingChecks.collectAsStateWithLifecycle(initialValue = emptyList())
    val context = LocalContext.current

    val entries = buildShoppingList(beers, ingredients, checks)
    val openCount = entries.count { !it.checked }

    Scaffold(
        floatingActionButton = {
            if (entries.isNotEmpty()) {
                FloatingActionButton(onClick = { shareShoppingList(context, shoppingListText(entries)) }) {
                    Icon(Icons.Filled.Share, contentDescription = "Einkaufsliste teilen")
                }
            }
        }
    ) { padding ->
        if (entries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Die Einkaufsliste ist leer. Lege zuerst Rezepte mit Zutaten bei deinen Suden an.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    Text(
                        text = "$openCount offen von ${entries.size} Artikeln",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                items(entries, key = { it.key }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = entry.checked,
                            onCheckedChange = { viewModel.setShoppingChecked(entry.key, it) }
                        )
                        Column {
                            Text(text = entry.label, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "${String.format(Locale.GERMAN, "%.2f", entry.total)} ${entry.unit}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}
