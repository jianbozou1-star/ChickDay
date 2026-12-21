package com.example.oneclient.core.model

/** 本地登录规则；不保存或校验密码内容。 */
object LocalLoginPolicy {
    val allowedPhoneNumbers: Set<String> = setOf("15813889307", "13247627769")
    const val phoneNumberLength = 11
    const val preferencesName = "chick_day_login"
    const val phoneNumberKey = "chick_day_logged_in_phone_number"

    fun isAllowed(phoneNumber: String): Boolean = phoneNumber in allowedPhoneNumbers
}
