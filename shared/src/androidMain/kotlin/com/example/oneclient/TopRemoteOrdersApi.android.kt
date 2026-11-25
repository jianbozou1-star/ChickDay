package com.example.oneclient

import android.net.Uri
import com.example.oneclient.core.data.LoginSession
import com.example.oneclient.core.data.LoginSessionProvider
import com.example.oneclient.core.data.TopRemoteOrderItem
import com.example.oneclient.core.data.TopRemoteOrderPage
import com.example.oneclient.core.data.TopRemoteOrderQuery
import com.example.oneclient.core.data.TopRemoteOrderResult
import com.example.oneclient.core.data.TopRemoteOrdersApi
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** 由宿主提供服务端认可的认证头；不假定 LMS 使用 Bearer。 */
fun interface TopRemoteOrderAuthentication {
    suspend fun headersFor(session: LoginSession, url: URL, jsonBody: String): Map<String, String>
}

class AndroidTopRemoteOrdersApi(
    baseUrl: String,
    private val sessions: LoginSessionProvider,
    private val authentication: TopRemoteOrderAuthentication,
) : TopRemoteOrdersApi {
    private val endpoint: Uri

    init {
        val base = URI(baseUrl)
        require(base.scheme.equals("https", ignoreCase = true) && base.host != null)
        require(base.userInfo == null && base.query == null && base.fragment == null)
        endpoint = Uri.parse(base.toASCIIString().trimEnd('/') + "/" + ORDER_LIST_PATH)
    }

    override suspend fun listOrders(query: TopRemoteOrderQuery): TopRemoteOrderResult = withContext(Dispatchers.IO) {
        val session = sessions.currentSession()
            ?: return@withContext TopRemoteOrderResult.LoginRequired
        val url = URL(
            endpoint.buildUpon()
                .appendQueryParameter("pageNum", query.pageNumber.toString())
                .appendQueryParameter("pageSize", query.pageSize.toString())
                .appendQueryParameter("orderByColumn", "createTime")
                .appendQueryParameter("isAsc", "desc")
                .build().toString()
        )
        val body = JSONObject().put("lang", query.language).apply {
            if (query.keyword.isNotBlank()) put("keyword", query.keyword)
            if (query.unfinishedOnly) put("serviceStatusList", JSONArray(UNFINISHED_STATUS_CODES))
        }.toString()
        val headers = authentication.headersFor(session, url, body)
        if (headers.isEmpty()) return@withContext TopRemoteOrderResult.AuthenticationUnavailable

        try {
            execute(url, body, headers)
        } catch (_: IOException) {
            TopRemoteOrderResult.NetworkFailure
        } catch (_: JSONException) {
            TopRemoteOrderResult.InvalidResponse
        }
    }

    private fun execute(url: URL, body: String, headers: Map<String, String>): TopRemoteOrderResult {
        val connection = url.openConnection() as HttpsURLConnection
        try {
            val requestBody = body.toByteArray(Charsets.UTF_8)
            connection.apply {
                instanceFollowRedirects = false
                useCaches = false
                connectTimeout = TIMEOUT_MILLIS
                readTimeout = TIMEOUT_MILLIS
                requestMethod = "POST"
                doOutput = true
                headers.forEach { (name, value) -> setRequestProperty(name, value) }
                setRequestProperty("Content-Type", "application/json")
                setFixedLengthStreamingMode(requestBody.size)
            }
            connection.outputStream.use { it.write(requestBody) }
            val status = connection.responseCode
            return when (status) {
                HttpURLConnection.HTTP_UNAUTHORIZED, HttpURLConnection.HTTP_FORBIDDEN ->
                    TopRemoteOrderResult.LoginRequired
                in 200..299 -> connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                    parseResponse(JSONObject(it.readText()))
                }
                else -> TopRemoteOrderResult.HttpFailure(status)
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseResponse(response: JSONObject): TopRemoteOrderResult {
        val code = response.getInt("code")
        if (code != SUCCESS_CODE) return TopRemoteOrderResult.ServiceFailure(code)
        val data = response.getJSONArray("data")
        val orders = List(data.length()) { index ->
            val item = data.getJSONObject(index)
            val orderNo = item.optionalString("orderNo")?.takeIf { it.isNotBlank() }
                ?: throw JSONException("Missing order number")
            TopRemoteOrderItem(
                orderNo = orderNo,
                serviceStatus = item.getInt("serviceStatus"),
                vehicleBrand = item.optionalString("carBrandDetailName"),
                vehicleModel = item.optionalString("carModelDetailName"),
                vehicleYear = item.optionalString("carYear"),
                vin = item.optionalString("vin"),
                serviceName = item.optionalString("serviceName"),
                expertName = item.optionalString("expertUserName"),
                serviceTimeMillis = item.optionalString("serviceTime")?.toLongOrNull(),
            )
        }
        return TopRemoteOrderResult.Success(
            TopRemoteOrderPage(
                orders = orders,
                total = response.optionalString("total")?.toIntOrNull(),
                pages = response.optionalString("pages")?.toIntOrNull(),
            ),
        )
    }

    private fun JSONObject.optionalString(key: String): String? = if (isNull(key)) null else optString(key)

    private companion object {
        const val ORDER_LIST_PATH = "doi/order/demand/order/page"
        const val SUCCESS_CODE = 2000
        const val TIMEOUT_MILLIS = 15_000
        val UNFINISHED_STATUS_CODES = listOf(0, 1, 2, 3, 4)
    }
}
