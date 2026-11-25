package com.example.oneclient.core.data

/** 只读订单查询，不承担发布和取消操作。 */
interface TopRemoteOrdersApi {
    suspend fun listOrders(query: TopRemoteOrderQuery): TopRemoteOrderResult
}

data class TopRemoteOrderQuery(
    val language: String,
    val pageNumber: Int = 0,
    val pageSize: Int = 10,
    val keyword: String = "",
    val unfinishedOnly: Boolean = false,
) {
    init {
        require(language.isNotBlank())
        require(pageNumber >= 0 && pageSize > 0)
    }
}

sealed interface TopRemoteOrderResult {
    data class Success(val page: TopRemoteOrderPage) : TopRemoteOrderResult

    data object LoginRequired : TopRemoteOrderResult
    data object AuthenticationUnavailable : TopRemoteOrderResult
    data object NetworkFailure : TopRemoteOrderResult
    data object InvalidResponse : TopRemoteOrderResult
    data class HttpFailure(val status: Int) : TopRemoteOrderResult
    data class ServiceFailure(val code: Int) : TopRemoteOrderResult
}

data class TopRemoteOrderPage(
    val orders: List<TopRemoteOrderItem>,
    val total: Int?,
    val pages: Int?,
)

/** 保留服务端状态码，不套用演示订单的状态。 */
data class TopRemoteOrderItem(
    val orderNo: String,
    val serviceStatus: Int,
    val vehicleBrand: String?,
    val vehicleModel: String?,
    val vehicleYear: String?,
    val vin: String?,
    val serviceName: String?,
    val expertName: String?,
    val serviceTimeMillis: Long?,
)
