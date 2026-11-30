package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.PetType
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.ui.pets.PetIllustration
import com.baptistemace.quitsmoking.ui.pets.PetImages
import com.baptistemace.quitsmoking.ui.theme.Nature
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRANCE)

/** Résultat de la validation du formulaire : un profil valide ou un message d'erreur. */
private fun buildProfile(
    cigsPerDay: String,
    packPrice: String,
    cigsPerPack: String,
    quitMillis: Long,
    pet: PetType,
    petName: String,
): Pair<Profile?, String?> {
    val perDay = cigsPerDay.trim().toIntOrNull()
    val price = packPrice.trim().replace(',', '.').toDoubleOrNull()
    val perPack = cigsPerPack.trim().toIntOrNull()
    val error = when {
        perDay == null || perDay !in 1..200 -> "Indique un nombre de cigarettes par jour (1 à 200)."
        price == null || price <= 0.0 || price > 1000.0 -> "Indique le prix d'un paquet en euros."
        perPack == null || perPack !in 1..100 -> "Indique le nombre de cigarettes par paquet (1 à 100)."
        quitMillis > System.currentTimeMillis() + 60_000 -> "La date d'arrêt ne peut pas être dans le futur."
        petName.isBlank() -> "Donne un nom à ton compagnon."
        else -> null
    }
    if (error != null) return null to error
    return Profile(perDay!!, price!!, perPack!!, quitMillis, pet, petName.trim()) to null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileForm(initial: Profile?, submitLabel: String, onSubmit: (Profile) -> Unit) {
    val zone = ZoneId.systemDefault()
    val initialDateTime = Instant.ofEpochMilli(initial?.quitEpochMillis ?: System.currentTimeMillis())
        .atZone(zone).toLocalDateTime()

    var cigsPerDay by rememberSaveable { mutableStateOf(initial?.cigarettesPerDay?.toString() ?: "") }
    var packPrice by rememberSaveable {
        mutableStateOf(initial?.packPrice?.let { "%.2f".format(Locale.FRANCE, it) } ?: "")
    }
    var cigsPerPack by rememberSaveable { mutableStateOf(initial?.cigarettesPerPack?.toString() ?: "20") }
    var dateEpochDay by rememberSaveable { mutableStateOf(initialDateTime.toLocalDate().toEpochDay()) }
    var minuteOfDay by rememberSaveable { mutableStateOf(initialDateTime.hour * 60 + initialDateTime.minute) }
    var pet by rememberSaveable { mutableStateOf(initial?.pet ?: PetType.CAT) }
    var petName by rememberSaveable { mutableStateOf(initial?.petName ?: "") }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    val date = LocalDate.ofEpochDay(dateEpochDay)
    val time = LocalTime.of(minuteOfDay / 60, minuteOfDay % 60)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Ta consommation")
        OutlinedTextField(
            value = cigsPerDay,
            onValueChange = { cigsPerDay = it.filter(Char::isDigit).take(3) },
            label = { Text("Cigarettes fumées par jour") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = packPrice,
                onValueChange = { v -> packPrice = v.filter { it.isDigit() || it == ',' || it == '.' }.take(7) },
                label = { Text("Prix du paquet (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = cigsPerPack,
                onValueChange = { cigsPerPack = it.filter(Char::isDigit).take(3) },
                label = { Text("Cig. / paquet") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        SectionTitle("Date d'arrêt")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { showDate = true }, modifier = Modifier.weight(1f)) {
                Text(date.format(DateFormat))
            }
            OutlinedButton(onClick = { showTime = true }, modifier = Modifier.weight(1f)) {
                Text("%02dh%02d".format(time.hour, time.minute))
            }
        }

        SectionTitle("Choisis ton compagnon")
        PetType.entries.chunked(3).forEach { rowPets ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowPets.forEach { p ->
                    PetChoice(p, selected = p == pet, onClick = { pet = p }, modifier = Modifier.weight(1f))
                }
            }
        }
        OutlinedTextField(
            value = petName,
            onValueChange = { petName = it.take(20) },
            label = { Text("Son nom") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = {
                val quitMillis = LocalDateTime.of(date, time).atZone(zone).toInstant().toEpochMilli()
                val (profile, message) = buildProfile(cigsPerDay, packPrice, cigsPerPack, quitMillis, pet, petName)
                error = message
                if (profile != null) onSubmit(profile)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) { Text(submitLabel, fontWeight = FontWeight.Bold) }
    }

    if (showDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        dateEpochDay = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Annuler") } },
        ) { DatePicker(state = state) }
    }

    if (showTime) {
        val state = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            title = { Text("Heure d'arrêt") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    minuteOfDay = state.hour * 60 + state.minute
                    showTime = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Annuler") } },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Nature.GreenDark,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun PetChoice(pet: PetType, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .clip(shape)
            .border(if (selected) 3.dp else 1.dp, if (selected) Nature.Green else Color(0xFFC8E6C9), shape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PetIllustration(pet, if (PetImages.has(pet)) PetStage.S03 else PetStage.S06, Modifier.fillMaxWidth(), grow = false)
        Text(
            pet.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Nature.Green else Nature.Text,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
