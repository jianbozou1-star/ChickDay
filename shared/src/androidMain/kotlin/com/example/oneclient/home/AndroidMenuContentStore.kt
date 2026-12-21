package com.example.oneclient.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.chick_day_menu_add
import com.example.oneclient.core.ui.res.chick_day_menu_add_item
import com.example.oneclient.core.ui.res.chick_day_menu_category_all
import com.example.oneclient.core.ui.res.chick_day_menu_category_cold
import com.example.oneclient.core.ui.res.chick_day_menu_category_hot
import com.example.oneclient.core.ui.res.chick_day_menu_heading
import com.example.oneclient.core.ui.res.chick_day_menu_item_description
import com.example.oneclient.core.ui.res.chick_day_menu_item_ingredients
import com.example.oneclient.core.ui.res.chick_day_menu_item_name
import com.example.oneclient.core.ui.res.chick_day_menu_item_price
import com.example.oneclient.core.ui.res.chick_day_menu_item_seasoning
import com.example.oneclient.core.ui.res.chick_day_menu_item_steps
import com.example.oneclient.core.ui.res.chick_day_menu_notification_open
import com.example.oneclient.core.ui.res.chick_day_menu_orders
import org.jetbrains.compose.resources.stringResource

private class FixedMenuContentStore(private val content: MenuContent) : MenuContentStore {
    private val dishes = content.dishes.toMutableList()
    override fun read(): MenuContent = content.copy(dishes = dishes.toList())
    override fun addDish(dish: Dish) {
        dishes.add(dish)
    }
}

@Composable
actual fun rememberMenuContentStore(): MenuContentStore {
    val content = MenuContent(
        heading = stringResource(Res.string.chick_day_menu_heading),
        orders = stringResource(Res.string.chick_day_menu_orders),
        notification = stringResource(Res.string.chick_day_menu_notification_open),
        addItem = stringResource(Res.string.chick_day_menu_add_item),
        add = stringResource(Res.string.chick_day_menu_add),
        categoryAll = stringResource(Res.string.chick_day_menu_category_all),
        categoryHot = stringResource(Res.string.chick_day_menu_category_hot),
        categoryCold = stringResource(Res.string.chick_day_menu_category_cold),
        dishes = listOf(
            Dish(
                name = stringResource(Res.string.chick_day_menu_item_name),
                price = stringResource(Res.string.chick_day_menu_item_price),
                description = stringResource(Res.string.chick_day_menu_item_description),
                ingredients = stringResource(Res.string.chick_day_menu_item_ingredients),
                seasoning = stringResource(Res.string.chick_day_menu_item_seasoning),
                steps = stringResource(Res.string.chick_day_menu_item_steps),
                image = "",
                category = DishCategory.HOT,
            )
        ),
    )
    return remember(content) { FixedMenuContentStore(content) }
}
