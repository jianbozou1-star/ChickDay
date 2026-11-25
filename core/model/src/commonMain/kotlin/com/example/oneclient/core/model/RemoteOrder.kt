package com.example.oneclient.core.model

/** TopRemote 远程服务订单状态。状态文案由公共 UI 资源提供。 */
enum class RemoteOrderStatus {
    WAITING_EXPERT,
    WAITING_SERVICE,
    IN_SERVICE,
    COMPLETED,
    CANCELED,
}

/** 首版 UI 的服务选项；数据层不保存本地化后的显示文案。 */
enum class RemoteServiceType {
    DIAGNOSIS,
    PROGRAMMING,
    FAULT_ANALYSIS,
}

/** 发布订单所需的公共输入模型。 */
data class PublishOrderDraft(
    val vin: String = "",
    val vehicleBrand: String = "",
    val vehicleModel: String = "",
    val vehicleYear: String = "",
    val contactName: String = "",
    val serviceType: RemoteServiceType? = null,
    val expertName: String = "",
    val expectedServiceTime: String = "",
    val description: String = "",
) {
    val canReview: Boolean
        get() = vin.length in RemoteOrderDefaults.vinMinLength..RemoteOrderDefaults.vinMaxLength &&
            vehicleBrand.isNotBlank() && vehicleModel.isNotBlank() &&
            contactName.isNotBlank() && serviceType != null
}

/** 跨平台订单展示模型，后续可直接映射网络响应。 */
data class RemoteOrder(
    val orderNo: String,
    val vin: String,
    val vehicleBrand: String,
    val vehicleModel: String,
    val vehicleYear: String,
    val contactName: String,
    val serviceType: RemoteServiceType,
    val expertName: String,
    val expectedServiceTime: String,
    val description: String,
    val status: RemoteOrderStatus = RemoteOrderStatus.WAITING_EXPERT,
)

/** 本地订单号前缀和发布表单输入约束。 */
object RemoteOrderDefaults {
    const val orderNumberPrefix = "LOCAL"
    const val vinMinLength = 11
    const val vinMaxLength = 17
    const val descriptionMaxLength = 1000

    private const val appointmentMinuteInterval = 15
    val appointmentYears: IntRange = 1900..2100
    val appointmentHours: IntRange = 0..23
    val appointmentMinutes: IntProgression = 0..59 step appointmentMinuteInterval
}
