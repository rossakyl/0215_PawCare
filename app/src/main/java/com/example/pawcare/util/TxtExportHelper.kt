package com.example.pawcare.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.pawcare.data.model.rekam_medis.RekamMedisModel
import java.io.File

object TxtExportHelper {

    fun exportRekamMedisToTxt(context: Context, item: RekamMedisModel): Result<String> {
        val content = buildString {
            appendLine("==========================================")
            appendLine("       PAWCARE - REKAM MEDIS HEWAN        ")
            appendLine("==========================================")
            appendLine("ID Rekam Medis : #${item.id}")
            appendLine("ID Reservasi   : #${item.reservasi_id}")
            appendLine("Tanggal        : ${item.tanggal ?: "-"}")
            appendLine("Jam            : ${item.jam ?: "-"}")
            appendLine("Pemilik        : ${item.nama_pemilik ?: "-"}")
            appendLine("Nama Hewan     : ${item.nama_hewan ?: "-"} (${item.jenis_hewan ?: "-"})")
            appendLine("Layanan        : ${item.nama_layanan ?: "-"}")
            appendLine("------------------------------------------")
            appendLine("Diagnosa       : ${item.diagnosa}")
            appendLine("Tindakan       : ${item.tindakan}")
            appendLine("Resep Obat     : ${item.resep?.ifBlank { "-" } ?: "-"}")
            appendLine("Catatan Dokter : ${item.catatan?.ifBlank { "-" } ?: "-"}")
            appendLine("==========================================")
        }

        val fileName = "RekamMedis_${item.nama_hewan ?: "Hewan"}_${item.id}.txt"
            .replace("\\s+".toRegex(), "_")

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return Result.failure(Exception("Gagal membuat file di Downloads"))

                resolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray())
                }
                Result.success("Tersimpan di Downloads/$fileName")
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val file = File(downloadsDir, fileName)
                file.writeText(content)
                Result.success("Tersimpan di ${file.absolutePath}")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}