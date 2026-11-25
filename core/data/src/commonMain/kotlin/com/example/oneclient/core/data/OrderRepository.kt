package com.example.oneclient.core.data

import com.example.oneclient.core.model.RemoteOrder
import com.example.oneclient.core.model.RemoteOrderStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 订单数据边界。网络 API 接入时只需要替换实现，不影响公共 UI。 */
interface OrderRepository {
    val orders: StateFlow<List<RemoteOrder>>

    fun add(order: RemoteOrder)

    fun updateStatus(orderNo: String, status: RemoteOrderStatus)
}

/** 当前阶段的本地实现，用于先完成 TopRemote 三个页面的交互闭环。 */
class InMemoryOrderRepository : OrderRepository {
    private val _orders = MutableStateFlow<List<RemoteOrder>>(emptyList())
    override val orders: StateFlow<List<RemoteOrder>> = _orders.asStateFlow()

    override fun add(order: RemoteOrder) {
        _orders.value = listOf(order) + _orders.value
    }

    override fun updateStatus(orderNo: String, status: RemoteOrderStatus) {
        _orders.value = _orders.value.map { order ->
            if (order.orderNo == orderNo) order.copy(status = status) else order
        }
    }
}
