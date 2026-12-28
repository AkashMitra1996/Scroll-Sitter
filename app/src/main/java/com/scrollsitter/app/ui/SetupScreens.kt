package com.scrollsitter.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.scrollsitter.app.R
import com.scrollsitter.app.data.Mood
import com.scrollsitter.app.data.UserSettings

@Composable
fun WelcomeScreen(onNext: () -> Unit) = Page(
    stringResource(R.string.welcome_title),
    buttons = { MainButton(stringResource(R.string.welcome_next), onClick = onNext) },
) {
    Nook(Mood.COSY, Modifier.widthIn(max = 260.dp).fillMaxWidth().align(Alignment.CenterHorizontally))
    Text(stringResource(R.string.welcome_body), style = MaterialTheme.typography.bodyLarge)
}

@Composable
fun GoalScreen(settings: UserSettings, onNext: (String, Int) -> Unit) {
    var goal by rememberSaveable { mutableStateOf(settings.goal) }
    var minutes by rememberSaveable { mutableIntStateOf(settings.goalMinutes) }
    Page(
        stringResource(R.string.goal_title),
        buttons = { MainButton(stringResource(R.string.next), goal.isNotBlank()) { onNext(goal.trim(), minutes) } },
    ) {
        Text(stringResource(R.string.goal_body), style = MaterialTheme.typography.bodyLarge)
        GoalPicker(goal, minutes, { goal = it }, { minutes = it })
    }
}

@Composable
fun LimitScreen(settings: UserSettings, onNext: (Int) -> Unit) {
    var limit by rememberSaveable { mutableStateOf(settings.dailyLimit.toString()) }
    Page(
        stringResource(R.string.limit_title),
        buttons = { MainButton(stringResource(R.string.next), isValidLimit(limit)) { onNext(limit.toInt()) } },
    ) {
        Text(stringResource(R.string.limit_body), style = MaterialTheme.typography.bodyLarge)
        LimitPicker(limit) { limit = it }
    }
}

/** Shown every time before Accessibility settings open. */
@Composable
fun DisclosureScreen(onAgree: () -> Unit, onNotNow: () -> Unit) = Page(
    stringResource(R.string.disclosure_title),
    buttons = {
        MainButton(stringResource(R.string.disclosure_agree), onClick = onAgree)
        QuietButton(stringResource(R.string.disclosure_not_now), onNotNow)
    },
) { DisclosureText() }

@Composable
fun DisclosureText() {
    Text(stringResource(R.string.disclosure_intro), style = MaterialTheme.typography.bodyLarge)
    listOf(
        R.string.disclosure_reads_title to R.string.disclosure_reads,
        R.string.disclosure_does_title to R.string.disclosure_does,
        R.string.disclosure_never_title to R.string.disclosure_never,
        R.string.disclosure_stays_title to R.string.disclosure_stays,
    ).forEach { (title, body) ->
        Column {
            Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            Text(stringResource(body), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun EnableScreen(on: Boolean, shorts: Int, onOpenSettings: () -> Unit, onOpenYouTube: () -> Unit, onDone: () -> Unit) = Page(
    stringResource(if (on) R.string.test_title else R.string.enable_title),
    buttons = {
        if (on) {
            MainButton(stringResource(R.string.enable_done), onClick = onDone)
            QuietButton(stringResource(R.string.enable_open_youtube), onOpenYouTube)
        } else {
            MainButton(stringResource(R.string.enable_open_settings), onClick = onOpenSettings)
            QuietButton(stringResource(R.string.disclosure_not_now), onDone)
        }
    },
) {
    if (on) {
        Text(stringResource(R.string.test_body), style = MaterialTheme.typography.bodyLarge)
        Text(
            pluralStringResource(R.plurals.shorts_today, shorts, shorts),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.displaySmall,
        )
    } else {
        Text(stringResource(R.string.enable_steps), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.enable_restricted), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun PlanScreen(settings: UserSettings, onSave: (String, Int, Int) -> Unit) {
    var goal by rememberSaveable { mutableStateOf(settings.goal) }
    var minutes by rememberSaveable { mutableIntStateOf(settings.goalMinutes) }
    var limit by rememberSaveable { mutableStateOf(settings.dailyLimit.toString()) }
    Page(
        stringResource(R.string.plan_title),
        buttons = {
            MainButton(stringResource(R.string.plan_save), goal.isNotBlank() && isValidLimit(limit)) {
                onSave(goal.trim(), minutes, limit.toInt())
            }
        },
    ) {
        LimitPicker(limit) { limit = it }
        Text(stringResource(R.string.plan_goal), style = MaterialTheme.typography.titleLarge)
        GoalPicker(goal, minutes, { goal = it }, { minutes = it })
    }
}

@Composable
fun PrivacyScreen(onOpenSettings: () -> Unit, onCopyReport: (() -> Unit)?, onBack: () -> Unit) = Page(
    stringResource(R.string.privacy_title),
    buttons = {
        MainButton(stringResource(R.string.back), onClick = onBack)
        QuietButton(stringResource(R.string.privacy_open_settings), onOpenSettings)
        onCopyReport?.let { QuietButton(stringResource(R.string.copy_report), it) }
    },
) {
    Text(stringResource(R.string.privacy_permission), style = MaterialTheme.typography.bodyLarge)
    DisclosureText()
}
