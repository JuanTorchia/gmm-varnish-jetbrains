package net.gmmhub.vcl

import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jetbrains.plugins.textmate.TextMateService

class VclHighlightingTest : BasePlatformTestCase() {
    override fun setUp() {
        super.setUp()
        val textMate = TextMateService.getInstance()
        textMate.reloadEnabledBundles()
        PlatformTestUtil.waitWithEventsDispatching("The VCL TextMate bundle did not load", { textMate.getLanguageDescriptorByExtension("vcl") != null }, 30)
    }

    /** Each non-blank token of [text] with the TextMate scope the bundled grammar gives it. */
    private fun tokens(text: String): List<Pair<String, String>> {
        val file = myFixture.configureByText("default.vcl", text).virtualFile
        val lexer = SyntaxHighlighterFactory.getSyntaxHighlighter(file.fileType, project, file)!!.highlightingLexer
        lexer.start(text)
        val result = mutableListOf<Pair<String, String>>()
        while (lexer.tokenType != null) {
            val value = text.substring(lexer.tokenStart, lexer.tokenEnd)
            if (value.isNotBlank()) result += value.trim() to lexer.tokenType.toString()
            lexer.advance()
        }
        return result
    }

    private fun List<Pair<String, String>>.scopeOf(text: String): String =
        firstOrNull { it.first == text }?.second ?: error("No token \"$text\" in $this")

    fun `test a double-slash comment with a quote does not open a string`() {
        val tokens = tokens("// don't cache \"admin\nsub vcl_recv {\n  return (pass);\n}\n")
        assertTrue(tokens.first().second, tokens.first().second.contains("comment.line.double-slash.vcl"))
        assertTrue(tokens.scopeOf("sub").contains("keyword.declaration.vcl"))
        assertTrue(tokens.scopeOf("return").contains("keyword.control.vcl"))
    }

    fun `test long strings span lines and keep inner quotes`() {
        val tokens = tokens("synthetic({\"<a href=\"/x\">\n<p class=\"y\">hi</p>\"});\nreturn (deliver);\n")
        assertTrue(tokens.scopeOf("<p class=\"y\">hi</p>\"}").contains("string.quoted.other.long.vcl"))
        assertTrue(tokens.scopeOf("return").contains("keyword.control.vcl"))
    }

    fun `test inline C blocks are embedded`() {
        val tokens = tokens("C{\n  char *s = \"x;\n}C\nsub vcl_recv { return (pass); }\n")
        assertTrue(tokens.scopeOf("C{").contains("punctuation.section.embedded.begin.vcl"))
        assertTrue(tokens.scopeOf("}C").contains("punctuation.section.embedded.end.vcl"))
        assertTrue(tokens.scopeOf("sub").contains("keyword.declaration.vcl"))
    }
}
