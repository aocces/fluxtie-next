package com.huanchengfly.tieba.post.utils

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * 在线内容请求开关：false 为正常联网；仅在需要纯离线 UI 开发时才把 [DEFAULT_BLOCKED] 临时改为 true。
 */
object OnlineContentGate {
    private const val DEFAULT_BLOCKED = false

    @Volatile
    var blocked: Boolean = DEFAULT_BLOCKED

    val Interceptor: Interceptor = Interceptor { chain ->
        if (blocked) {
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(503)
                .message("Online content blocked for UI development")
                .body("".toResponseBody("text/plain".toMediaTypeOrNull()))
                .build()
        } else {
            chain.proceed(chain.request())
        }
    }
}
