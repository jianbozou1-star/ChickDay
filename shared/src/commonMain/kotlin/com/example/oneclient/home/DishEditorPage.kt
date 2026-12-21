package com.example.oneclient.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.ChickDayDimens
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.core.ui.theme.MenuColors
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DishEditorPage(
    paddingValues: PaddingValues,
    onBack: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var imageName by rememberSaveable { mutableStateOf("") }
    val pickImage = rememberImagePicker { imageName = it.name }

    Column(
        modifier = Modifier.fillMaxSize().background(MenuColors.background)
            .padding(paddingValues).verticalScroll(rememberScrollState()).padding(Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
    ) {
        Column(
            modifier = Modifier.widthIn(max = ChickDayDimens.contentMaxWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Res.string.chick_day_dish_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(Res.string.chick_day_dish_description_label)) },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(onClick = pickImage, modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.primaryButtonHeight)) {
                Text(imageName.ifBlank { stringResource(Res.string.chick_day_dish_choose_image) })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
            ) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.chick_day_dish_cancel))
                }
                Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.chick_day_dish_save))
                }
            }
        }
    }
}
