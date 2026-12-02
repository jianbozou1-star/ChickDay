package com.example.oneclient.feature.home.ui.test

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.oneclient.core.ui.components.ShadowCard
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.home_content_item
import com.example.oneclient.core.ui.res.resString

/** 列表下标从 0 开始，展示序号从 1 开始。 */
@Composable
internal fun TestHomeCardItem(index: Int, modifier: Modifier = Modifier) {
    ShadowCard(modifier = modifier) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = resString(Res.string.home_content_item, index + 1),
            textAlign = TextAlign.Center,
        )
    }
}
