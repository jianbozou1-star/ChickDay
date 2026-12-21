package com.example.oneclient.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
private fun menuHeading(): String = js("window.chickDayMenuText?.heading || ''")
private fun menuOrders(): String = js("window.chickDayMenuText?.orders || ''")
private fun menuNotification(): String = js("window.chickDayMenuText?.notification || ''")
private fun menuAddItem(): String = js("window.chickDayMenuText?.addItem || ''")
private fun menuAdd(): String = js("window.chickDayMenuText?.add || ''")
private fun menuCategoryAll(): String = js("window.chickDayMenuText?.categoryAll || ''")
private fun menuCategoryHot(): String = js("window.chickDayMenuText?.categoryHot || ''")
private fun menuCategoryCold(): String = js("window.chickDayMenuText?.categoryCold || ''")

private fun dishCount(): Int = js("Number(window.chickDayDishCount())")

private fun dishField(index: Int, field: String): String = js("window.chickDayDishField(index, field) || ''")

private fun addDishJs(name: String, price: String, description: String, ingredients: String, seasoning: String, steps: String, image: String, category: String): Boolean =
    js("(window.chickDayAddDish(name, price, description, ingredients, seasoning, steps, image, category), true)")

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
        heading = menuHeading(), orders = menuOrders(), notification = menuNotification(), addItem = menuAddItem(),
        add = menuAdd(), categoryAll = menuCategoryAll(), categoryHot = menuCategoryHot(), categoryCold = menuCategoryCold(),
        dishes = readDishes(),
    )

    override fun addDish(dish: Dish) {
        addDishJs(dish.name, dish.price, dish.description, dish.ingredients, dish.seasoning, dish.steps, dish.image, dish.category)
    }
}

@Composable
actual fun rememberMenuContentStore(): MenuContentStore = remember { BrowserMenuContentStore() }
