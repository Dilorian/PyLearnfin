package com.pylearn.app

import com.pylearn.app.ui.components.PythonTokenizer
import com.pylearn.app.ui.components.TokenType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PythonTokenizerTest {

    private fun kinds(code: String) =
        PythonTokenizer.tokenize(code).map { code.substring(it.start, it.end) to it.type }

    @Test
    fun recognizesKeywordsBuiltinsStringsNumbersAndComments() {
        val result = kinds("for i in range(3):  # цикл\n    print(\"hi\", 4.5)")
        assertTrue("for" to TokenType.KEYWORD in result)
        assertTrue("range" to TokenType.BUILTIN in result)
        assertTrue("3" to TokenType.NUMBER in result)
        assertTrue("# цикл" to TokenType.COMMENT in result)
        assertTrue("\"hi\"" to TokenType.STRING in result)
        assertTrue("4.5" to TokenType.NUMBER in result)
    }

    @Test
    fun keywordInsideCommentOrStringIsNotHighlightedSeparately() {
        val result = kinds("x = \"if\"  # True")
        assertEquals(listOf("\"if\"" to TokenType.STRING, "# True" to TokenType.COMMENT), result)
    }

    @Test
    fun identifiersStartingWithPrefixLettersAreNotStrings() {
        assertEquals(emptyList<Pair<String, TokenType>>(), kinds("format_name = result"))
    }

    @Test
    fun unclosedStringEndsAtLineBreak() {
        val result = kinds("s = 'abc\nprint(1)")
        assertTrue("'abc" to TokenType.STRING in result)
        assertTrue("print" to TokenType.BUILTIN in result)
    }
}
