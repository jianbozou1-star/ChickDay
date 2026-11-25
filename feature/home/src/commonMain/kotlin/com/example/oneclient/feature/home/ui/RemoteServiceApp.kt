package com.example.oneclient.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.oneclient.core.model.PublishOrderDraft
import com.example.oneclient.core.model.RemoteOrder
import com.example.oneclient.core.model.RemoteOrderDefaults
import com.example.oneclient.core.model.RemoteOrderStatus
import com.example.oneclient.core.model.RemoteServiceType
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.feature.home.RemoteServiceViewModel

private enum class RemoteScreen {
    HOME,
    PUBLISH,
    ORDERS,
}

private enum class OrderFilter {
    ALL,
    WAITING,
    SERVICE,
    COMPLETED,
    CANCELED,
}

@Composable
fun RemoteServiceApp(viewModel: RemoteServiceViewModel) {
    var screen by remember { mutableStateOf(RemoteScreen.HOME) }
    val orders by viewModel.orders.collectAsState()

    when (screen) {
        RemoteScreen.HOME -> VirtualCHomeScreen(
            orders = orders,
            onPublish = { screen = RemoteScreen.PUBLISH },
            onOrders = { screen = RemoteScreen.ORDERS },
        )

        RemoteScreen.PUBLISH -> PublishOrderScreen(
            onBack = { screen = RemoteScreen.HOME },
            onSubmitted = { screen = RemoteScreen.ORDERS },
            onPublish = viewModel::publishOrder,
        )

        RemoteScreen.ORDERS -> OrderListScreen(
            orders = orders,
            onBack = { screen = RemoteScreen.HOME },
            onCancel = viewModel::cancelOrder,
        )
    }
}

@Composable
private fun PublishOrderScreen(
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    onPublish: (PublishOrderDraft) -> Boolean,
) {
    var draft by remember { mutableStateOf(PublishOrderDraft()) }
    var reviewing by remember { mutableStateOf(false) }
    var serviceMenuExpanded by remember { mutableStateOf(false) }
    if (reviewing) {
        ReviewOrderScreen(
            draft = draft,
            onBack = { reviewing = false },
            onConfirm = { if (onPublish(draft)) onSubmitted() },
        )
        return
    }

    Scaffold(
        topBar = { RemoteToolbar(resString(Res.string.home_publish_order), onBack) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceSm),
            verticalArrangement = Arrangement.spacedBy(Dimens.fieldSpacing),
        ) {
            SectionTitle(resString(Res.string.publish_vehicle_info))
            OutlinedTextField(
                value = draft.vin,
                onValueChange = {
                    draft = draft.copy(vin = it.filter(Char::isLetterOrDigit).uppercase().take(RemoteOrderDefaults.vinMaxLength))
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(resString(Res.string.publish_vin)) },
                placeholder = { Text(resString(Res.string.publish_vin_hint)) },
                supportingText = {
                    Text(resString(Res.string.input_counter, draft.vin.length, RemoteOrderDefaults.vinMaxLength))
                },
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm)) {
                OutlinedTextField(
                    value = draft.vehicleBrand,
                    onValueChange = { draft = draft.copy(vehicleBrand = it) },
                    modifier = Modifier.weight(1f),
                    label = { Text(resString(Res.string.publish_brand)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = draft.vehicleYear,
                    onValueChange = { draft = draft.copy(vehicleYear = it) },
                    modifier = Modifier.width(Dimens.yearFieldWidth),
                    label = { Text(resString(Res.string.publish_vehicle_year)) },
                    singleLine = true,
                )
            }
            OutlinedTextField(
                value = draft.vehicleModel,
                onValueChange = { draft = draft.copy(vehicleModel = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(resString(Res.string.publish_model)) },
                singleLine = true,
            )

            OutlinedTextField(
                value = draft.contactName,
                onValueChange = { draft = draft.copy(contactName = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(resString(Res.string.publish_contact)) },
                singleLine = true,
            )
            SectionTitle(resString(Res.string.publish_service_type))
            Box {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { serviceMenuExpanded = true },
                ) {
                    Text(draft.serviceType?.let { serviceTypeText(it) } ?: resString(Res.string.publish_select_service))
                }
                DropdownMenu(
                    expanded = serviceMenuExpanded,
                    onDismissRequest = { serviceMenuExpanded = false },
                ) {
                    RemoteServiceType.entries.forEach { serviceType ->
                        DropdownMenuItem(
                            text = { Text(serviceTypeText(serviceType)) },
                            onClick = {
                                draft = draft.copy(serviceType = serviceType)
                                serviceMenuExpanded = false
                            },
                        )
                    }
                }
            }
            OutlinedTextField(
                value = draft.expertName,
                onValueChange = { draft = draft.copy(expertName = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(resString(Res.string.publish_expert)) },
                placeholder = { Text(resString(Res.string.publish_expert_hint)) },
                singleLine = true,
            )
            OutlinedTextField(
                value = draft.expectedServiceTime,
                onValueChange = { draft = draft.copy(expectedServiceTime = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(resString(Res.string.order_service_time)) },
                placeholder = { Text(resString(Res.string.publish_immediate)) },
                singleLine = true,
            )

            SectionTitle(resString(Res.string.publish_description))
            OutlinedTextField(
                value = draft.description,
                onValueChange = { draft = draft.copy(description = it.take(RemoteOrderDefaults.descriptionMaxLength)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(resString(Res.string.publish_description_hint)) },
                minLines = Dimens.descriptionMinLines,
                supportingText = {
                    Text(resString(Res.string.input_counter, draft.description.length, RemoteOrderDefaults.descriptionMaxLength))
                },
            )
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.primaryButtonHeight),
                enabled = draft.canReview,
                onClick = { reviewing = true },
            ) {
                Text(resString(Res.string.publish_review))
            }
            Spacer(Modifier.height(Dimens.spaceMd))
        }
    }
}

@Composable
private fun ReviewOrderScreen(
    draft: PublishOrderDraft,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
) {
    Scaffold(
        topBar = { RemoteToolbar(resString(Res.string.publish_review), onBack) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.fieldSpacing),
        ) {
            SummaryField(resString(Res.string.publish_vehicle_info), vehicleName(draft.vehicleBrand, draft.vehicleModel, draft.vehicleYear))
            SummaryField(resString(Res.string.publish_vin), draft.vin)
            SummaryField(resString(Res.string.publish_contact), draft.contactName)
            draft.serviceType?.let { SummaryField(resString(Res.string.publish_service_type), serviceTypeText(it)) }
            SummaryField(resString(Res.string.publish_expert), serviceExpertText(draft.expertName))
            SummaryField(resString(Res.string.order_service_time), serviceTimeText(draft.expectedServiceTime))
            if (draft.description.isNotBlank()) {
                SummaryField(resString(Res.string.publish_description), draft.description)
            }
            Text(resString(Res.string.publish_local_only), style = MaterialTheme.typography.bodySmall)
            Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.primaryButtonHeight)) {
                Text(resString(Res.string.publish_submit))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemoteToolbar(title: String, onBack: (() -> Unit)? = null) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (onBack != null) {
                TextButton(onClick = onBack) { Text(resString(Res.string.remote_back)) }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = Dimens.spaceSm),
    )
}

@Composable
private fun OrderListScreen(
    orders: List<RemoteOrder>,
    onBack: () -> Unit,
    onCancel: (String) -> Unit,
) {
    var filter by remember { mutableStateOf(OrderFilter.ALL) }
    var query by remember { mutableStateOf(String()) }
    var pendingCancellation by remember { mutableStateOf<String?>(null) }
    val normalizedQuery = query.trim()
    val visibleOrders = orders.filter { order ->
        val matchesFilter = when (filter) {
            OrderFilter.ALL -> true
            OrderFilter.WAITING -> order.status == RemoteOrderStatus.WAITING_EXPERT
            OrderFilter.SERVICE -> order.status == RemoteOrderStatus.WAITING_SERVICE || order.status == RemoteOrderStatus.IN_SERVICE
            OrderFilter.COMPLETED -> order.status == RemoteOrderStatus.COMPLETED
            OrderFilter.CANCELED -> order.status == RemoteOrderStatus.CANCELED
        }
        matchesFilter && (normalizedQuery.isBlank() ||
            order.orderNo.contains(normalizedQuery, ignoreCase = true) ||
            order.vin.contains(normalizedQuery, ignoreCase = true) ||
            vehicleName(order.vehicleBrand, order.vehicleModel, order.vehicleYear).contains(normalizedQuery, ignoreCase = true))
    }

    Scaffold(
        topBar = { RemoteToolbar(resString(Res.string.order_list_title), onBack) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceSm),
                label = { Text(resString(Res.string.order_search)) },
                singleLine = true,
            )
            Row(
                modifier = Modifier.fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.screenPadding),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            ) {
                OrderFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text(orderFilterText(option)) },
                    )
                }
            }
            if (visibleOrders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(resString(Res.string.order_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = Dimens.screenPadding,
                        vertical = Dimens.spaceMd,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
                ) {
                    items(visibleOrders, key = { it.orderNo }) { order ->
                        OrderSummaryCard(order = order, onCancel = { pendingCancellation = it })
                    }
                }
            }
        }
    }
    pendingCancellation?.let { orderNo ->
        AlertDialog(
            onDismissRequest = { pendingCancellation = null },
            title = { Text(resString(Res.string.order_cancel)) },
            text = { Text(resString(Res.string.order_confirm_cancel, orderNo)) },
            confirmButton = {
                TextButton(onClick = {
                    onCancel(orderNo)
                    pendingCancellation = null
                }) { Text(resString(Res.string.order_cancel)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancellation = null }) {
                    Text(resString(Res.string.remote_back))
                }
            },
        )
    }
}

@Composable
private fun OrderSummaryCard(
    order: RemoteOrder,
    onCancel: ((String) -> Unit)?,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.spaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vehicleName(order.vehicleBrand, order.vehicleModel, order.vehicleYear),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(serviceTypeText(order.serviceType), style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    orderStatusText(order.status),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            HorizontalDivider()
            SummaryField(resString(Res.string.order_no), order.orderNo)
            SummaryField(resString(Res.string.order_service_time), serviceTimeText(order.expectedServiceTime))
            SummaryField(resString(Res.string.publish_expert), serviceExpertText(order.expertName))
            if (order.description.isNotBlank()) {
                SummaryField(resString(Res.string.publish_description), order.description)
            }
            if (onCancel != null && order.status == RemoteOrderStatus.WAITING_EXPERT) {
                OutlinedButton(onClick = { onCancel(order.orderNo) }) {
                    Text(resString(Res.string.order_cancel))
                }
            }
        }
    }
}

@Composable
private fun SummaryField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

internal fun vehicleName(brand: String, model: String, year: String): String =
    listOf(brand, model, year).filter(String::isNotBlank).joinToString(" ")

@Composable
private fun serviceTimeText(value: String): String =
    if (value.isBlank()) resString(Res.string.publish_immediate) else value

@Composable
private fun serviceExpertText(value: String): String =
    if (value.isBlank()) resString(Res.string.publish_unassigned_expert) else value

@Composable
private fun serviceTypeText(serviceType: RemoteServiceType): String = resString(
    when (serviceType) {
        RemoteServiceType.DIAGNOSIS -> Res.string.service_diagnosis
        RemoteServiceType.PROGRAMMING -> Res.string.service_programming
        RemoteServiceType.FAULT_ANALYSIS -> Res.string.service_analysis
    },
)

@Composable
private fun orderFilterText(filter: OrderFilter): String = resString(
    when (filter) {
        OrderFilter.ALL -> Res.string.order_all
        OrderFilter.WAITING -> Res.string.order_waiting_expert
        OrderFilter.SERVICE -> Res.string.order_active
        OrderFilter.COMPLETED -> Res.string.order_completed
        OrderFilter.CANCELED -> Res.string.order_cancelled
    },
)

@Composable
internal fun orderStatusText(status: RemoteOrderStatus): String = when (status) {
    RemoteOrderStatus.WAITING_EXPERT -> resString(Res.string.order_waiting_expert)
    RemoteOrderStatus.WAITING_SERVICE -> resString(Res.string.order_waiting_service)
    RemoteOrderStatus.IN_SERVICE -> resString(Res.string.order_in_service)
    RemoteOrderStatus.COMPLETED -> resString(Res.string.order_completed)
    RemoteOrderStatus.CANCELED -> resString(Res.string.order_cancelled)
}
