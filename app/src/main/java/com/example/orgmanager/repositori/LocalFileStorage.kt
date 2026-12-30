package com.example.orgmanager.repositori

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.example.orgmanager.modeldata.AbsensiDivisi
import com.example.orgmanager.modeldata.Event
import com.example.orgmanager.modeldata.NotulensiRapat
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LocalFileStorage {
    private const val DIR_NOTULENSI = "notulensi_lokal"
    private const val DIR_LAPORAN = "laporan_kegiatan"

    private fun getStorageDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NOTULENSI)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getLaporanDir(context: Context): File {
        val dir = File(context.filesDir, DIR_LAPORAN)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun copyUriToLocalFile(context: Context, sourceUri: Uri, fileName: String): String? {
        return try {
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val destFile = File(getStorageDir(context), "${System.currentTimeMillis()}_$safeName")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun resolveOrGenerateNotulensiFile(context: Context, item: NotulensiRapat): File {
        val uriOrPath = item.fileUri
        if (!uriOrPath.isNullOrBlank()) {
            val existing = File(uriOrPath)
            if (existing.exists() && existing.length() > 0L) {
                return existing
            }
            if (uriOrPath.startsWith("content://")) {
                val copied = copyUriToLocalFile(context, Uri.parse(uriOrPath), item.namaFileLampiran)
                if (copied != null) {
                    val copiedFile = File(copied)
                    if (copiedFile.exists() && copiedFile.length() > 0L) return copiedFile
                }
            }
        }
        return saveNotulensiPdfLocally(context, item)
    }

    fun saveNotulensiPdfLocally(context: Context, item: NotulensiRapat): File {
        val rawName = item.namaFileLampiran.ifBlank { "Notulensi_${item.id}.pdf" }
        val safeBase = rawName.replace(Regex("[^a-zA-Z0-9._-]"), "_").removeSuffix(".pdf")
        val file = File(getStorageDir(context), "${safeBase}_${item.id}.pdf")

        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        canvas.drawColor(Color.WHITE)

        val headerBgPaint = Paint().apply {
            color = Color.rgb(30, 58, 138)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerBgPaint)

        val headerTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val headerSubPaint = Paint().apply {
            color = Color.rgb(219, 234, 254)
            textSize = 11f
            isAntiAlias = true
        }
        canvas.drawText("SINERGI — NOTULENSI RAPAT RESMI", 40f, 44f, headerTitlePaint)
        canvas.drawText("Sistem Informasi & Manajemen Organisasi Mahasiswa", 40f, 68f, headerSubPaint)

        val labelPaint = Paint().apply {
            color = Color.rgb(82, 93, 112)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val valuePaint = Paint().apply {
            color = Color.rgb(24, 28, 36)
            textSize = 12f
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            color = Color.rgb(24, 28, 36)
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1.2f
        }

        var y = 135f
        for (line in wrapText(item.judulRapat, titlePaint, pageWidth - 80f)) {
            canvas.drawText(line, 40f, y, titlePaint)
            y += 22f
        }

        y += 8f
        canvas.drawText("Divisi Pelaksana : ${item.divisionName}", 40f, y, labelPaint)
        y += 18f
        canvas.drawText("Tanggal Rapat    : ${item.tanggal}", 40f, y, labelPaint)
        y += 18f
        canvas.drawText("Sekretaris       : ${item.namaSekretaris}", 40f, y, labelPaint)
        y += 18f
        canvas.drawText("Nama Berkas      : ${item.namaFileLampiran}", 40f, y, labelPaint)
        y += 16f

        canvas.drawLine(40f, y, (pageWidth - 40).toFloat(), y, dividerPaint)
        y += 26f

        canvas.drawText("Ringkasan Hasil Pembahasan & Keputusan:", 40f, y, labelPaint)
        y += 20f

        for (paragraph in item.isiNotulensi.split("\n")) {
            val wrapped = wrapText(paragraph, valuePaint, pageWidth - 80f)
            if (wrapped.isEmpty()) {
                y += 14f
            } else {
                for (line in wrapped) {
                    if (y > pageHeight - 60f) break
                    canvas.drawText(line, 40f, y, valuePaint)
                    y += 18f
                }
            }
        }

        pdfDocument.finishPage(page)
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return file
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.trim().split(Regex("\\s+"))
        if (words.isEmpty() || (words.size == 1 && words[0].isEmpty())) return emptyList()
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    fun renderPdfPages(file: File): List<Bitmap> {
        val bitmaps = mutableListOf<Bitmap>()
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(pfd)
            for (i in 0 until renderer.pageCount) {
                renderer.openPage(i).use { page ->
                    val targetWidth = 1080
                    val scale = targetWidth.toFloat() / page.width.coerceAtLeast(1)
                    val targetHeight = (page.height * scale).toInt().coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bmp)
                    canvas.drawColor(Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmaps.add(bmp)
                }
            }
        } catch (_: Exception) {
        } finally {
            try { renderer?.close() } catch (_: Exception) {}
            try { pfd?.close() } catch (_: Exception) {}
        }
        return bitmaps
    }

    fun decodeImageBitmap(file: File): Bitmap? {
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    fun saveNotulensiReportLocally(context: Context, item: NotulensiRapat): File {
        return saveNotulensiPdfLocally(context, item)
    }

    /**
     * FR-FILE-01 & FR-FILE-02: Membuat dan menyimpan berkas PDF rekap agenda kegiatan & presensi
     * bernama SINERGI_Laporan_Kegiatan_[Tanggal].pdf di Scoped Storage lokal perangkat.
     */
    fun exportLaporanKegiatanPdf(
        context: Context,
        events: List<Event>,
        absensiList: List<AbsensiDivisi>
    ): File {
        val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val displayDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date())
        val file = File(getLaporanDir(context), "SINERGI_Laporan_Kegiatan_${dateStamp}.pdf")

        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        canvas.drawColor(Color.WHITE)

        val headerBgPaint = Paint().apply {
            color = Color.rgb(30, 58, 138)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerBgPaint)

        val headerTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val headerSubPaint = Paint().apply {
            color = Color.rgb(219, 234, 254)
            textSize = 11f
            isAntiAlias = true
        }
        canvas.drawText("SINERGI — LAPORAN REKAP KEGIATAN & PRESENSI", 36f, 42f, headerTitlePaint)
        canvas.drawText("Dicetak pada: $displayDate WIB • Organisasi Mahasiswa UMY", 36f, 66f, headerSubPaint)

        val sectionPaint = Paint().apply {
            color = Color.rgb(30, 58, 138)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyBoldPaint = Paint().apply {
            color = Color.rgb(24, 28, 36)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10.5f
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }

        var y = 128f
        val hadirCount = absensiList.count { it.statusKehadiran == "HADIR" }
        val izinCount = absensiList.count { it.statusKehadiran == "IZIN" }
        val sakitCount = absensiList.count { it.statusKehadiran == "SAKIT" }
        val alphaCount = absensiList.count { it.statusKehadiran == "ALPHA" }

        canvas.drawText("1. Ringkasan Metrik Organisasi", 36f, y, sectionPaint)
        y += 20f
        canvas.drawText(
            "Total Agenda: ${events.size} | Presensi: Hadir $hadirCount, Izin $izinCount, Sakit $sakitCount, Alpha $alphaCount",
            36f,
            y,
            bodyPaint
        )
        y += 16f
        canvas.drawLine(36f, y, (pageWidth - 36).toFloat(), y, dividerPaint)
        y += 24f

        canvas.drawText("2. Daftar Agenda Kegiatan (${events.size})", 36f, y, sectionPaint)
        y += 20f

        if (events.isEmpty()) {
            canvas.drawText("Belum ada data agenda kegiatan.", 36f, y, bodyPaint)
            y += 20f
        } else {
            events.forEachIndexed { idx, ev ->
                if (y > pageHeight - 140f) return@forEachIndexed
                canvas.drawText("${idx + 1}. ${ev.title} [${ev.status}]", 36f, y, bodyBoldPaint)
                y += 15f
                canvas.drawText("    Tanggal: ${ev.date}  |  Lokasi: ${ev.location}", 36f, y, bodyPaint)
                y += 20f
            }
        }

        y += 6f
        canvas.drawLine(36f, y, (pageWidth - 36).toFloat(), y, dividerPaint)
        y += 24f

        if (y < pageHeight - 80f) {
            canvas.drawText("3. Rekapitulasi Presensi Kehadiran (${absensiList.size})", 36f, y, sectionPaint)
            y += 20f
            absensiList.take(12).forEachIndexed { idx, abs ->
                if (y > pageHeight - 40f) return@forEachIndexed
                canvas.drawText(
                    "${idx + 1}. ${abs.namaAnggota} (${abs.divisionName}) — ${abs.statusKehadiran} [${abs.jamPresensi}]",
                    36f,
                    y,
                    bodyPaint
                )
                y += 16f
            }
        }

        pdfDocument.finishPage(page)
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return file
    }

    fun readLocalText(pathOrUri: String): String? {
        return try {
            val file = File(pathOrUri)
            if (file.exists() && file.canRead() &&
                (file.extension.equals("txt", ignoreCase = true) ||
                    file.extension.equals("md", ignoreCase = true) ||
                    file.extension.equals("csv", ignoreCase = true))
            ) {
                file.readText(Charsets.UTF_8)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun openFile(context: Context, pathOrUri: String): Boolean {
        return try {
            val file = File(pathOrUri)
            val intentUri: Uri
            val mimeType: String
            if (file.exists()) {
                intentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val ext = file.extension.lowercase()
                mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
            } else {
                intentUri = Uri.parse(pathOrUri)
                mimeType = context.contentResolver.getType(intentUri) ?: "*/*"
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(intentUri, mimeType)
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
