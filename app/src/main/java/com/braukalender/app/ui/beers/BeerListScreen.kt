package com.braukalender.app.ui.beers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.braukalender.app.BrauViewModel
import com.braukalender.app.model.BrewCalc
import com.braukalender.app.ui.formatDate
import java.time.LocalDate

@Composable
fun BeerListScreen(
    viewModel: BrauViewModel,
    onBeerClick: (Long) -> Unit,
    onAddBeer: () -> Unit
) {
    val beers by viewModel.beers.collectAsStateWithLifecycle(initialValue = emptyList())
    val today = LocalDate.now()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddBeer) {
                Icon(Icons.Filled.Add, contentDescription = "Sud hinzufügen")
            }
        }
    ) { padding ->
        if (beers.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Noch keine Sude vorhanden. Tippe auf +, um dein erstes Bier anzulegen.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(beers, key = { it.id }) { beer ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBeerClick(beer.id) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = beer.name.ifBlank { "Sud #${beer.id}" },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Brautag: ${formatDate(BrewCalc.brewDate(beer))}   ·   Phase: ${BrewCalc.phaseAt(beer, today)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Trinkbereit: ${formatDate(BrewCalc.trinkbereitTag(beer))} (${BrewCalc.gesamtTage(beer)} Tage gesamt)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}
