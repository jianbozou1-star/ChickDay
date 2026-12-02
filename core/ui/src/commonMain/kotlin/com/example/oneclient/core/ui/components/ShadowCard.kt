package com.example.oneclient.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.oneclient.core.ui.theme.Dimens

/** 带圆角与阴影的公共卡片，内容通过插槽传入。 */
@Composable
fun ShadowCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spaceSm),
        shape = RoundedCornerShape(Dimens.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.demoCardElevation),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.shadowCardMinHeight)
                .padding(Dimens.spaceMd),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}
