package com.example.oneclient.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oneclient.core.data.AppPrefs
import com.example.oneclient.core.data.DEMO_API_URL
import com.example.oneclient.core.data.ExampleItem
import com.example.oneclient.core.data.ExampleRecord
import com.example.oneclient.core.data.ExampleRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

data class DemoUiState(
    val loading: Boolean = false,
    val items: List<ExampleItem> = emptyList(),
    val networkError: String? = null,
    val records: List<ExampleRecord> = emptyList(),
    val userName: String = "",
)

class DemoViewModel(
    private val repository: ExampleRepository,
    private val prefs: AppPrefs,
    private val httpClient: HttpClient,
) : ViewModel() {
    private val _state = MutableStateFlow(
        DemoUiState(
            records = repository.readRecords(),
            userName = prefs.userName.orEmpty(),
        ),
    )
    val state: StateFlow<DemoUiState> = _state

    init {
        refreshNetworkData()
    }

    fun refreshNetworkData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, networkError = null)
            runCatching {
                val response = httpClient.get(DEMO_API_URL)
                check(response.status.value in HTTP_SUCCESS_RANGE) { "HTTP ${response.status.value}" }
                parseItems(response.bodyAsText())
            }.fold(
                onSuccess = { items -> _state.value = _state.value.copy(loading = false, items = items) },
                onFailure = { error ->
                    _state.value = _state.value.copy(
                        loading = false,
                        networkError = error.message ?: "Network request failed",
                    )
                },
            )
        }
    }

    fun saveUserName(value: String) {
        prefs.userName = value.ifBlank { null }
        _state.value = _state.value.copy(userName = value)
    }

    fun addDatabaseRecord(value: String) {
        if (value.isBlank()) return
        _state.value = _state.value.copy(records = repository.addRecord(value))
    }

    override fun onCleared() {
        httpClient.close()
        super.onCleared()
    }

    private fun parseItems(body: String): List<ExampleItem> = Json.parseToJsonElement(body).jsonArray.map { element ->
        val json = element.jsonObject
        ExampleItem(
            id = json.getValue("id").jsonPrimitive.long,
            title = json.getValue("title").jsonPrimitive.content,
            body = json.getValue("body").jsonPrimitive.content,
        )
    }

    private companion object {
        val HTTP_SUCCESS_RANGE = 200..299
    }
}
