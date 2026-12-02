package com.example.oneclient.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oneclient.core.data.AppPrefs
import com.example.oneclient.core.data.DEMO_LOAD_MORE_DELAY_MILLIS
import com.example.oneclient.core.data.DEMO_REFRESH_DELAY_MILLIS
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 测试首页计数：进入或刷新时读取本地值，每次递增立即保存。 */
class TestHomeViewModel(private val prefs: AppPrefs) : ViewModel() {
    private val _count = MutableStateFlow(prefs.launchCount)
    val count: StateFlow<Int> = _count.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    fun refresh() {
        if (_isRefreshing.value || _isLoadingMore.value) return
        _isRefreshing.value = true
        viewModelScope.launch {
            try {
                // 保持刷新指示器转动，模拟加载结束后再读取本地值。
                delay(DEMO_REFRESH_DELAY_MILLIS)
                _count.value = prefs.launchCount
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun loadMore() {
        if (_isRefreshing.value || _isLoadingMore.value) return
        _isLoadingMore.value = true
        viewModelScope.launch {
            try {
                delay(DEMO_LOAD_MORE_DELAY_MILLIS)
                increment()
            } finally {
                _isLoadingMore.value = false
            }
        }
    }

    fun increment() {
        val nextCount = _count.value + 1
        prefs.launchCount = nextCount
        _count.value = nextCount
    }
}
