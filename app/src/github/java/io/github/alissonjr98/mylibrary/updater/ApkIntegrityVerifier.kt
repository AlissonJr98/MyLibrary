package io.github.alissonjr98.mylibrary.updater

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApkIntegrityVerifier @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * Verifica se o SHA-256 do APK baixado bate com o hash esperado
     * e se o packageName e a assinatura digital são idênticos aos do app instalado.
     */
    fun verify(apkFile: File, expectedSha256Content: String): Result<Unit> {
        val expectedHash = expectedSha256Content
            .trim()
            .split(Regex("\\s+"))
            .firstOrNull()
            ?.lowercase()
            .orEmpty()

        if (expectedHash.length != 64) {
            return Result.failure(IllegalStateException("Arquivo .sha256 inválido."))
        }

        val actualHash = sha256Of(apkFile)
        if (actualHash != expectedHash) {
            return Result.failure(SecurityException("Integridade do APK falhou (SHA-256 divergente)."))
        }

        val archiveInfo = getArchivePackageInfo(apkFile)
            ?: return Result.failure(IllegalStateException("Não foi possível ler o APK baixado."))

        if (archiveInfo.packageName != context.packageName) {
            return Result.failure(SecurityException("applicationId do APK não corresponde ao app instalado."))
        }

        val installedSigners = getInstalledSignerDigests()
        val archiveSigners = extractSignerDigests(archiveInfo)
        if (installedSigners.isEmpty() || installedSigners != archiveSigners) {
            return Result.failure(SecurityException("Assinatura digital do APK não corresponde à instalada."))
        }

        return Result.success(Unit)
    }

    private fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read = input.read(buffer)
            while (read != -1) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @Suppress("DEPRECATION")
    private fun getArchivePackageInfo(apkFile: File): PackageInfo? {
        val pm = context.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
                apkFile.absolutePath,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
        }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledSignerDigests(): Set<String> {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        }
        return extractSignerDigests(info)
    }

    @Suppress("DEPRECATION")
    private fun extractSignerDigests(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners
        } else {
            info.signatures
        } ?: return emptySet()

        return signatures.map { sig ->
            MessageDigest.getInstance("SHA-256")
                .digest(sig.toByteArray())
                .joinToString("") { "%02x".format(it) }
        }.toSet()
    }
}
