package com.example.oneclient.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.window

private fun field(name: String): String {
    val menu = window.asDynamic().chickDayMenuText
    if (menu == null) return ""
    return (menu[name] as? String).orEmpty()
}

private class BrowserMenuContentStore : MenuContentStore {
    override fun read(): MenuContent = MenuContent(
        heading = field("heading"),
        orders = field("orders"),
        notification = field("notification"),
        addItem = field("addItem"),
        add = field("add"),
        categoryAll = field("categoryAll"),
        categoryHot = field("categoryHot"),
        categoryCold = field("categoryCold"),
        itemName = field("itemName"),
        itemPrice = field("itemPrice"),
        itemDescription = field("itemDescription"),
        itemIngredients = field("itemIngredients"),
        itemSeasoning = field("itemSeasoning"),
        itemSteps = field("itemSteps"),
        image = field("image"),
    )
}

@Composable
actual fun rememberMenuContentStore(): MenuContentStore = remember { BrowserMenuContentStore() }
