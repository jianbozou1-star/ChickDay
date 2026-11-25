package com.example.oneclient

import com.example.oneclient.core.data.InMemoryKeyValueStorage
import com.example.oneclient.core.data.KeyValueStorage

// TODO: 骨架阶段先用内存实现；接入持久化时改用 localStorage（wasmJs 可通过
//  @JsFun 或 kotlin-browser 依赖访问 window.localStorage），UI 与业务代码零改动。
actual fun createKeyValueStorage(): KeyValueStorage = InMemoryKeyValueStorage()
