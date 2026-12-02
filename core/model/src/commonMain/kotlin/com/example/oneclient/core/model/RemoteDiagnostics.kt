package com.example.oneclient.core.model

/** 页面跳转参数：仅传公共数据，不传平台对象或本地化后的 UI 状态。 */
data class RemoteDiagnosticsArgs(
    val deviceId: String,
    val vehicleName: String,
    val sourceCount: Int,
)

enum class DiagnosticsSampleMessage { VEHICLE_READY, KEEP_IGNITION_ON, CONFIRMED }

data class DiagnosticsMessage(
    val id: Int,
    val outgoing: Boolean,
    val sample: DiagnosticsSampleMessage? = null,
    val text: String = "",
)

/** 仅用于图片还原和传参演示，不代表真实设备连接状态。 */
object RemoteDiagnosticsDemo {
    const val deviceId = "RLink-3811003"
    const val vehicleName = "500 All"
    const val clientDevice = "ONE Max"
    const val expertDevice = "RLink"
    const val voltage = "12.28 V"
    const val latencyMillis = 40
    const val recommendedLatencyMillis = 200
    const val connectedAt = "04:36:11"
    const val vehicleReadAt = "04:36:06"
    const val messageTime = "11:30"
    const val maxMessageLength = 1000

    val messages = listOf(
        DiagnosticsMessage(id = 0, outgoing = true, sample = DiagnosticsSampleMessage.VEHICLE_READY),
        DiagnosticsMessage(id = 1, outgoing = false, sample = DiagnosticsSampleMessage.KEEP_IGNITION_ON),
        DiagnosticsMessage(id = 2, outgoing = true, sample = DiagnosticsSampleMessage.CONFIRMED),
    )

    fun args(sourceCount: Int) = RemoteDiagnosticsArgs(deviceId, vehicleName, sourceCount)
}
