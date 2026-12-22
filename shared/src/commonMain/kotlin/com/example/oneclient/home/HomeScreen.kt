package com.example.oneclient.home

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.CheckInCalendarColors
import com.example.oneclient.core.ui.theme.TabTextStyle
import com.example.oneclient.login.LoginError
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private enum class HomeTab(
    val labelResource: StringResource,
    val titleResource: StringResource,
    val iconResource: DrawableResource,
) {
    CheckIn(Res.string.chick_day_tab_open, Res.string.chick_day_check_in_title, Res.drawable.chick_day_open),
    Calendar(Res.string.chick_day_tab_calendar, Res.string.chick_day_calendar_title, Res.drawable.chick_day_calendar),
    Records(Res.string.chick_day_tab_records, Res.string.chick_day_statistics_title, Res.drawable.chick_day_records),
    Menu(Res.string.chick_day_tab_menu, Res.string.chick_day_menu_title, Res.drawable.chick_day_menu),
}

@Composable
fun HomeScreen(
    phoneNumber: String?,
    error: LoginError?,
    onLogout: () -> Unit,
    onRequireLogin: () -> Unit,
    checkInRecordStore: CheckInRecordStore,
) {
    val tabs = HomeTab.entries
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var showDishEditor by rememberSaveable { mutableStateOf(false) }
    val selectedTab = tabs[selectedTabIndex]

    Scaffold(
        topBar = {
            HomeTitleBar(
                titleResource = if (showDishEditor) Res.string.chick_day_dish_editor_title else selectedTab.titleResource,
                containerColor = CheckInCalendarColors.primary,
                titleContentColor = CheckInCalendarColors.onPrimary,
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTabIndex = tabs.indexOf(tab) },
                        icon = { Icon(painterResource(tab.iconResource), contentDescription = null) },
                        label = { Text(stringResource(tab.labelResource), style = TabTextStyle) },
                    )
                }
            }
        },
    ) { paddingValues ->
        when (selectedTab) {
            HomeTab.CheckIn -> CheckInPage(paddingValues, checkInRecordStore, isLoggedIn = phoneNumber != null, onRequireLogin = onRequireLogin)
            HomeTab.Calendar -> CalendarPage(paddingValues, checkInRecordStore)
            HomeTab.Records -> RecordsPage(paddingValues, checkInRecordStore)
            HomeTab.Menu -> if (showDishEditor) {
                DishEditorPage(paddingValues, onBack = { showDishEditor = false })
            } else {
                MenuPage(paddingValues, phoneNumber, error, onLogout, onAddDish = {
                    if (phoneNumber == null) onRequireLogin() else showDishEditor = true
                })
            }
        }
    }
}
