package io.github.alissonjr98.mylibrary.domain.updater

data class UpdateInfo(
    val tagName: String,
    val versionName: String,
    val changelog: String,
    val apkUrl: String,
    val sha256Url: String,
    val apkSizeBytes: Long
)
