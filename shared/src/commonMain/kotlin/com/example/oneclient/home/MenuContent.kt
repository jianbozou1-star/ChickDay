package com.example.oneclient.home

import androidx.compose.runtime.Composable

/**
 * Menu content that can be provided remotely (from R2) on web targets,
 * while native targets keep using local Compose resources.
 */
data class MenuContent(
    val heading: String,
    val orders: String,
    val notification: String,
    val addItem: String,
    val add: String,
    val categoryAll: String,
    val categoryHot: String,
    val categoryCold: String,
    val itemName: String,
    val itemPrice: String,
    val itemDescription: String,
    val itemIngredients: String,
    val itemSeasoning: String,
    val itemSteps: String,
    val image: String,
)

interface MenuContentStore {
    fun read(): MenuContent
}

@Composable
expect fun rememberMenuContentStore(): MenuContentStore
