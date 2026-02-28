package com.peak885.ytmusic.utils

import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request as OkHttpRequest
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import java.io.IOException

object DownloaderImpl : Downloader() {

    private val client = OkHttpClient()

    @Throws(IOException::class)
    override fun execute(request: Request): Response {
        val headersBuilder = Headers.Builder()
        request.headers().forEach { (key, values) ->
            values.forEach { value ->
                headersBuilder.add(key, value)
            }
        }

        val okRequest = OkHttpRequest.Builder()
            .url(request.url())
            .method(request.httpMethod(), null)
            .headers(headersBuilder.build())
            .build()

        client.newCall(okRequest).execute().use { response ->
            return Response(
                response.code,
                response.message,
                response.headers.toMultimap(),
                response.body?.string(),
                null  // InputStream body can be null when using string body
            )
        }
    }
}