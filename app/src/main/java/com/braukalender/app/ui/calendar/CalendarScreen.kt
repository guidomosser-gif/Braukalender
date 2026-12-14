package com.braukalender.app.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.braukalender.app.ui.formatWeekday
import java.time.LocalDate

data class MilestoneUi(
    val date: LocalDate,
    val beerName: String,
    val label: String
)

@Composable
fun CalendarScreen(viewModel: BrauViewModel) {
    val beers by viewModel.beers.collectAsStateWithLifecycle(initialValue = emptyList())
    val today = LocalDate.now()

    val milestones = beers.flatMap { beer ->
        val name = beer.name.ifBlank { "Sud #${beer.id}" }
        listOf(
            MilestoneUi(BrewCalc.brewDate(beer), name, "Brautag"),
            MilestoneUi(BrewCalc.abfuellTag(beer), name, "★ Abfülltag"),
            MilestoneUi(BrewCalc.kuehlschrankTag(beer), name, "★ Kühlschrank"),
            MilestoneUi(BrewCalc.trinkbereitTag(beer), name, "★ Trinkbereit")
        )
    }.sortedWith(compareBy({ it.date }, { it.beerName }))

    Scaffold { padding ->
        if (milestones.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Keine Termine. Lege einen Sud mit Brautag an, um Meilensteine zu sehen.",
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
                items(milestones, key = { "${it.beerName}-${it.label}-${it.date}" }) { m ->
                    val isPast = m.date.isBefore(today)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (m.date.isEqual(today)) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (m.date.isEqual(today)) 4.dp else 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "${formatWeekday(m.date)}, ${formatDate(m.date)}${if (isPast) " (vergangen)" else ""} ${if (m.date.isEqual(today)) "· HEUTE" else ""}".trim(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(text = m.label, style = MaterialTheme.typography.titleMedium)
                            Text(text = m.beerName, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
