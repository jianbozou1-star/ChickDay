package com.example.oneclient.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.ChickDayDimens
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.login.LoginError
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private enum class HomeTab(val labelResource: StringResource, val iconResource: DrawableResource) {
    Open(Res.string.chick_day_tab_open, Res.drawable.chick_day_open),
    Calendar(Res.string.chick_day_tab_calendar, Res.drawable.chick_day_calendar),
    Records(Res.string.chick_day_tab_records, Res.drawable.chick_day_records),
    Menu(Res.string.chick_day_tab_menu, Res.drawable.chick_day_menu),
}

@Composable
fun HomeScreen(
    phoneNumber: String,
    error: LoginError?,
    onLogout: () -> Unit,
) {
    val tabs = HomeTab.entries
    var selectedTabIndex by rememberSaveable(phoneNumber) { mutableIntStateOf(0) }
    val selectedTab = tabs[selectedTabIndex]
    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTabIndex = tabs.indexOf(tab) },
                        icon = {
                            Icon(painterResource(tab.iconResource), contentDescription = null)
                        },
                        label = { Text(stringResource(tab.labelResource)) },
                    )
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
                .verticalScroll(rememberScrollState()).padding(Dimens.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = ChickDayDimens.contentMaxWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
            ) {
                Text(stringResource(selectedTab.labelResource), style = MaterialTheme.typography.headlineMedium)
                when (selectedTab) {
                    HomeTab.Open -> HomePlaceholder(
                        stringResource(Res.string.chick_day_open_empty),
                        stringResource(Res.string.chick_day_open_description),
                    )
                    HomeTab.Calendar -> HomePlaceholder(
                        stringResource(Res.string.chick_day_calendar_empty),
                        stringResource(Res.string.chick_day_calendar_description),
                    )
                    HomeTab.Records -> HomePlaceholder(
                        stringResource(Res.string.chick_day_records_empty),
                        stringResource(Res.string.chick_day_records_description),
                    )
                    HomeTab.Menu -> {
                        Text(stringResource(Res.string.chick_day_current_account))
                        Text(phoneNumber)
                        error?.let {
                            Text(stringResource(Res.string.chick_day_storage_error), color = MaterialTheme.colorScheme.error)
                        }
                        TextButton(onClick = onLogout) {
                            Text(stringResource(Res.string.chick_day_logout))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePlaceholder(title: String, description: String) {
    Text(title, style = MaterialTheme.typography.titleLarge)
    Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
