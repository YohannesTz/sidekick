package io.github.n3p_tun3.sidekick.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.n3p_tun3.sidekick.Apps
import io.github.n3p_tun3.sidekick.GuardState
import io.github.n3p_tun3.sidekick.R
import kotlinx.coroutines.delay

@Composable
fun SetupScreen(state: GuardState, refresh: () -> Unit, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val pkg = ctx.packageName

    // The grant happens on a computer while this screen is open, so keep checking.
    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            refresh()
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MaskBadge(64.dp)
            Text(stringResource(R.string.setup_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.setup_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            StepCard(
                number = 1,
                title = stringResource(R.string.setup_step1_title),
                done = state.hasPermission,
                doneText = stringResource(R.string.setup_step1_done),
            ) {
                Text(stringResource(R.string.setup_step1_body), style = MaterialTheme.typography.bodyMedium)
                CommandBlock("adb shell pm grant $pkg android.permission.WRITE_SECURE_SETTINGS")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.size(12.dp))
                    Text(
                        stringResource(R.string.setup_step1_waiting),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            StepCard(
                number = 2,
                title = stringResource(R.string.setup_step2_title),
                done = state.hasUsageAccess,
                doneText = stringResource(R.string.setup_step2_done),
                optional = true,
            ) {
                Text(stringResource(R.string.setup_step2_body), style = MaterialTheme.typography.bodyMedium)
                FilledTonalButton(onClick = { Apps.openUsageAccessSettings(ctx) }) {
                    Text(stringResource(R.string.setup_step2_button))
                }
                Text(
                    stringResource(R.string.setup_step2_adb),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CommandBlock("adb shell appops set $pkg GET_USAGE_STATS allow")
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onDone,
                enabled = state.hasPermission,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.setup_done)) }
        }
    }
}

@Composable
private fun StepCard(
    number: Int,
    title: String,
    done: Boolean,
    doneText: String,
    optional: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepBadge(number, done)
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    if (optional) {
                        Text(
                            stringResource(R.string.optional),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }
            }
            if (done) {
                Text(
                    doneText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                content()
            }
        }
    }
}

@Composable
private fun StepBadge(number: Int, done: Boolean) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(if (done) colors.primary else colors.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(18.dp))
        } else {
            Text(
                number.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSecondaryContainer,
            )
        }
    }
}
