package com.peak885.ytmusic.utils

import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import java.io.IOException

class AppDownloader(private val client: OkHttpClient) : Downloader() {

    @Throws(IOException::class)
    override fun execute(request: Request): Response {

        val method = request.httpMethod()
        val url = request.url()
        val headers = request.headers()
        val requestBodyData = request.dataToSend() // <-- FIXED

        val okHeaders = okhttp3.Headers.Builder()
        headers.forEach { (key, values) ->
            values.forEach { value ->
                okHeaders.add(key, value)
            }
        }

        val body = if (method.equals("POST", true)) {
            requestBodyData?.toRequestBody(null)
        } else {
            null
        }

        val okRequest = okhttp3.Request.Builder()
            .url(url)
            .method(method, body)
            .headers(okHeaders.build())
            .build()

        val okResponse = client.newCall(okRequest).execute()

        return Response(
            okResponse.code,
            okResponse.message,
            okResponse.headers.toMultimap(),
            okResponse.body?.string(), // <-- FIXED
            okResponse.request.url.toString()
        )
    }
}