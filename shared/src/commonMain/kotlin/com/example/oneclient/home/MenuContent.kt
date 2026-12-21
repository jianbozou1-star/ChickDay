package com.example.oneclient.home

import androidx.compose.runtime.Composable

object DishCategory {
    const val HOT = "hot"
    const val COLD = "cold"
}

data class Dish(
    val name: String,
    val price: String,
    val description: String,
    val ingredients: String,
    val seasoning: String,
    val steps: String,
    val image: String,
    val category: String,
)

data class MenuContent(
    val heading: String,
    val orders: String,
    val notification: String,
    val addItem: String,
    val add: String,
    val categoryAll: String,
    val categoryHot: String,
    val categoryCold: String,
    val dishes: List<Dish>,
)

interface MenuContentStore {
    fun read(): MenuContent
    fun addDish(dish: Dish)
}

@Composable
expect fun rememberMenuContentStore(): MenuContentStore
