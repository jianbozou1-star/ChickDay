package com.example.oneclient.feature.home.ui.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.example.oneclient.core.data.DEMO_IMAGE_URL
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.demo_database_add
import com.example.oneclient.core.ui.res.demo_database_empty
import com.example.oneclient.core.ui.res.demo_database_error
import com.example.oneclient.core.ui.res.demo_database_hint
import com.example.oneclient.core.ui.res.demo_database_loading
import com.example.oneclient.core.ui.res.demo_database_record
import com.example.oneclient.core.ui.res.demo_database_retry
import com.example.oneclient.core.ui.res.demo_database_title
import com.example.oneclient.core.ui.res.demo_image_title
import com.example.oneclient.core.ui.res.demo_network_empty
import com.example.oneclient.core.ui.res.demo_network_error
import com.example.oneclient.core.ui.res.demo_network_refresh
import com.example.oneclient.core.ui.res.demo_network_title
import com.example.oneclient.core.ui.res.demo_preferences_hint
import com.example.oneclient.core.ui.res.demo_preferences_save
import com.example.oneclient.core.ui.res.demo_preferences_saved
import com.example.oneclient.core.ui.res.demo_preferences_title
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.feature.home.DemoViewModel

/** TestHomeScreen 中的四个 KMP 基础能力示例。 */
@Composable
fun TestHomeScreen(viewModel: DemoViewModel) {
    val state by viewModel.state.collectAsState()
    var recordInput by remember { mutableStateOf("") }
    var userNameInput by remember { mutableStateOf(state.userName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
    ) {
        DemoCard(resString(Res.string.demo_network_title)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm)) {
                Button(onClick = viewModel::refreshNetworkData) {
                    Text(resString(Res.string.demo_network_refresh))
                }
                if (state.loading) CircularProgressIndicator()
            }
            when {
                state.networkError != null -> Text(
                    resString(Res.string.demo_network_error, state.networkError!!),
                    color = MaterialTheme.colorScheme.error,
                )
                state.items.isEmpty() && !state.loading -> Text(resString(Res.string.demo_network_empty))
                else -> state.items.forEach { item ->
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                    Text(item.body, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        DemoCard(resString(Res.string.demo_image_title)) {
            AsyncImage(
                model = DEMO_IMAGE_URL,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(Dimens.demoImageHeight),
                contentScale = ContentScale.Crop,
            )
        }

        DemoCard(resString(Res.string.demo_database_title)) {
            OutlinedTextField(
                value = recordInput,
                onValueChange = { recordInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(resString(Res.string.demo_database_hint)) },
                enabled = !state.databaseLoading,
            )
            Button(
                enabled = !state.databaseLoading && recordInput.isNotBlank(),
                onClick = {
                    viewModel.addDatabaseRecord(recordInput) { recordInput = "" }
                },
            ) {
                Text(resString(Res.string.demo_database_add))
            }
            if (state.databaseLoading) {
                Text(resString(Res.string.demo_database_loading))
            }
            if (state.databaseError) {
                Text(
                    resString(Res.string.demo_database_error),
                    color = MaterialTheme.colorScheme.error,
                )
                Button(onClick = viewModel::refreshDatabaseRecords) {
                    Text(resString(Res.string.demo_database_retry))
                }
            }
            if (state.records.isEmpty() && !state.databaseLoading && !state.databaseError) {
                Text(resString(Res.string.demo_database_empty))
            } else {
                state.records.forEach { record ->
                    Text(resString(Res.string.demo_database_record, record.id, record.value))
                }
            }
        }

        DemoCard(resString(Res.string.demo_preferences_title)) {
            OutlinedTextField(
                value = userNameInput,
                onValueChange = { userNameInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(resString(Res.string.demo_preferences_hint)) },
            )
            Button(onClick = { viewModel.saveUserName(userNameInput) }) {
                Text(resString(Res.string.demo_preferences_save))
            }
            if (state.userName.isNotBlank()) {
                Text(resString(Res.string.demo_preferences_saved, state.userName))
            }
        }
    }
}

@Composable
private fun DemoCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Dimens.demoCardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}
