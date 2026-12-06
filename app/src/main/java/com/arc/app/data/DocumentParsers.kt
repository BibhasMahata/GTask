package com.arc.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.arc.app.domain.ParsedDayDraft
import com.arc.app.domain.ParsedMonthDraft
import com.arc.app.domain.ParsedRoadmapDraft
import com.arc.app.domain.ParsedWeekDraft
import com.arc.app.domain.RawDocumentBlock
import com.arc.app.security.BoundedInputStream
import com.arc.app.security.SafeDocumentLimits
import com.arc.app.security.SafeUriLauncher
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.StringReader
import java.net.HttpURLConnection
import java.util.Locale
import java.util.zip.ZipInputStream
import javax.xml.parsers.SAXParserFactory

/**
 * Hardened DOCX extractor:
 * - Enforces MAX_ZIP_ENTRIES & MAX_DOCX_XML_BYTES against Zip Bombs
 * - Disables DTD / external entity resolution against XXE
 */
class DocxExtractor {
    fun extractBlocks(inputStream: InputStream): List<RawDocumentBlock> {
        ZipInputStream(BoundedInputStream(inputStream, SafeDocumentLimits.MAX_INPUT_FILE_BYTES)).use { zip ->
            var entryCount = 0
            var entry = zip.nextEntry
            while (entry != null) {
                entryCount++
                if (entryCount > SafeDocumentLimits.MAX_ZIP_ENTRIES) {
                    throw IOException("DOCX archive contains too many entries.")
                }
                if (entry.name == "word/document.xml") {
                    return parseDocumentXml(BoundedInputStream(zip, SafeDocumentLimits.MAX_DOCX_XML_BYTES))
                }
                entry = zip.nextEntry
            }
        }
        return emptyList()
    }

    private fun parseDocumentXml(xmlStream: InputStream): List<RawDocumentBlock> {
        val blocks = mutableListOf<RawDocumentBlock>()
        val factory = SAXParserFactory.newInstance().apply {
            isNamespaceAware = true
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            runCatching { setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
        }
        val parser = factory.newSAXParser()
        parser.parse(xmlStream, object : DefaultHandler() {
            private var inParagraph = false
            private var inTable = false
            private var inTableRow = false
            private var inTableCell = false
            private var inTextRun = false
            private var isHeading = false
            private val pBuf = StringBuilder()
            private val cBuf = StringBuilder()
            private val rowCells = mutableListOf<String>()

            override fun resolveEntity(publicId: String?, systemId: String?): InputSource =
                InputSource(StringReader(""))

            private fun local(localName: String, qName: String): String =
                localName.ifEmpty { qName.substringAfter(':') }

            override fun startElement(uri: String?, localName: String, qName: String, attributes: Attributes) {
                when (local(localName, qName)) {
                    "tbl" -> inTable = true
                    "tr" -> if (inTable) { inTableRow = true; rowCells.clear() }
                    "tc" -> if (inTableRow) { inTableCell = true; cBuf.clear() }
                    "p" -> { inParagraph = true; isHeading = false; pBuf.clear() }
                    "t" -> if (inParagraph) inTextRun = true
                    "pStyle" -> if (inParagraph) {
                        val v = attributes.getValue("http://schemas.openxmlformats.org/wordprocessingml/2006/main", "val")
                            ?: attributes.getValue("w:val") ?: attributes.getValue("val")
                        if (v != null && v.contains("Heading", ignoreCase = true)) isHeading = true
                    }
                    "br", "tab" -> {
                        if (inTableCell) cBuf.append(' ') else if (inParagraph) pBuf.append('\n')
                    }
                }
            }

            override fun characters(ch: CharArray, start: Int, length: Int) {
                if (!inParagraph || !inTextRun || blocks.size > 50_000) return
                val part = String(ch, start, length)
                if (inTableCell) cBuf.append(part) else pBuf.append(part)
            }

            override fun endElement(uri: String?, localName: String, qName: String) {
                when (local(localName, qName)) {
                    "t" -> inTextRun = false
                    "p" -> {
                        if (inTableCell) {
                            if (cBuf.isNotEmpty() && !cBuf.endsWith(" ")) cBuf.append(' ')
                        } else {
                            val txt = pBuf.toString().trim()
                            if (txt.isNotEmpty()) blocks.add(RawDocumentBlock.Paragraph(txt, isHeading))
                        }
                        inParagraph = false; inTextRun = false
                    }
                    "tc" -> if (inTableCell) {
                        rowCells.add(cBuf.toString().trim())
                        inTableCell = false
                    }
                    "tr" -> if (inTableRow) {
                        if (rowCells.any { it.isNotBlank() }) blocks.add(RawDocumentBlock.TableRow(rowCells.toList()))
                        inTableRow = false
                    }
                    "tbl" -> inTable = false
                }
            }
        })
        return blocks
    }
}

class PdfExtractor(private val context: Context) {
    fun extractBlocks(inputStream: InputStream): List<RawDocumentBlock> {
        PDFBoxResourceLoader.init(context.applicationContext)
        return PDDocument.load(BoundedInputStream(inputStream, SafeDocumentLimits.MAX_INPUT_FILE_BYTES)).use { doc ->
            val stripper = PDFTextStripper().apply {
                startPage = 1
                endPage = minOf(doc.numberOfPages, SafeDocumentLimits.MAX_PDF_PAGES)
            }
            val raw = stripper.getText(doc) ?: ""
            raw.lines().mapNotNull { line ->
                val t = line.trim()
                if (t.isEmpty()) null else RawDocumentBlock.Paragraph(t, false)
            }
        }
    }
}

class AndroidDocumentExtractor(
    private val context: Context,
    private val docxExtractor: DocxExtractor = DocxExtractor(),
    private val pdfExtractor: PdfExtractor = PdfExtractor(context)
) {
    data class ExtractedDoc(val fileName: String, val blocks: List<RawDocumentBlock>)

    suspend fun extractFromUri(uri: Uri): Result<ExtractedDoc> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            var name = "roadmap.txt"
            var sizeBytes = -1L
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val ni = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (ni >= 0) c.getString(ni)?.takeIf { it.isNotBlank() }?.let { name = it }
                    val si = c.getColumnIndex(OpenableColumns.SIZE)
                    if (si >= 0 && !c.isNull(si)) sizeBytes = c.getLong(si)
                }
            }
            if (sizeBytes > SafeDocumentLimits.MAX_INPUT_FILE_BYTES) {
                throw IOException("File is larger than the 15 MB safety limit.")
            }

            val mime = (resolver.getType(uri) ?: "").lowercase(Locale.ROOT)
            val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
            val stream = resolver.openInputStream(uri) ?: throw IOException("Unable to open document.")
            val blocks = stream.use { input ->
                when {
                    ext == "docx" || mime.contains("wordprocessingml") -> docxExtractor.extractBlocks(input)
                    ext == "pdf" || mime == "application/pdf" -> pdfExtractor.extractBlocks(input)
                    else -> extractPlainText(BoundedInputStream(input, SafeDocumentLimits.MAX_TEXT_BYTES))
                }
            }
            if (blocks.isEmpty()) throw IOException("No readable schedule text found in $name.")
            ExtractedDoc(name, blocks)
        }
    }

    fun extractFromPastedText(text: String): List<RawDocumentBlock> =
        extractLines(text.take(SafeDocumentLimits.MAX_TEXT_BYTES.toInt()).lines())

    private fun extractPlainText(stream: InputStream): List<RawDocumentBlock> {
        val text = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        return extractLines(text.lines())
    }

    private fun extractLines(lines: List<String>): List<RawDocumentBlock> {
        val out = mutableListOf<RawDocumentBlock>()
        for (raw in lines) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("|") && line.endsWith("|") && line.count { it == '|' } >= 2) {
                val cells = line.trim('|').split('|').map { it.trim() }
                val isSep = cells.all { cell -> cell.all { it == '-' || it == ':' || it == ' ' } }
                if (!isSep) out.add(RawDocumentBlock.TableRow(cells))
            } else {
                out.add(RawDocumentBlock.Paragraph(line.trimStart('#').trim(), line.startsWith("#")))
            }
        }
        return out
    }
}

class RoadmapStructureParser {
    private val monthRx = Regex("^(?:month|phase|module)\\s*(\\d+)?[:.\\-–—\\s]*(.*)$", RegexOption.IGNORE_CASE)
    private val weekRx = Regex("^week\\s*(\\d+)?[:.\\-–—\\s]*(.*)$", RegexOption.IGNORE_CASE)
    private val dayRx = Regex("^(?:day\\s*(\\d+)|mon(?:day)?|tue(?:sday)?|wed(?:nesday)?|thu(?:rsday)?|fri(?:day)?|sat(?:urday)?|sun(?:day)?)[:.\\-–—\\s]+(.+)$", RegexOption.IGNORE_CASE)
    private val urlRx = Regex("https?://[^\\s)\\]>]+")

    fun parse(fileName: String, blocks: List<RawDocumentBlock>): ParsedRoadmapDraft {
        val cleanTitle = fileName.substringBeforeLast('.').replace('_', ' ').replace('-', ' ').trim().ifBlank { "My Study Plan" }
        val months = mutableListOf<ParsedMonthDraft>()

        var curMonthNum = 1
        var curMonthTitle = "Month 1"
        var curObjective = ""
        val curWeeks = mutableListOf<ParsedWeekDraft>()
        val curDays = mutableListOf<ParsedDayDraft>()
        var curWeekNum = 1
        var curWeekTitle = "Week 1"
        val curGoals = mutableListOf<String>()
        val curChecks = mutableListOf<String>()
        val curRes = mutableListOf<Pair<String, String>>()
        val curRaw = StringBuilder()

        fun flushWeek() {
            if (curDays.isNotEmpty()) {
                curWeeks.add(ParsedWeekDraft(curWeekNum, curWeekTitle, curDays.toList()))
                curDays.clear()
            }
        }

        fun flushMonth() {
            flushWeek()
            if (curWeeks.isNotEmpty() || curGoals.isNotEmpty() || curChecks.isNotEmpty()) {
                months.add(
                    ParsedMonthDraft(
                        monthNumber = curMonthNum,
                        title = curMonthTitle,
                        objective = curObjective,
                        rawSectionText = curRaw.toString().take(6000),
                        weeks = curWeeks.toList(),
                        goals = curGoals.toList(),
                        checks = curChecks.toList(),
                        resources = curRes.toList(),
                        lowConfidence = curWeeks.sumOf { it.days.size } < 2
                    )
                )
                curWeeks.clear(); curGoals.clear(); curChecks.clear(); curRes.clear(); curRaw.clear(); curObjective = ""
            }
        }

        for (b in blocks) {
            when (b) {
                is RawDocumentBlock.TableRow -> {
                    val cells = b.cells
                    curRaw.appendLine(cells.joinToString(" | "))
                    if (cells.size >= 2) {
                        val first = cells[0].lowercase(Locale.ROOT)
                        if (first.contains("day") && cells[1].lowercase(Locale.ROOT).contains("topic")) continue
                        val topic = cells.getOrNull(1)?.trim().orEmpty()
                        val practice = cells.getOrNull(2)?.trim().orEmpty()
                        if (topic.isNotBlank()) {
                            curDays.add(ParsedDayDraft(curDays.size + 1, topic, practice))
                        }
                    }
                }
                is RawDocumentBlock.Paragraph -> {
                    val text = b.text
                    curRaw.appendLine(text)
                    val mMatch = monthRx.matchEntire(text)
                    val wMatch = weekRx.matchEntire(text)
                    val dMatch = dayRx.matchEntire(text)
                    val urlMatch = urlRx.find(text)

                    when {
                        mMatch != null && text.length < 90 -> {
                            flushMonth()
                            curMonthNum = mMatch.groupValues[1].toIntOrNull() ?: (months.size + 1)
                            val rest = mMatch.groupValues[2].trim()
                            curMonthTitle = if (rest.isNotBlank()) "Month $curMonthNum · $rest" else "Month $curMonthNum"
                            curWeekNum = 1; curWeekTitle = "Week 1"
                        }
                        wMatch != null && text.length < 90 -> {
                            flushWeek()
                            curWeekNum = wMatch.groupValues[1].toIntOrNull() ?: (curWeeks.size + 1)
                            val rest = wMatch.groupValues[2].trim()
                            curWeekTitle = if (rest.isNotBlank()) "Week $curWeekNum · $rest" else "Week $curWeekNum"
                        }
                        dMatch != null -> {
                            val rest = dMatch.groupValues[2].trim()
                            val parts = rest.split("—", " - ", "|", limit = 2)
                            curDays.add(ParsedDayDraft(curDays.size + 1, parts[0].trim(), parts.getOrNull(1)?.trim().orEmpty()))
                        }
                        urlMatch != null && SafeUriLauncher.isSafeWebUrl(urlMatch.value) -> {
                            val label = text.replace(urlMatch.value, "").trim(' ', '-', ':', '•').ifBlank { urlMatch.value }
                            curRes.add(label to urlMatch.value)
                        }
                        text.startsWith("Goal:", true) || text.startsWith("Deliverable:", true) -> {
                            curGoals.add(text.substringAfter(':').trim())
                        }
                        text.endsWith("?") && text.length in 10..140 -> {
                            curChecks.add(text)
                        }
                        text.startsWith("Objective:", true) -> {
                            curObjective = text.substringAfter(':').trim()
                        }
                        text.startsWith("- ") || text.startsWith("• ") -> {
                            val clean = text.drop(2).trim()
                            if (clean.length in 4..120) curDays.add(ParsedDayDraft(curDays.size + 1, clean))
                        }
                    }
                }
            }
        }
        flushMonth()

        if (months.isEmpty()) {
            val fallbackDays = blocks.filterIsInstance<RawDocumentBlock.Paragraph>()
                .map { it.text }.filter { it.length in 4..110 }.take(14)
                .mapIndexed { idx, line -> ParsedDayDraft(idx + 1, line) }
            months.add(
                ParsedMonthDraft(
                    monthNumber = 1,
                    title = "Month 1",
                    rawSectionText = blocks.take(40).joinToString("\n") {
                        when (it) {
                            is RawDocumentBlock.Paragraph -> it.text
                            is RawDocumentBlock.TableRow -> it.cells.joinToString(" | ")
                        }
                    },
                    weeks = listOf(ParsedWeekDraft(1, "Week 1", fallbackDays.ifEmpty { listOf(ParsedDayDraft(1, "Study topic 1")) })),
                    lowConfidence = true
                )
            )
        }
        val totalDays = months.sumOf { m -> m.weeks.sumOf { it.days.size } }
        val conf = if (months.any { it.lowConfidence }) 58 else minOf(96, 70 + totalDays * 2)
        return ParsedRoadmapDraft(cleanTitle, fileName, conf, months)
    }
}

/**
 * Hardened optional AI fallback parser:
 * - Enforces HTTPS only and rejects private/loopback IPs (SSRF protection)
 * - Disables redirects, caps response at 512 KB, always disconnects in finally
 */
class Tier2AiParserClient {
    suspend fun fixMonthWithAi(
        monthDraft: ParsedMonthDraft,
        apiKey: String,
        endpointUrl: String,
        modelName: String
    ): Result<ParsedMonthDraft> = withContext(Dispatchers.IO) {
        runCatching {
            if (apiKey.isBlank()) throw IllegalArgumentException("Add an API key in Settings → AI Import first.")
            val urlStr = endpointUrl.trim().ifBlank { "https://api.openai.com/v1/chat/completions" }
            val validatedUri = SafeUriLauncher.validateHttpsEndpoint(urlStr)

            val prompt = buildString {
                appendLine("Extract schedule rows from this roadmap section into a JSON array.")
                appendLine("Return ONLY valid JSON array matching schema:")
                appendLine("""[{"week":1,"day":1,"topic":"string","assignment":"string"}]""")
                appendLine("\nSection text:\n${monthDraft.rawSectionText.ifBlank { monthDraft.title }.take(6000)}")
            }
            val payload = JSONObject().apply {
                put("model", modelName.trim().ifBlank { "gpt-4o-mini" })
                put("temperature", 0.1)
                put("messages", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                }))
            }.toString()

            val conn = (validatedUri.toURL().openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
            }
            try {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = if (stream != null) {
                    BufferedReader(InputStreamReader(BoundedInputStream(stream, SafeDocumentLimits.MAX_AI_RESPONSE_BYTES), Charsets.UTF_8)).use { it.readText() }
                } else ""
                if (code !in 200..299) {
                    throw IllegalStateException("AI endpoint returned HTTP $code. Check your HTTPS URL, model, and API key.")
                }
                val content = JSONObject(body)
                    .getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").getString("content")
                    .trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()

                val arr = JSONArray(content)
                val byWeek = linkedMapOf<Int, MutableList<ParsedDayDraft>>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val w = obj.optInt("week", 1).coerceAtLeast(1)
                    val topic = obj.optString("topic", "").trim()
                    val assign = obj.optString("assignment", "").trim()
                    if (topic.isNotBlank()) {
                        val list = byWeek.getOrPut(w) { mutableListOf() }
                        list.add(ParsedDayDraft(list.size + 1, topic, assign))
                    }
                }
                if (byWeek.isEmpty()) throw IllegalStateException("AI response contained no schedule rows.")
                val weeks = byWeek.toSortedMap().map { (wNum, days) -> ParsedWeekDraft(wNum, "Week $wNum", days) }
                monthDraft.copy(weeks = weeks, lowConfidence = false)
            } finally {
                conn.disconnect()
            }
        }
    }
}
