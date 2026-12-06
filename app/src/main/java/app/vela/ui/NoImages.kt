package app.vela.ui

import coil.intercept.Interceptor
import coil.request.ErrorResult
import coil.request.ImageResult

/**
 * This app shows no pictures from the web: no place photos, no Street View, no reviewer avatars, no
 * Google-hosted pin art. Every remote image request fails here, before it reaches the network, so
 * nothing is fetched and nothing is drawn. Local drawables and in-memory bitmaps are not remote
 * and pass through.
 */
object NoImages : Interceptor {
    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val data = chain.request.data
        val remote = when (data) {
            is String -> data.startsWith("http://") || data.startsWith("https://")
            is android.net.Uri -> data.scheme == "http" || data.scheme == "https"
            is okhttp3.HttpUrl -> true
            else -> false
        }
        return if (remote) {
            ErrorResult(drawable = null, request = chain.request, throwable = IllegalStateException("images are off"))
        } else {
            chain.proceed(chain.request)
        }
    }
}
