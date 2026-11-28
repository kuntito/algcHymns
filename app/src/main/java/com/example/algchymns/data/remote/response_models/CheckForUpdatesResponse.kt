package com.example.algchymns.data.remote.response_models

data class CheckForUpdatesResponse(
    val success: Boolean,
    val latestVersionCode: Int? = null,
    val downloadUrl: String? = null,
    val debug: Map<String, Any>? = null,
)