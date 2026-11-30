package com.example.storage.media

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.domain.CheckItemStatus
import com.example.domain.DamageSeverity
import com.example.domain.InspectionStatus
import com.example.domain.MaterialType
import com.example.storage.local.InspectionWithDetails
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MediaAndDriveHelper(private val context: Context) {

    data class CopiedDocument(
        val localPath: String,
        val fileName: String,
        val mimeType: String
    )

    private val authority: String
        get() = "${context.packageName}.fileprovider"

    private val damagePhotosDir: File
        get() = File(context.filesDir, "damage_photos").apply { mkdirs() }

    private val certificatesDir: File
        get() = File(context.filesDir, "certificates").apply { mkdirs() }

    private val reportsDir: File
        get() = File(context.filesDir, "reports").apply { mkdirs() }

    private val cameraCacheDir: File
        get() = File(context.cacheDir, "camera").apply { mkdirs() }

    fun createCameraCaptureFile(): Pair<File, Uri> {
        val tempFile = createCameraXTempFile()
        val uri = FileProvider.getUriForFile(context, authority, tempFile)
        return tempFile to uri
    }

    fun createCameraXTempFile(): File {
        val fileName = "camx_${System.currentTimeMillis()}_${shortUuid()}.jpg"
        return File(cameraCacheDir, fileName)
    }

    fun discardTempCameraFile(tempFile: File?) {
        if (tempFile != null && tempFile.exists() && isInsideDirectory(tempFile, cameraCacheDir)) {
            runCatching { tempFile.delete() }
        }
    }

    fun persistCapturedPhoto(tempFile: File): String? = runCatching {
        if (!tempFile.exists() || tempFile.length() <= 0L) return null
        if (!isInsideDirectory(tempFile, cameraCacheDir)) return null
        val destFile = File(damagePhotosDir, "dano_${System.currentTimeMillis()}_${shortUuid()}.jpg")
        tempFile.copyTo(destFile, overwrite = true)
        tempFile.delete()
        destFile.absolutePath
    }.getOrNull()

    fun copyPickedPhotoToInternal(sourceUri: Uri): String? = runCatching {
        val mime = context.contentResolver.getType(sourceUri) ?: "image/jpeg"
        val ext = when {
            mime.contains("png", ignoreCase = true) -> "png"
            mime.contains("webp", ignoreCase = true) -> "webp"
            else -> "jpg"
        }
        val destFile = File(damagePhotosDir, "dano_${System.currentTimeMillis()}_${shortUuid()}.$ext")
        copyUriToFile(sourceUri, destFile, MAX_PHOTO_BYTES)
        destFile.absolutePath
    }.getOrNull()

    fun copyCertificateToInternal(sourceUri: Uri): CopiedDocument? = runCatching {
        val mimeType = context.contentResolver.getType(sourceUri) ?: "application/pdf"
        val rawName = queryDisplayName(sourceUri) ?: "certificado_${shortUuid()}"
        val sanitized = sanitizeFileName(rawName, mimeType)
        val storedFileName = "${System.currentTimeMillis()}_$sanitized"
        val destFile = File(certificatesDir, storedFileName)
        if (!isInsideDirectory(destFile, certificatesDir)) return null
        copyUriToFile(sourceUri, destFile, MAX_DOCUMENT_BYTES)
        CopiedDocument(
            localPath = destFile.absolutePath,
            fileName = sanitized,
            mimeType = mimeType
        )
    }.getOrNull()

    fun writeLocalFileToUri(localPath: String, destinationUri: Uri): Boolean = runCatching {
        val sourceFile = resolveAllowedLocalFile(localPath) ?: return false
        context.contentResolver.openOutputStream(destinationUri)?.use { out ->
            sourceFile.inputStream().use { input ->
                input.copyTo(out)
            }
            out.flush()
            true
        } ?: false
    }.getOrDefault(false)

    fun generateInspectionReportFile(details: InspectionWithDetails): CopiedDocument? = runCatching {
        val eq = details.equipment
        val insp = details.inspection
        val type = MaterialType.fromName(eq.materialType)
        val verdict = InspectionStatus.fromName(insp.overallResult)
        val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR"))
        val shortFmt = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))

        val content = buildString {
            appendLine("============================================================")
            appendLine("  ICACHECK - DOSSIE DE INSPECAO E RASTREABILIDADE")
            appendLine("============================================================")
            appendLine("Codigo de Rastreio : ${insp.trackingCode}")
            appendLine("Data / Hora        : ${dateFmt.format(Date(insp.inspectedAt))}")
            appendLine("Veredito Final     : ${verdict.displayName.uppercase(Locale.ROOT)}")
            appendLine("Proxima Inspecao   : ${insp.nextDueAt?.let { shortFmt.format(Date(it)) } ?: "BLOQUEADO / INTERDITADO"}")
            appendLine("Inspetor           : ${insp.inspectorName}")
            appendLine("Local / Obra       : ${insp.location.ifBlank { "-" }}")
            appendLine()
            appendLine("--- IDENTIFICACAO DO MATERIAL ---")
            appendLine("TAG                : ${eq.tagCode}")
            appendLine("Descricao          : ${eq.name}")
            appendLine("Tipo / Categoria   : ${type.displayName} (${type.category.displayName})")
            appendLine("Norma Referencia   : ${type.normReference}")
            appendLine("Capacidade Nominal : ${eq.capacityLabel}")
            appendLine("N. Serie / Lote    : ${eq.serialNumber.ifBlank { "-" }}")
            appendLine("Fabricante         : ${eq.manufacturer.ifBlank { "-" }}")
            appendLine("N. Certificado     : ${eq.certificateNumber.ifBlank { "-" }}")
            if (!eq.certificateDriveLink.isNullOrBlank()) {
                appendLine("Link Google Drive  : ${eq.certificateDriveLink}")
            }
            appendLine()
            appendLine("--- RESUMO DO CHECKLIST ---")
            appendLine("Conformes          : ${insp.passedCount}")
            appendLine("Nao Conformes      : ${insp.failedCount} (Criticos: ${insp.criticalFailuresCount})")
            appendLine("Nao Aplicaveis     : ${insp.naCount}")
            appendLine()
            appendLine("--- CRITERIOS VERIFICADOS ---")
            details.checkItems.forEachIndexed { index, item ->
                val statusLabel = CheckItemStatus.fromName(item.status).displayName
                val crit = if (item.isCritical) " [CRITICO]" else ""
                appendLine("${(index + 1).toString().padStart(2, '0')}. ${item.title}$crit")
                appendLine("    Status: $statusLabel")
                if (item.measuredValue.isNotBlank()) {
                    appendLine("    Medicao: ${item.measuredValue} ${item.measurementUnit}".trim())
                }
                if (item.observation.isNotBlank()) {
                    appendLine("    Observacao: ${item.observation}")
                }
            }
            appendLine()
            if (details.damagePhotos.isNotEmpty()) {
                appendLine("--- REGISTRO DE FOTOS DE DANOS (${details.damagePhotos.size}) ---")
                details.damagePhotos.forEachIndexed { idx, photo ->
                    val sev = DamageSeverity.fromName(photo.severity).displayName
                    appendLine("${idx + 1}. [$sev] ${photo.checkItemLabel.ifBlank { "Registro geral" }}")
                    if (photo.caption.isNotBlank()) {
                        appendLine("   Descricao: ${photo.caption}")
                    }
                }
                appendLine()
            }
            if (insp.generalNotes.isNotBlank()) {
                appendLine("--- OBSERVACOES GERAIS ---")
                appendLine(insp.generalNotes)
                appendLine()
            }
            appendLine("============================================================")
        }

        val safeTag = eq.tagCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val fileName = "${insp.trackingCode}_${safeTag}.txt"
        val reportFile = File(reportsDir, fileName)
        FileOutputStream(reportFile).use { fos ->
            fos.write(content.toByteArray(Charsets.UTF_8))
        }

        CopiedDocument(
            localPath = reportFile.absolutePath,
            fileName = fileName,
            mimeType = "text/plain"
        )
    }.getOrNull()

    fun createShareToGoogleDriveIntent(
        localPath: String,
        mimeType: String,
        subject: String
    ): Intent? {
        val file = resolveAllowedLocalFile(localPath) ?: return null
        val contentUri = FileProvider.getUriForFile(context, authority, file)
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType.ifBlank { "*/*" }
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TITLE, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val driveIntent = Intent(baseIntent).setPackage(GOOGLE_DRIVE_PACKAGE)
        val hasDriveApp = context.packageManager.resolveActivity(
            driveIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        ) != null

        return if (hasDriveApp) {
            driveIntent
        } else {
            Intent.createChooser(baseIntent, "Enviar documento para o Google Drive")
        }
    }

    fun isSafeExternalUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return false
        val parsed = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
        val scheme = parsed.scheme?.lowercase(Locale.ROOT)
        val host = parsed.host?.lowercase(Locale.ROOT)
        return scheme == "https" && !host.isNullOrBlank()
    }

    private fun resolveAllowedLocalFile(localPath: String): File? {
        val file = File(localPath)
        if (!file.exists() || !file.isFile) return null
        val allowed = isInsideDirectory(file, damagePhotosDir) ||
            isInsideDirectory(file, certificatesDir) ||
            isInsideDirectory(file, reportsDir)
        return if (allowed) file else null
    }

    private fun isInsideDirectory(file: File, baseDir: File): Boolean {
        val canonicalBase = runCatching { baseDir.canonicalPath }.getOrNull() ?: return false
        val canonicalFile = runCatching { file.canonicalPath }.getOrNull() ?: return false
        return canonicalFile.startsWith(canonicalBase + File.separator)
    }

    private fun copyUriToFile(sourceUri: Uri, destFile: File, maxBytes: Long) {
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var totalRead = 0L
                while (true) {
                    val count = input.read(buffer)
                    if (count <= 0) break
                    totalRead += count
                    if (totalRead > maxBytes) {
                        destFile.delete()
                        error("Arquivo excede o limite máximo permitido.")
                    }
                    output.write(buffer, 0, count)
                }
                output.flush()
            }
        } ?: error("Não foi possível ler o arquivo selecionado.")
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
    }

    private fun sanitizeFileName(rawName: String, mimeType: String): String {
        val baseOnly = rawName.substringAfterLast('/').substringAfterLast('\\')
        val cleaned = baseOnly
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('.')
            .take(80)
            .ifBlank { "certificado_${shortUuid()}" }
        return if (cleaned.contains('.')) {
            cleaned
        } else {
            val ext = when {
                mimeType.contains("pdf", ignoreCase = true) -> "pdf"
                mimeType.contains("png", ignoreCase = true) -> "png"
                mimeType.contains("jpeg", ignoreCase = true) || mimeType.contains("jpg", ignoreCase = true) -> "jpg"
                else -> "bin"
            }
            "$cleaned.$ext"
        }
    }

    private fun shortUuid(): String =
        UUID.randomUUID().toString().replace("-", "").take(8)

    companion object {
        private const val GOOGLE_DRIVE_PACKAGE = "com.google.android.apps.docs"
        private const val MAX_PHOTO_BYTES = 15L * 1024L * 1024L
        private const val MAX_DOCUMENT_BYTES = 25L * 1024L * 1024L
    }
}
