package com.example.oneclient.core.data

/**
 * 简单键值持久化接口（纯 common，无平台耦合）。
 * 平台实现集中在 shared 模块：Android=SharedPreferences、Desktop=Properties 文件、Web=localStorage。
 * 业务代码只依赖本接口与 [AppPrefs]，不感知平台。
 */
interface KeyValueStorage {
    fun get(key: String): String?
    fun put(key: String, value: String)
    fun remove(key: String)
}

/** 内存实现：用于单元测试与 Web 端初始骨架（后续可替换为 localStorage 实现）。 */
class InMemoryKeyValueStorage : KeyValueStorage {
    private val map = mutableMapOf<String, String>()

    override fun get(key: String): String? = map[key]
    override fun put(key: String, value: String) {
        map[key] = value
    }

    override fun remove(key: String) {
        map.remove(key)
    }
}
