package com.example.oneclient.feature.home

import androidx.lifecycle.ViewModel
import com.example.oneclient.core.data.AppPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 首页 ViewModel：演示「持久化计数」端到端数据流。
 * 依赖通过构造注入（AppPrefs），便于测试与替换实现。
 */
class HomeViewModel(
    private val prefs: AppPrefs,
) : ViewModel() {

    private val _count = MutableStateFlow(prefs.launchCount)
    val count: StateFlow<Int> = _count

    fun increment() {
        _count.value += 1
        prefs.launchCount = _count.value
    }
}
