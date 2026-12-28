package com.scrollsitter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scrollsitter.app.R
import com.scrollsitter.app.data.Day
import java.time.LocalDate
import java.time.format.TextStyle

/** Every bar carries its number, and TalkBack reads each day as one sentence. */
@Composable
fun WeekChart(week: List<Pair<LocalDate, Day?>>, modifier: Modifier = Modifier) {
    val highest = week.maxOf { it.second?.shorts ?: 0 }.coerceAtLeast(1)
    val locale = LocalConfiguration.current.locales[0]
    Row(modifier.fillMaxWidth()) {
        week.forEachIndexed { index, (date, day) ->
            val shorts = day?.shorts
            val dayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
            val description = if (shorts == null) stringResource(R.string.chart_no_data, dayName)
            else stringResource(R.string.chart_day, dayName, pluralStringResource(R.plurals.shorts, shorts, shorts))
            val weight = if (index == week.lastIndex) FontWeight.Bold else FontWeight.Normal
            Column(
                Modifier.weight(1f).clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier.height(136.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
                ) {
                    Text(shorts?.toString() ?: "–", style = MaterialTheme.typography.labelMedium, fontWeight = weight, maxLines = 1)
                    Box(Modifier.weight(1f, fill = false).height((96f * (shorts ?: 0) / highest).dp)) {
                        Box(
                            Modifier.widthIn(max = 24.dp).fillMaxWidth(0.55f).fillMaxHeight()
                                .background(chartColor, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
                        )
                    }
                }
                HorizontalDivider()
                Text(
                    date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                    Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = weight,
                    maxLines = 1,
                )
            }
        }
    }
}
