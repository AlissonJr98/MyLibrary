package io.github.alissonjr98.mylibrary.updater

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.StatFs
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.alissonjr98.mylibrary.BuildConfig
import io.github.alissonjr98.mylibrary.data.preferences.UpdatePreferences
import io.github.alissonjr98.mylibrary.domain.updater.AppUpdater
import io.github.alissonjr98.mylibrary.domain.updater.UpdateInfo
import io.github.alissonjr98.mylibrary.domain.updater.UpdateState
import io.github.alissonjr98.mylibrary.domain.updater.VersionComparator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GitHubAppUpdater @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: UpdatePreferences,
    private val verifier: ApkIntegrityVerifier,
    private val packageInstaller: ApkPackageInstaller
) : AppUpdater {

    override val channelName: String = "GitHub Releases"
    override val supportsManualCheck: Boolean = true

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    override val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override suspend fun checkForUpdates(force: Boolean) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            if (!force) {
                val lastCheck = preferences.getLastCheckMs()
                if (now - lastCheck < TWELVE_HOURS_MS) return@withContext
            }

            if (!hasInternetConnection()) {
                if (force) _state.value = UpdateState.Error("Sem conexão com a internet.")
                return@withContext
            }

            _state.value = UpdateState.Checking
            val url = "https://api.github.com/repos/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/releases/latest"
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "MyLibrary-Android/${BuildConfig.VERSION_NAME}")
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    when (response.code) {
                        404 -> {
                            preferences.setLastCheckMs(now)
                            _state.value = if (force) UpdateState.UpToDate else UpdateState.Idle
                            return@withContext
                        }
                        403, 429 -> {
                            if (force) {
                                _state.value = UpdateState.Error("Limite de requisições do GitHub atingido. Tente novamente mais tarde.")
                            } else {
                                _state.value = UpdateState.Idle
                            }
                            return@withContext
                        }
                    }

                    if (!response.isSuccessful) {
                        if (force) _state.value = UpdateState.Error("Erro ao verificar atualizações (HTTP ${response.code}).")
                        else _state.value = UpdateState.Idle
                        return@withContext
                    }

                    val body = response.body.string()
                    val release = json.decodeFromString<GitHubReleaseDto>(body)
                    preferences.setLastCheckMs(now)

                    val ignoredTag = preferences.getIgnoredTag()
                    if (!force && ignoredTag == release.tagName) {
                        _state.value = UpdateState.Idle
                        return@withContext
                    }

                    val remoteVersion = release.tagName.removePrefix("v").removePrefix("V")
                    if (!VersionComparator.isNewer(remoteVersion, BuildConfig.VERSION_NAME)) {
                        _state.value = if (force) UpdateState.UpToDate else UpdateState.Idle
                        return@withContext
                    }

                    val apkAsset = release.assets.firstOrNull { it.name.endsWith(".apk") }
                    val shaAsset = release.assets.firstOrNull { it.name.endsWith(".sha256") }
                    if (apkAsset == null || shaAsset == null) {
                        if (force) _state.value = UpdateState.Error("Release incompleta (APK ou .sha256 ausente).")
                        else _state.value = UpdateState.Idle
                        return@withContext
                    }

                    _state.value = UpdateState.Available(
                        UpdateInfo(
                            tagName = release.tagName,
                            versionName = remoteVersion,
                            changelog = release.body.orEmpty(),
                            apkUrl = apkAsset.downloadUrl,
                            sha256Url = shaAsset.downloadUrl,
                            apkSizeBytes = apkAsset.size
                        )
                    )
                }
            } catch (e: Exception) {
                if (force) {
                    _state.value = UpdateState.Error("Falha ao verificar atualizações: ${e.localizedMessage ?: "erro de rede"}")
                } else {
                    _state.value = UpdateState.Idle
                }
            }
        }
    }

    override suspend fun downloadAndInstall(info: UpdateInfo) {
        withContext(Dispatchers.IO) {
            if (!packageInstaller.canInstallPackages()) {
                _state.value = UpdateState.NeedsInstallPermission
                return@withContext
            }

            if (preferences.isWifiOnly() && !isOnWifi()) {
                _state.value = UpdateState.Error("Download configurado apenas para Wi-Fi.")
                return@withContext
            }

            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            if (!hasEnoughSpace(updatesDir, info.apkSizeBytes)) {
                _state.value = UpdateState.Error("Espaço insuficiente para baixar a atualização.")
                return@withContext
            }

            val apkFile = File(updatesDir, "update-${info.versionName}.apk")
            try {
                downloadWithResume(info.apkUrl, apkFile, info)
                _state.value = UpdateState.Verifying

                val shaContent = fetchText(info.sha256Url)
                val verifyResult = verifier.verify(apkFile, shaContent)
                if (verifyResult.isFailure) {
                    apkFile.delete()
                    _state.value = UpdateState.Error(
                        verifyResult.exceptionOrNull()?.message ?: "Falha na verificação de integridade."
                    )
                    return@withContext
                }

                _state.value = UpdateState.Installing
                packageInstaller.installApk(apkFile)
                _state.value = UpdateState.Idle
            } catch (e: Exception) {
                _state.value = UpdateState.Error("Erro no download/instalação: ${e.localizedMessage ?: "tente novamente"}")
            }
        }
    }

    override suspend fun ignoreVersion(tagName: String) {
        preferences.setIgnoredTag(tagName)
        _state.value = UpdateState.Idle
    }

    override fun openInstallPermissionSettings() {
        packageInstaller.openInstallPermissionSettings()
    }

    override fun dismiss() {
        _state.value = UpdateState.Idle
    }

    private fun downloadWithResume(url: String, target: File, info: UpdateInfo) {
        val existingBytes = if (target.exists()) target.length() else 0L
        val requestBuilder = Request.Builder().url(url)
        if (existingBytes > 0L) {
            requestBuilder.header("Range", "bytes=$existingBytes-")
        }

        client.newCall(requestBuilder.build()).execute().use { response ->
            val isResuming = response.code == 206
            if (!response.isSuccessful && response.code != 206) {
                throw IOException("HTTP ${response.code}")
            }

            val body = response.body
            val totalBytes = if (isResuming) {
                existingBytes + body.contentLength()
            } else {
                body.contentLength().takeIf { it > 0 } ?: info.apkSizeBytes
            }

            var downloaded = if (isResuming) existingBytes else 0L
            FileOutputStream(target, isResuming).use { out ->
                body.byteStream().use { input ->
                    val buffer = ByteArray(8192)
                    var read = input.read(buffer)
                    while (read != -1) {
                        out.write(buffer, 0, read)
                        downloaded += read
                        val progress = if (totalBytes > 0) downloaded.toFloat() / totalBytes else 0f
                        _state.value = UpdateState.Downloading(progress, info)
                        read = input.read(buffer)
                    }
                }
            }
        }
    }

    private fun fetchText(url: String): String {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Erro ao baixar .sha256 (HTTP ${response.code})")
            return response.body.string()
        }
    }

    private fun hasInternetConnection(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun isOnWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun hasEnoughSpace(dir: File, requiredBytes: Long): Boolean {
        if (requiredBytes <= 0L) return true
        val stat = StatFs(dir.absolutePath)
        return stat.availableBytes > requiredBytes * 2
    }

    companion object {
        private const val TWELVE_HOURS_MS = 12L * 60L * 60L * 1000L
    }
}
