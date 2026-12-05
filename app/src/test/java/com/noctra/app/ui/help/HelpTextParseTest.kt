package com.noctra.app.ui.help

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The inline-markup parser ([HelpText.parse]) must survive every piece of
 * help copy in strings_help_center.xml plus deliberately malformed markers.
 *
 * The parser used to mix positions: it called SpannableStringBuilder.append
 * with the *builder's* current length as the begin index into the matched
 * token (begin 70, end 27, length 29 — StringIndexOutOfBoundsException on a
 * paragraph with a chip after enough text had accumulated). The pure scan
 * under test now owns correctness; this test pins it.
 */
class HelpTextParseTest {

    private fun helpStrings(): List<Pair<String, String>> {
        val dir = listOf("src/main/res/values", "app/src/main/res/values")
            .map(::File).first { it.isDirectory }
        val file = File(dir, "strings_help_center.xml")
        assertTrue("strings_help_center.xml not found under ${dir.absolutePath}", file.isFile)
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        return doc.documentElement.childNodes.let { nodes ->
            (0 until nodes.length)
                .map { nodes.item(it) }
                .filter { it.nodeName == "string" }
                .map { it.attributes.getNamedItem("name").nodeValue to (it.textContent ?: "") }
        }
    }

    /** Independent expectation: markers gone, payload kept — no parse() call. */
    private fun markersRemoved(raw: String): String =
        raw.replace("==", "")
            .replace("**", "")
            .replace(" ↗]", "")
            .replace("[", "")

    private fun joined(raw: String): String =
        HelpText.parse(raw).joinToString("") { it.text }

    @Test
    fun `every help center string parses without throwing and keeps all text minus markers`() {
        val strings = helpStrings()
        assertTrue("expected the help center strings to exist", strings.size >= 100)
        for ((name, raw) in strings) {
            val parsed = HelpText.parse(raw)
            assertEquals("[$name] text must be preserved with markers removed", markersRemoved(raw), joined(raw))
            for (segment in parsed) {
                when (segment.kind) {
                    HelpText.Kind.CHIP -> assertFalse("[$name] chip keeps its delimiters", segment.text.contains("=="))
                    HelpText.Kind.BOLD -> assertFalse("[$name] bold keeps its delimiters", segment.text.contains("**"))
                    HelpText.Kind.LINK -> assertFalse("[$name] link drops the arrow", segment.text.contains('↗'))
                    HelpText.Kind.PLAIN -> Unit
                }
                assertTrue("[$name] segment text is never empty", segment.text.isNotEmpty())
            }
        }
    }

    @Test
    fun `the crash repro - chip after accumulated text still parses`() {
        // Exact shape of the runtime crash: a long paragraph, then ==chips==
        // (the old code used the builder length 70 as an index into a 29-char token).
        val raw = "There are two ways to check Noctra's permissions to Health Connect: " +
            "==through Noctra's settings== or ==through your device's settings==."
        assertEquals(
            "There are two ways to check Noctra's permissions to Health Connect: " +
                "through Noctra's settings or through your device's settings.",
            joined(raw),
        )
        val kinds = HelpText.parse(raw).map { it.kind }
        assertEquals(
            listOf(
                HelpText.Kind.PLAIN,
                HelpText.Kind.CHIP,
                HelpText.Kind.PLAIN,
                HelpText.Kind.CHIP,
                HelpText.Kind.PLAIN,
            ),
            kinds,
        )
    }

    @Test
    fun `several markers of different kinds on one line`() {
        val raw = "**Note:** A ==paired watch== is different from a **connected one** [label ↗] end"
        assertEquals(
            "Note: A paired watch is different from a connected one label end",
            joined(raw),
        )
        assertEquals(
            listOf(
                HelpText.Kind.BOLD,
                HelpText.Kind.PLAIN,
                HelpText.Kind.CHIP,
                HelpText.Kind.PLAIN,
                HelpText.Kind.BOLD,
                HelpText.Kind.PLAIN,
                HelpText.Kind.LINK,
                HelpText.Kind.PLAIN,
            ),
            HelpText.parse(raw).map { it.kind },
        )
    }

    @Test
    fun `malformed markers are plain text and never throw`() {
        val cases = mapOf(
            "no markers at all" to "no markers at all",
            "**unclosed" to "**unclosed",
            "==unclosed" to "==unclosed",
            "text **bold" to "text **bold",
            "[no arrow]" to "[no arrow]",
            "[unclosed ↗" to "[unclosed ↗",
            "====" to "====",
            "****" to "****",
            "*" to "*",
            "=" to "=",
            "[" to "[",
            "a==b==c==d==" to "abcd",
            "100% of ==x==" to "100% of x",
        )
        for ((raw, expected) in cases) {
            assertEquals("parse($raw)", expected, joined(raw))
        }
    }

    @Test
    fun `link label drops the trailing arrow as the old renderer did`() {
        val raw = "see [Gadgetbridge ↗] here"
        val parsed = HelpText.parse(raw)
        val link = parsed.first { it.kind == HelpText.Kind.LINK }
        assertEquals("Gadgetbridge", link.text)
        assertEquals("see Gadgetbridge here", joined(raw))
    }

    @Test
    fun `format placeholders pass through untouched`() {
        val raw = "==%1\$s's settings== or ==through your device's settings=="
        assertEquals("%1\$s's settings or through your device's settings", joined(raw))
    }

    @Test
    fun `every bold pair in the XML becomes exactly one BOLD segment`() {
        for ((name, raw) in helpStrings()) {
            val markerCount = (raw.length - raw.replace("**", "").length) / 4
            val boldCount = HelpText.parse(raw).count { it.kind == HelpText.Kind.BOLD }
            assertEquals("[$name] ** pairs vs BOLD segments", markerCount, boldCount)
        }
    }

    @Test
    fun `every chip in the XML parses to a segment without '=' or delimiters`() {
        for ((name, raw) in helpStrings()) {
            val chipCount = (raw.length - raw.replace("==", "").length) / 2
            val chips = HelpText.parse(raw).filter { it.kind == HelpText.Kind.CHIP }
            assertEquals("[$name] == pairs vs CHIP segments", chipCount / 2, chips.size)
            chips.forEach {
                assertFalse("[$name] chip payload still has '='", it.text.contains('='))
            }
        }
    }

    @Test
    fun `bare percent cells stay single PLAIN segments`() {
        // Guards the renderer-side getString trap: cells like "50%" must be
        // plain text the fragment never passes through String.format.
        for (cell in listOf("50%", "30%", "20%", "100% duration")) {
            val parsed = HelpText.parse(cell)
            assertEquals("[$cell] one PLAIN segment", 1, parsed.size)
            assertEquals(HelpText.Kind.PLAIN, parsed.single().kind)
            assertEquals(cell, parsed.single().text)
        }
    }

    @Test
    fun `A-series article strings carry their bold markers as BOLD segments`() {
        val byName = helpStrings().toMap()
        val cases = mapOf(
            // intro lines: plain → bold → plain
            "help_a2_intro" to listOf(HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN),
            "help_a3_intro" to listOf(HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN),
            "help_a4_intro" to listOf(HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN),
            "help_a5_intro" to listOf(HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN),
            // footer: plain text, bold navigation path, trailing period
            "help_a1_footer" to listOf(HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN),
            // bullet starts with bold, rest plain
            "help_a5_edit_b1" to listOf(HelpText.Kind.BOLD, HelpText.Kind.PLAIN),
            // earning card body: two bold spans
            "help_a4_earn_body" to listOf(
                HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN,
                HelpText.Kind.BOLD, HelpText.Kind.PLAIN,
            ),
            // A1 check/cross items are marker-free
            "help_a1_works_1" to listOf(HelpText.Kind.PLAIN),
            "help_a1_wont_5" to listOf(HelpText.Kind.PLAIN),
        )
        for ((name, expected) in cases) {
            val raw = byName[name] ?: throw AssertionError("missing string $name")
            assertEquals("[$name] segment kinds", expected, HelpText.parse(raw).map { it.kind })
        }
    }

    @Test
    fun `start-flow article strings carry their marker kinds`() {
        val byName = helpStrings().toMap()
        val cases = mapOf(
            // HC note: plain → bold → plain → bold → plain
            "help_start_note_hc" to listOf(
                HelpText.Kind.PLAIN, HelpText.Kind.BOLD, HelpText.Kind.PLAIN,
                HelpText.Kind.BOLD, HelpText.Kind.PLAIN,
            ),
            // B3 install step 1: F-Droid link between plain text
            "help_start_gb_s1_1" to listOf(
                HelpText.Kind.PLAIN, HelpText.Kind.LINK, HelpText.Kind.PLAIN,
            ),
            // B3 token step 2: two chips + two links interleaved with plain
            "help_start_gb_s2_2" to listOf(
                HelpText.Kind.PLAIN, HelpText.Kind.CHIP, HelpText.Kind.PLAIN,
                HelpText.Kind.LINK, HelpText.Kind.PLAIN, HelpText.Kind.CHIP,
                HelpText.Kind.PLAIN, HelpText.Kind.LINK, HelpText.Kind.PLAIN,
            ),
        )
        for ((name, expected) in cases) {
            val raw = byName[name] ?: throw AssertionError("missing string $name")
            assertEquals("[$name] segment kinds", expected, HelpText.parse(raw).map { it.kind })
        }
    }
}
