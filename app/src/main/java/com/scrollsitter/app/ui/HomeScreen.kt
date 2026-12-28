package com.scrollsitter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrollsitter.app.R
import com.scrollsitter.app.data.Day
import com.scrollsitter.app.data.Mood
import com.scrollsitter.app.data.lastSevenDays
import com.scrollsitter.app.data.mood
import com.scrollsitter.app.data.streak
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    days: List<Day>,
    today: LocalDate,
    dailyLimit: Int,
    showOffWarning: Boolean,
    onTurnOn: () -> Unit,
    onEditPlan: () -> Unit,
    onPrivacy: () -> Unit,
) {
    val shorts = days.find { it.epochDay == today.toEpochDay() }?.shorts ?: 0
    val mood = mood(shorts, dailyLimit)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing).widthIn(max = 560.dp)) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp), Arrangement.spacedBy(16.dp)) {
                if (showOffWarning) OffWarning(onTurnOn)
                Count(shorts, dailyLimit)
            }
            // Nook stands on the floor: the room is the one decorated part of the screen.
            Box(Modifier.fillMaxWidth()) {
                Box(
                    Modifier.fillMaxWidth().height(36.dp).align(Alignment.BottomCenter)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
                Nook(mood, Modifier.padding(end = 24.dp, bottom = 14.dp).height(190.dp).align(Alignment.BottomEnd))
            }
            Column(Modifier.padding(24.dp), Arrangement.spacedBy(24.dp)) {
                Text(stringResource(mood.message), style = MaterialTheme.typography.titleMedium)
                Section(stringResource(R.string.streak_title)) {
                    val length = streak(days, today)
                    Text(
                        if (length == 0) stringResource(R.string.streak_none)
                        else pluralStringResource(R.plurals.streak_days, length, length),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Section(stringResource(R.string.chart_title)) { WeekChart(lastSevenDays(days, today)) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onEditPlan) { Text(stringResource(R.string.plan_title)) }
                    TextButton(onPrivacy) { Text(stringResource(R.string.privacy_title)) }
                }
            }
        }
    }
}

private val Mood.message
    get() = when (this) {
        Mood.COSY -> R.string.mood_cosy
        Mood.CURIOUS -> R.string.mood_curious
        Mood.DROWSY -> R.string.mood_drowsy
        Mood.ASLEEP -> R.string.mood_asleep
    }

@Composable
private fun Count(shorts: Int, limit: Int) {
    val description = pluralStringResource(R.plurals.count_description, shorts, shorts, limit)
    Column(Modifier.clearAndSetSemantics { contentDescription = description }) {
        Text(shorts.toString(), fontSize = 88.sp, lineHeight = 88.sp, fontWeight = FontWeight.Black)
        Text(pluralStringResource(R.plurals.count_caption, limit, limit), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) =
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        content()
    }

@Composable
private fun OffWarning(onTurnOn: () -> Unit) = Card(
    colors = CardDefaults.cardColors(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer),
) {
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.off_title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.off_body))
        Button(onTurnOn) { Text(stringResource(R.string.off_turn_on)) }
    }
}
