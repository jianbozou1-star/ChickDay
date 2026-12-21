package com.example.oneclient.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.chick_day_logout
import com.example.oneclient.core.ui.res.chick_day_menu_account
import com.example.oneclient.core.ui.res.chick_day_storage_error
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.core.ui.theme.MenuColors
import com.example.oneclient.core.ui.theme.MenuDimens
import com.example.oneclient.login.LoginError
import org.jetbrains.compose.resources.stringResource

private enum class MenuCategory {
    All, Hot, Cold,
}

@Composable
internal fun MenuPage(
    paddingValues: PaddingValues,
    phoneNumber: String,
    error: LoginError?,
    onLogout: () -> Unit,
    onAddDish: () -> Unit,
) {
    val content = rememberMenuContentStore().read()
    var selectedCategoryIndex by rememberSaveable { mutableIntStateOf(0) }
    val categories = MenuCategory.entries
    val categoryLabels = listOf(content.categoryAll, content.categoryHot, content.categoryCold)

    Column(
        modifier = Modifier.fillMaxSize().background(MenuColors.background)
            .padding(paddingValues).verticalScroll(rememberScrollState()).padding(Dimens.screenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = MenuDimens.contentMaxWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            ) {
                Text(
                    content.heading,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                MenuHeaderButton(content.orders, MenuColors.panel)
                MenuHeaderButton(content.notification, MenuColors.notification, MenuColors.notificationText)
                MenuHeaderButton(content.addItem, MenuColors.addButton, MaterialTheme.colorScheme.onPrimary, onAddDish)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd)) {
                categories.indices.forEach { index ->
                    val selected = selectedCategoryIndex == index
                    Button(
                        onClick = { selectedCategoryIndex = index },
                        modifier = Modifier.height(MenuDimens.categoryHeight),
                        shape = RoundedCornerShape(MenuDimens.categoryHeight),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) MenuColors.accent else MenuColors.panel,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Text(categoryLabels[index])
                    }
                }
            }
            if (selectedCategoryIndex != MenuCategory.Cold.ordinal) {
                MenuItemCard(content)
            } else {
                Text(
                    content.categoryCold,
                    modifier = Modifier.fillMaxWidth().padding(Dimens.spaceLg),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            MenuAccountCard(phoneNumber, error, onLogout)
        }
    }
}

@Composable
private fun MenuHeaderButton(
    label: String,
    background: Color,
    contentColor: Color? = null,
    onClick: () -> Unit = {},
) {
    Button(
        onClick = onClick,
        modifier = Modifier.height(MenuDimens.headerButtonHeight),
        shape = RoundedCornerShape(MenuDimens.headerButtonHeight),
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
            contentColor = contentColor ?: MaterialTheme.colorScheme.onSurface,
        ),
        contentPadding = PaddingValues(horizontal = Dimens.spaceMd),
    ) {
        Text(label, maxLines = 1)
    }
}

@Composable
private fun MenuItemCard(content: MenuContent) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MenuColors.panel),
        shape = RoundedCornerShape(Dimens.cardRadius),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(Dimens.spaceLg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    content.itemName,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    content.itemPrice,
                    color = MenuColors.price,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(Dimens.spaceSm))
            Box(
                modifier = Modifier.fillMaxWidth().height(Dimens.spaceXs)
                    .background(MenuColors.background),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.spaceMd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier.size(MenuDimens.imageSize).clip(RoundedCornerShape(MenuDimens.imageRadius))
                        .background(MenuColors.imagePlaceholder),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(content.itemName.take(1), color = MenuColors.accent, style = MaterialTheme.typography.headlineMedium)
                }
                Button(
                    onClick = {},
                    modifier = Modifier.width(MenuDimens.itemButtonWidth).height(MenuDimens.itemButtonHeight),
                    shape = RoundedCornerShape(MenuDimens.itemButtonHeight),
                    colors = ButtonDefaults.buttonColors(containerColor = MenuColors.addButton),
                ) {
                    Text(content.add, maxLines = 1)
                }
            }
            Text(content.itemDescription, style = MaterialTheme.typography.titleMedium)
            Text(content.itemIngredients, modifier = Modifier.padding(top = Dimens.spaceSm), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(content.itemSeasoning, modifier = Modifier.padding(top = Dimens.spaceSm), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(content.itemSteps, modifier = Modifier.padding(top = Dimens.spaceSm), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MenuAccountCard(phoneNumber: String, error: LoginError?, onLogout: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MenuColors.panel),
        shape = RoundedCornerShape(Dimens.cardRadius),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(Dimens.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(Res.string.chick_day_menu_account, phoneNumber), color = MaterialTheme.colorScheme.onSurfaceVariant)
                error?.let { Text(stringResource(Res.string.chick_day_storage_error), color = MaterialTheme.colorScheme.error) }
            }
            TextButton(onClick = onLogout) {
                Text(stringResource(Res.string.chick_day_logout))
            }
        }
    }
}
