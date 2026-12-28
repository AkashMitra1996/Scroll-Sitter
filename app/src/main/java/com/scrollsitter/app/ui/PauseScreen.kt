package com.scrollsitter.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scrollsitter.app.R
import com.scrollsitter.app.data.Mood
import com.scrollsitter.app.data.UserSettings

@Composable
fun PauseScreen(
    settings: UserSettings,
    extraTimesLeft: Int,
    onDoItNow: () -> Unit,
    onExtraTime: () -> Unit,
    onBackToYouTube: () -> Unit,
) {
    val minutes = pluralStringResource(R.plurals.minutes, settings.goalMinutes, settings.goalMinutes)
    Page(
        if (settings.goal.isBlank()) stringResource(R.string.pause_no_goal)
        else stringResource(R.string.pause_goal, minutes, settings.goal),
        buttons = {
            MainButton(stringResource(R.string.pause_do_it), onClick = onDoItNow)
            if (extraTimesLeft > 0) QuietButton(stringResource(R.string.pause_extra), onExtraTime)
            QuietButton(stringResource(R.string.pause_back), onBackToYouTube)
        },
    ) {
        Text(
            pluralStringResource(R.plurals.pause_body, settings.dailyLimit, settings.dailyLimit),
            style = MaterialTheme.typography.bodyLarge,
        )
        Nook(Mood.ASLEEP, Modifier.widthIn(max = 260.dp).fillMaxWidth().align(Alignment.CenterHorizontally))
        Text(
            if (extraTimesLeft > 0) pluralStringResource(R.plurals.pause_extra_left, extraTimesLeft, extraTimesLeft)
            else stringResource(R.string.pause_extra_none),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
