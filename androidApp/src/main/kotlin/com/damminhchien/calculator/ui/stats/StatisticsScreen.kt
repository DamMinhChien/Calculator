package com.damminhchien.calculator.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.ui.ScreenScaffold
import com.damminhchien.calculator.ui.convert.ChoiceChips

private val itemSpacing = 8.dp

private enum class StatsMode(val label: String) {
    ONE("Một biến"),
    REGRESSION("Hồi quy"),
    DISTRIBUTION("Phân phối"),
}

@Composable
fun StatisticsScreen(settings: AppSettings, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var mode by rememberSaveable { mutableStateOf(StatsMode.ONE) }
    val holder = rememberSaveableStateHolder()
    ScreenScaffold(Screen.STATISTICS.title, onBack, modifier) {
        ChoiceChips(StatsMode.entries, mode, { it.label }, { mode = it })
        holder.SaveableStateProvider(mode.name) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = itemSpacing), verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
                when (mode) {
                    StatsMode.ONE -> OneVariableTab(settings)
                    StatsMode.REGRESSION -> RegressionTab(settings)
                    StatsMode.DISTRIBUTION -> DistributionTab(settings)
                }
            }
        }
    }
}
