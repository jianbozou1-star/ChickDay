package com.example.oneclient.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.window

private fun field(name: String): String {
    val menu = window.asDynamic().chickDayMenuText
    if (menu == null) return ""
    return (menu[name] as? String).orEmpty()
}

private fun dishCount(): Int = (window.asDynamic().chickDayDishCount() as? String)?.toIntOrNull() ?: 0

private fun dishField(index: Int, field: String): String =
    (window.asDynamic().chickDayDishField(index, field) as? String) ?: ""

private fun readDishes(): List<Dish> {
    val count = dishCount()
    val result = mutableListOf<Dish>()
    for (i in 0 until count) {
        result.add(
            Dish(
                name = dishField(i, "name"),
                price = dishField(i, "price"),
                description = dishField(i, "description"),
                ingredients = dishField(i, "ingredients"),
                seasoning = dishField(i, "seasoning"),
                steps = dishField(i, "steps"),
                image = dishField(i, "image"),
                category = dishField(i, "category"),
            )
        )
    }
    return result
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
        dishes = readDishes(),
    )

    override fun addDish(dish: Dish) {
        window.asDynamic().chickDayAddDish(
            dish.name, dish.price, dish.description, dish.ingredients,
            dish.seasoning, dish.steps, dish.image, dish.category,
        )
    }
}

@Composable
actual fun rememberMenuContentStore(): MenuContentStore = remember { BrowserMenuContentStore() }
