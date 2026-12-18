package moe.xzr.fivegtile.ui.activity.main.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import moe.xzr.fivegtile.R
import moe.xzr.fivegtile.repository.BackendPreference
import moe.xzr.fivegtile.repository.ControllerRepository
import moe.xzr.fivegtile.ui.activity.main.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: MainViewModel.CompatibilityState,
    backend: ControllerRepository.Backend,
    preference: BackendPreference,
    onPreferenceSelected: (BackendPreference) -> Unit,
    hideIcon: Boolean,
    onHideIconChanged: (Boolean) -> Unit,
) {
    Scaffold(
        topBar = { TopBar(hideIcon = hideIcon, onHideIconChanged = onHideIconChanged) },
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                BackendCard(
                    backend = backend,
                    preference = preference,
                    onSelect = onPreferenceSelected,
                )
                CompatibilityHint(compatibilityState = state)
                HintCard(compatibilityState = state)
                AboutCard()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(
    hideIcon: Boolean,
    onHideIconChanged: (Boolean) -> Unit,
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_5g_big),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.size(40.dp),
                )
                Text(text = "Tile")
            }
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.hide_icon),
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = hideIcon,
                    onCheckedChange = onHideIconChanged,
                )
            }
        },
    )
}
