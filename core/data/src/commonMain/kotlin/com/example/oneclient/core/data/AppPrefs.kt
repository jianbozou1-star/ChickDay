package com.example.oneclient.core.data

/**
 * 类型化的应用偏好读写（类比 Android 的 SharedPreferences 封装）。
 * 由 [KeyValueStorage] 支撑，新增偏好字段只需在这里加一对访问器。
 */
class AppPrefs(private val storage: KeyValueStorage) {

    /** 应用启动次数（演示：持久化一个 Int）。 */
    var launchCount: Int
        get() = storage.get(KEY_LAUNCH_COUNT)?.toIntOrNull() ?: 0
        set(value) = storage.put(KEY_LAUNCH_COUNT, value.toString())

    /** 用户名（可选）。 */
    var userName: String?
        get() = storage.get(KEY_USER_NAME)
        set(value) {
            if (value == null) storage.remove(KEY_USER_NAME) else storage.put(KEY_USER_NAME, value)
        }

    private companion object {
        const val KEY_LAUNCH_COUNT = "launch_count"
        const val KEY_USER_NAME = "user_name"
    }
}
