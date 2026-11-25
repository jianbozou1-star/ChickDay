package com.example.oneclient.feature.home

import androidx.lifecycle.ViewModel
import com.example.oneclient.core.data.OrderRepository
import com.example.oneclient.core.model.PublishOrderDraft
import com.example.oneclient.core.model.RemoteOrder
import com.example.oneclient.core.model.RemoteOrderDefaults
import com.example.oneclient.core.model.RemoteOrderStatus
import kotlinx.coroutines.flow.StateFlow

/** TopRemote 首页、发布订单、订单列表共用的公共状态模型。 */
class RemoteServiceViewModel(
    private val repository: OrderRepository,
) : ViewModel() {
    val orders: StateFlow<List<RemoteOrder>> = repository.orders

    fun publishOrder(draft: PublishOrderDraft): Boolean {
        val serviceType = draft.serviceType ?: return false
        if (!draft.canReview) return false
        val order = RemoteOrder(
            orderNo = "${RemoteOrderDefaults.orderNumberPrefix}-${orders.value.size + 1}",
            vin = draft.vin,
            vehicleBrand = draft.vehicleBrand,
            vehicleModel = draft.vehicleModel,
            vehicleYear = draft.vehicleYear,
            contactName = draft.contactName,
            serviceType = serviceType,
            expertName = draft.expertName,
            expectedServiceTime = draft.expectedServiceTime,
            description = draft.description,
        )
        repository.add(order)
        return true
    }

    fun cancelOrder(orderNo: String) {
        if (orders.value.any { it.orderNo == orderNo && it.status == RemoteOrderStatus.WAITING_EXPERT }) {
            repository.updateStatus(orderNo, RemoteOrderStatus.CANCELED)
        }
    }
}
