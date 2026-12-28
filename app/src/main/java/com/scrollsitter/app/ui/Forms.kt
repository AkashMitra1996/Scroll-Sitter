package com.scrollsitter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.scrollsitter.app.R

private const val MAX_GOAL_LENGTH = 40
val LIMIT_RANGE = 1..999

/** A scrolling page with its buttons pinned below, so they stay reachable with large text. */
@Composable
fun Page(title: String, buttons: @Composable ColumnScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.weight(1f).widthIn(max = 560.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            content()
        }
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = buttons,
        )
    }
}

@Composable
fun MainButton(text: String, enabled: Boolean = true, onClick: () -> Unit) =
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled) { Text(text) }

@Composable
fun QuietButton(text: String, onClick: () -> Unit) =
    TextButton(onClick, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(text) }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalPicker(goal: String, minutes: Int, onGoal: (String) -> Unit, onMinutes: (Int) -> Unit) {
    val spacing = Arrangement.spacedBy(8.dp)
    FlowRow(horizontalArrangement = spacing) {
        stringArrayResource(R.array.goal_ideas).forEach { idea ->
            FilterChip(goal == idea, { onGoal(idea) }, { Text(idea) })
        }
    }
    OutlinedTextField(
        value = goal,
        onValueChange = { onGoal(it.take(MAX_GOAL_LENGTH)) },
        label = { Text(stringResource(R.string.goal_own)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.None),
        modifier = Modifier.fillMaxWidth(),
    )
    Text(stringResource(R.string.goal_minutes), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = spacing) {
        listOf(5, 15, 30, 60).forEach { choice ->
            FilterChip(minutes == choice, { onMinutes(choice) }, {
                Text(pluralStringResource(R.plurals.minutes, choice, choice))
            })
        }
    }
}

@Composable
fun LimitPicker(limit: String, onLimit: (String) -> Unit) {
    val number = limit.toIntOrNull() ?: 0
    fun step(by: Int) = onLimit((number + by).coerceIn(LIMIT_RANGE).toString())
    val fewer = stringResource(R.string.limit_fewer)
    val more = stringResource(R.string.limit_more)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        FilledTonalButton({ step(-5) }, Modifier.semantics { contentDescription = fewer }) { Text("−5") }
        OutlinedTextField(
            value = limit,
            onValueChange = { text -> onLimit(text.filter { it in '0'..'9' }.take(3)) },
            label = { Text(stringResource(R.string.limit_label)) },
            isError = !isValidLimit(limit),
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineMedium,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
        )
        FilledTonalButton({ step(5) }, Modifier.semantics { contentDescription = more }) { Text("+5") }
    }
}

fun isValidLimit(limit: String) = limit.toIntOrNull() in LIMIT_RANGE
