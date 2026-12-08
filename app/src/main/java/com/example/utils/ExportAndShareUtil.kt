package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.IdeaProposalEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.cos
import kotlin.math.sin

data class ScoringCriterion(
    val name: String,
    val maxMarks: Int
)

data class ParticipantScoreRecord(
    val name: String,
    val type: String, // "Individual" or "Team"
    val marksByCriterion: Map<String, Int>,
    val remarks: String = ""
) {
    fun totalScore(): Int = marksByCriterion.values.sum()
}

object ExportAndShareUtil {

    private fun exportsDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    // --- 1. COMPETITION CSV EXPORT ---
    fun exportCompetitionCsv(
        context: Context,
        eventTitle: String,
        topicTitle: String,
        criteria: List<ScoringCriterion>,
        rankedRecords: List<ParticipantScoreRecord>
    ): File {
        val sb = StringBuilder()
        sb.appendLine("Event,\"${escapeCsv(eventTitle)}\"")
        sb.appendLine("Topic,\"${escapeCsv(topicTitle)}\"")
        sb.appendLine("Generated,\"${dateStamp()}\"")
        sb.appendLine()
        val header = listOf("Rank", "Participant/Team", "Type") +
            criteria.map { "${it.name} (/${it.maxMarks})" } +
            listOf("Total (/${criteria.sumOf { it.maxMarks }})", "Remarks")
        sb.appendLine(header.joinToString(",") { "\"${escapeCsv(it)}\"" })
        rankedRecords.forEachIndexed { idx, rec ->
            val row = listOf((idx + 1).toString(), rec.name, rec.type) +
                criteria.map { (rec.marksByCriterion[it.name] ?: 0).toString() } +
                listOf(rec.totalScore().toString(), rec.remarks)
            sb.appendLine(row.joinToString(",") { "\"${escapeCsv(it)}\"" })
        }
        val file = File(exportsDir(context), "GD_Results_${safeSlug(eventTitle)}.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    // --- 2. COMPETITION EXCEL (.xls SpreadsheetML) EXPORT ---
    fun exportCompetitionExcel(
        context: Context,
        eventTitle: String,
        topicTitle: String,
        criteria: List<ScoringCriterion>,
        rankedRecords: List<ParticipantScoreRecord>
    ): File {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.appendLine("""<?mso-application progid="Excel.Sheet"?>""")
        sb.appendLine("""<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet" xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet">""")
        sb.appendLine("""<Worksheet ss:Name="GD Results"><Table>""")
        fun rowXml(cells: List<String>) {
            sb.append("<Row>")
            cells.forEach { c ->
                sb.append("""<Cell><Data ss:Type="String">${escapeXml(c)}</Data></Cell>""")
            }
            sb.appendLine("</Row>")
        }
        rowXml(listOf("Viksit Bharat 2047 - Competition Result Sheet"))
        rowXml(listOf("Event", eventTitle))
        rowXml(listOf("Topic", topicTitle))
        rowXml(listOf("Date", dateStamp()))
        rowXml(emptyList())
        rowXml(
            listOf("Rank", "Name", "Type") +
                criteria.map { "${it.name} (/${it.maxMarks})" } +
                listOf("Total (/${criteria.sumOf { it.maxMarks }})", "Remarks")
        )
        rankedRecords.forEachIndexed { idx, rec ->
            rowXml(
                listOf((idx + 1).toString(), rec.name, rec.type) +
                    criteria.map { (rec.marksByCriterion[it.name] ?: 0).toString() } +
                    listOf(rec.totalScore().toString(), rec.remarks)
            )
        }
        sb.appendLine("</Table></Worksheet></Workbook>")
        val file = File(exportsDir(context), "GD_Results_${safeSlug(eventTitle)}.xls")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    // --- 3. PRINTABLE COMPETITION RESULT SHEET PDF ---
    fun exportCompetitionResultPdf(
        context: Context,
        eventTitle: String,
        topicTitle: String,
        moderator: String,
        judges: String,
        criteria: List<ScoringCriterion>,
        rankedRecords: List<ParticipantScoreRecord>
    ): File {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 portrait
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#102948") }
        val saffronPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E0631B") }
        val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#137A3D") }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1A2230")
            textSize = 11f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8EEF7")
            textSize = 10f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#102948")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        // Top tricolour accent + navy banner
        canvas.drawRect(0f, 0f, 595f, 8f, saffronPaint)
        canvas.drawRect(0f, 8f, 595f, 86f, navyPaint)
        canvas.drawRect(0f, 86f, 595f, 92f, greenPaint)
        canvas.drawText("VIKSIT BHARAT 2047 — RESULT SHEET", 36f, 44f, titlePaint)
        canvas.drawText("$eventTitle  •  ${dateStamp()}", 36f, 66f, headerSubPaint)

        var y = 120f
        canvas.drawText("Topic: ${topicTitle.take(78)}", 36f, y, boldPaint)
        y += 18f
        canvas.drawText("Moderator: $moderator   |   Judges: ${judges.ifBlank { "Panel" }}", 36f, y, textPaint)
        y += 22f

        val maxTotal = criteria.sumOf { it.maxMarks }
        canvas.drawText("Evaluation Rubric (Total $maxTotal Marks):", 36f, y, boldPaint)
        y += 16f
        val rubricLine = criteria.joinToString(" • ") { "${it.name} (${it.maxMarks})" }
        y = drawWrappedText(canvas, rubricLine, 36f, y, 520f, textPaint, 15f)
        y += 16f

        // Table Header
        val rowBg = Paint().apply { color = Color.parseColor("#EDF2F9") }
        canvas.drawRect(36f, y - 14f, 559f, y + 6f, rowBg)
        canvas.drawText("Rank", 44f, y, boldPaint)
        canvas.drawText("Participant / Team", 92f, y, boldPaint)
        canvas.drawText("Mode", 290f, y, boldPaint)
        canvas.drawText("Score", 370f, y, boldPaint)
        canvas.drawText("Remarks", 440f, y, boldPaint)
        y += 22f

        rankedRecords.take(22).forEachIndexed { idx, rec ->
            canvas.drawText("#${idx + 1}", 44f, y, boldPaint)
            canvas.drawText(rec.name.take(30), 92f, y, textPaint)
            canvas.drawText(rec.type, 290f, y, textPaint)
            canvas.drawText("${rec.totalScore()} / $maxTotal", 370f, y, boldPaint)
            canvas.drawText(rec.remarks.take(22), 440f, y, textPaint)
            y += 20f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = 9f
        }
        canvas.drawText(
            "Generated offline via Viksit Bharat 2047 – Vision & Dialogue (Independent Educational Platform)",
            36f,
            815f,
            footerPaint
        )

        pdf.finishPage(page)
        val file = File(exportsDir(context), "Result_Sheet_${safeSlug(eventTitle)}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    // --- 4. CUSTOMIZABLE PARTICIPATION / WINNER CERTIFICATE PDF ---
    fun exportCertificatePdf(
        context: Context,
        participantName: String,
        awardTitle: String,
        eventTitle: String,
        topicTitle: String,
        organizerName: String
    ): File {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create() // A4 landscape
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.parseColor("#FAF8F3") }
        canvas.drawRect(0f, 0f, 842f, 595f, bgPaint)

        val borderNavy = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#102948")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val borderSaffron = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E0631B")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        val borderGreen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#137A3D")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }

        canvas.drawRect(24f, 24f, 818f, 571f, borderNavy)
        canvas.drawRect(34f, 34f, 808f, 561f, borderSaffron)
        canvas.drawRect(40f, 40f, 802f, 555f, borderGreen)

        // Subtle decorative 24-spoke Chakra watermark
        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(22, 16, 41, 72)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        drawChakra(canvas, 421f, 305f, 130f, watermarkPaint)

        val centerHeader = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#102948")
            textAlign = Paint.Align.CENTER
            textSize = 30f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val awardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E0631B")
            textAlign = Paint.Align.CENTER
            textSize = 16f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#137A3D")
            textAlign = Paint.Align.CENTER
            textSize = 34f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2A3445")
            textAlign = Paint.Align.CENTER
            textSize = 14f
        }

        canvas.drawText("VIKSIT BHARAT 2047 — VISION & DIALOGUE", 421f, 110f, awardPaint)
        canvas.drawText("CERTIFICATE OF ${awardTitle.uppercase()}", 421f, 155f, centerHeader)
        canvas.drawText("This certificate is proudly presented to", 421f, 210f, bodyPaint)
        canvas.drawText(participantName, 421f, 265f, namePaint)
        canvas.drawText(
            "for outstanding participation and constructive dialogue during",
            421f,
            315f,
            bodyPaint
        )
        canvas.drawText(eventTitle, 421f, 345f, awardPaint)
        canvas.drawText("Topic: ${topicTitle.take(78)}", 421f, 380f, bodyPaint)
        canvas.drawText("Think Together  •  Discuss Together  •  Develop Together", 421f, 430f, bodyPaint)

        val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#102948")
            textSize = 12f
        }
        canvas.drawText("Date: ${dateStamp()}", 110f, 510f, signPaint)
        canvas.drawText("Organizer / Moderator: ${organizerName.ifBlank { "Event Committee" }}", 510f, 510f, signPaint)

        pdf.finishPage(page)
        val file = File(exportsDir(context), "Certificate_${safeSlug(participantName)}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    // --- 5. IDEA PROPOSAL PDF EXPORT ---
    fun exportIdeaPdf(context: Context, idea: IdeaProposalEntity): File {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val navy = Paint().apply { color = Color.parseColor("#102948") }
        val saffron = Paint().apply { color = Color.parseColor("#E0631B") }
        val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#102948")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#242E3F")
            textSize = 10.5f
        }

        canvas.drawRect(0f, 0f, 595f, 7f, saffron)
        canvas.drawRect(0f, 7f, 595f, 78f, navy)
        canvas.drawText("VIKSIT BHARAT 2047 — INNOVATION PROPOSAL", 36f, 38f, titleP)
        canvas.drawText("Sector: ${idea.sector}  •  ${dateStamp()}", 36f, 60f, Paint(bPaint).apply { color = Color.LTGRAY })

        var y = 104f
        val sections = listOf(
            "Title of the Idea" to idea.title,
            "Existing Problem" to idea.problem,
            "Proposed Solution" to idea.solution,
            "Implementation Methodology" to idea.methodology,
            "Estimated Resources & Cost" to idea.estimatedCost,
            "Expected Benefits" to idea.expectedBenefits,
            "Social & Environmental Impact" to idea.socialEnvImpact,
            "Implementation Timeline" to idea.timeline,
            "Contribution Towards Viksit Bharat 2047" to idea.visionContribution
        )
        for ((heading, body) in sections) {
            if (y > 790f) break
            canvas.drawText(heading, 36f, y, hPaint)
            y += 14f
            y = drawWrappedText(canvas, body.ifBlank { "—" }, 36f, y, 520f, bPaint, 13.5f)
            y += 10f
        }

        pdf.finishPage(page)
        val file = File(exportsDir(context), "Proposal_${safeSlug(idea.title)}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    // --- 6. IDEA PROPOSAL REAL OOXML .DOCX EXPORT ---
    fun exportIdeaDocx(context: Context, idea: IdeaProposalEntity): File {
        val file = File(exportsDir(context), "Proposal_${safeSlug(idea.title)}.docx")
        val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""

        val rels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

        fun para(text: String, bold: Boolean = false): String {
            val rPr = if (bold) "<w:rPr><w:b/></w:rPr>" else ""
            return "<w:p><w:r>$rPr<w:t xml:space=\"preserve\">${escapeXml(text)}</w:t></w:r></w:p>"
        }

        val sections = listOf(
            "Title of the Idea" to idea.title,
            "Development Sector" to idea.sector,
            "Existing Problem" to idea.problem,
            "Proposed Solution" to idea.solution,
            "Implementation Methodology" to idea.methodology,
            "Estimated Resources & Cost" to idea.estimatedCost,
            "Expected Benefits" to idea.expectedBenefits,
            "Social & Environmental Impact" to idea.socialEnvImpact,
            "Implementation Timeline" to idea.timeline,
            "Contribution Towards Viksit Bharat 2047" to idea.visionContribution
        )
        val bodyXml = buildString {
            append(para("VIKSIT BHARAT 2047 — DEVELOPMENT PROPOSAL", bold = true))
            append(para("Generated: ${dateStamp()} | Independent Educational Platform"))
            append(para(""))
            sections.forEach { (h, v) ->
                append(para(h, bold = true))
                append(para(v.ifBlank { "Not specified" }))
                append(para(""))
            }
        }
        val docXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>$bodyXml</w:body>
</w:document>"""

        ZipOutputStream(FileOutputStream(file)).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write(contentTypes.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write(rels.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("word/document.xml"))
            zip.write(docXml.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        return file
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        val words = text.split(Regex("\\s+"))
        var line = StringBuilder()
        for (word in words) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(test) <= maxWidth) {
                line = StringBuilder(test)
            } else {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
                line = StringBuilder(word)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += lineHeight
        }
        return y
    }

    private fun drawChakra(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        canvas.drawCircle(cx, cy, radius, paint)
        canvas.drawCircle(cx, cy, radius * 0.16f, paint)
        for (i in 0 until 24) {
            val rad = Math.toRadians(i * 15.0)
            val ex = cx + (radius * cos(rad)).toFloat()
            val ey = cy + (radius * sin(rad)).toFloat()
            canvas.drawLine(cx, cy, ex, ey, paint)
        }
    }

    private fun dateStamp(): String = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
    private fun safeSlug(s: String): String = s.replace(Regex("[^a-zA-Z0-9]+"), "_").take(28).ifEmpty { "export" }
    private fun escapeCsv(s: String): String = s.replace("\"", "\"\"")
    private fun escapeXml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
