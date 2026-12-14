package com.braukalender.app.ui.beers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.braukalender.app.BrauViewModel
import com.braukalender.app.data.BeerEntity
import com.braukalender.app.model.BrewCalc
import com.braukalender.app.ui.formatDate
import com.braukalender.app.ui.formatDouble
import com.braukalender.app.ui.formatPercent
import com.braukalender.app.ui.parseDoubleOrNull
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeerDetailScreen(
    viewModel: BrauViewModel,
    beerIdArg: String?,
    onNavigateBack: () -> Unit,
    onBeerCreated: (Long) -> Unit,
    onOpenRecipe: (Long) -> Unit
) {
    var beer by remember { mutableStateOf<BeerEntity?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(beerIdArg) {
        if (beerIdArg == "new") {
            viewModel.addBeer { id -> onBeerCreated(id) }
        }
    }

    if (beerIdArg != "new") {
        val id = beerIdArg?.toLongOrNull()
        if (id != null) {
            val loaded by viewModel.observeBeer(id).collectAsStateWithLifecycle(initialValue = null)
            LaunchedEffect(loaded?.id) {
                if (loaded != null && beer?.id != loaded.id) beer = loaded
            }
        }
    }

    val current = beer
    if (current == null) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Sud") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                        }
                    }
                )
            }
        ) { padding -> Spacer(Modifier.padding(padding)) }
        return
    }

    val brewDate = BrewCalc.brewDate(current)
    val abfuell = BrewCalc.abfuellTag(current)
    val kuehl = BrewCalc.kuehlschrankTag(current)
    val trink = BrewCalc.trinkbereitTag(current)
    val sg = if (current.currentBrix != null && current.originalGravityBrix > 0) {
        BrewCalc.spezDichte(current.originalGravityBrix, current.currentBrix!!)
    } else null
    val plato = sg?.let { BrewCalc.restextraktPlato(it) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(current.name.ifBlank { "Sud bearbeiten" }) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                actions = {
                    IconButton(onClick = { onOpenRecipe(current.id) }) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = "Rezept verwalten")
                    }
                    IconButton(onClick = { viewModel.deleteBeer(current); onNavigateBack() }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Löschen")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("1. Eingabe", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = current.name,
                onValueChange = { beer = current.copy(name = it) },
                label = { Text("Biername") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formatDate(brewDate),
                onValueChange = {},
                readOnly = true,
                label = { Text("Brautag") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
            )

            NumberField("Hauptgärung (Wochen)", current.mainFermentationWeeks) {
                beer = current.copy(mainFermentationWeeks = it ?: 0.0)
            }
            NumberField("Korrektur Gärung (Tage)", current.correctionDays) {
                beer = current.copy(correctionDays = it ?: 0.0)
            }
            NumberField("Reifung Zimmer (Wochen)", current.roomMaturationWeeks) {
                beer = current.copy(roomMaturationWeeks = it ?: 0.0)
            }
            NumberField("Reifung Kühlschrank (Wochen)", current.fridgeMaturationWeeks) {
                beer = current.copy(fridgeMaturationWeeks = it ?: 0.0)
            }
            NumberField("Stammwürze (°Brix)", current.originalGravityBrix) {
                beer = current.copy(originalGravityBrix = it ?: 0.0)
            }
            NumberField("Ziel-Brix Abfüllen (°Brix)", current.targetBrix) {
                beer = current.copy(targetBrix = it ?: 0.0)
            }
            NumberField("Aktuell-Brix (°Brix)", current.currentBrix) {
                beer = current.copy(currentBrix = it)
            }

            Text(
                text = "Abfüll-Status: ${BrewCalc.abfuellStatus(current.currentBrix, current.targetBrix)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            Text("2. Meilensteine & Termine", style = MaterialTheme.typography.titleMedium)
            MilestoneCard(current, brewDate, abfuell, kuehl, trink)

            Text("3. Brix & Alkohol", style = MaterialTheme.typography.titleMedium)
            Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Spez. Dichte: ${sg?.let { String.format(Locale.GERMAN, "%.4f g/cm³", it) } ?: "–"}")
                    Text("Restextrakt scheinb.: ${plato?.let { String.format(Locale.GERMAN, "%.1f °Plato", it) } ?: "–"}")
                    if (plato != null && current.originalGravityBrix > 0) {
                        Text("Vergärungsgrad: ${formatPercent(BrewCalc.vergaerungsgrad(current.originalGravityBrix, plato))}")
                        Text("Alkoholgehalt: ${String.format(Locale.GERMAN, "%.1f %% vol.", BrewCalc.alkoholVol(current.originalGravityBrix, plato))}")
                    }
                    Text("3-Tage-Check vor Abfüllen:", style = MaterialTheme.typography.bodyMedium)
                    NumberField("Tag -3 (°Brix)", current.check1Brix) { beer = current.copy(check1Brix = it) }
                    NumberField("Tag -2 (°Brix)", current.check2Brix) { beer = current.copy(check2Brix = it) }
                    NumberField("Abfülltag (°Brix)", current.check3Brix) { beer = current.copy(check3Brix = it) }
                    Text(
                        text = BrewCalc.stabilitaetsCheck(current.check1Brix, current.check2Brix, current.check3Brix),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Text("4. Bemerkungen (z. B. Geschmack)", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = current.notes,
                onValueChange = { beer = current.copy(notes = it) },
                label = { Text("Bemerkungen") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                maxLines = 6
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(onClick = { viewModel.updateBeer(current) }) {
                    Text("Speichern")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = brewDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        beer = current.copy(brewDateEpochDay = date.toEpochDay())
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Abbrechen") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun MilestoneCard(
    beer: BeerEntity,
    brewDate: LocalDate,
    abfuell: LocalDate,
    kuehl: LocalDate,
    trink: LocalDate
) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MilestoneRow("1. Brautag", formatDate(brewDate))
            MilestoneRow("2. Ende Hauptgärung", formatDate(abfuell))
            MilestoneRow("★ ABFÜLLTAG", formatDate(abfuell))
            MilestoneRow("★ KÜHLSCHRANK", formatDate(kuehl))
            MilestoneRow("★ TRINKBEREIT", formatDate(trink))
            MilestoneRow("Gesamtdauer", "${BrewCalc.gesamtTage(beer)} Tage")
        }
    }
}

@Composable
private fun MilestoneRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun NumberField(
    label: String,
    value: Double?,
    onChange: (Double?) -> Unit
) {
    var text by remember(value) { mutableStateOf(formatDouble(value)) }
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            onChange(parseDoubleOrNull(it))
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
