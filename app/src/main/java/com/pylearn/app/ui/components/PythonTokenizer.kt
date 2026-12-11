package com.pylearn.app.ui.components

enum class TokenType { KEYWORD, BUILTIN, STRING, NUMBER, COMMENT }

data class Token(val start: Int, val end: Int, val type: TokenType)

/** Простейший лексер Python для подсветки синтаксиса. Не зависит от Android и Compose. */
object PythonTokenizer {

    private val keywords = setOf(
        "def", "return", "if", "elif", "else", "for", "while", "in", "not", "and", "or", "is",
        "import", "from", "as", "with", "break", "continue", "pass", "class", "lambda",
        "try", "except", "finally", "raise", "yield", "True", "False", "None"
    )

    private val builtins = setOf(
        "print", "input", "int", "float", "str", "bool", "len", "range", "type",
        "list", "dict", "set", "tuple", "open", "sum", "min", "max", "abs", "sorted"
    )

    // Группы: 1 — комментарий, 2 — строка, 3 — число, 4 — слово
    private val pattern = Regex(
        "(#[^\\n]*)" +
            "|([fFrRbB]{0,2}(?:\"\"\"[\\s\\S]*?(?:\"\"\"|\\z)|'''[\\s\\S]*?(?:'''|\\z)|\"[^\"\\n]*\"?|'[^'\\n]*'?))" +
            "|(\\b\\d+(?:\\.\\d+)?\\b)" +
            "|([A-Za-z_][A-Za-z_0-9]*)"
    )

    fun tokenize(code: String): List<Token> {
        val tokens = mutableListOf<Token>()
        for (m in pattern.findAll(code)) {
            val range = m.range
            val start = range.first
            val end = range.last + 1
            when {
                m.groups[1] != null -> tokens.add(Token(start, end, TokenType.COMMENT))
                m.groups[2] != null -> {
                    // «Слово», совпавшее как префикс строки (rb, f…), без кавычек — это не строка
                    val text = m.value
                    if (text.any { it == '"' || it == '\'' }) tokens.add(Token(start, end, TokenType.STRING))
                }
                m.groups[3] != null -> tokens.add(Token(start, end, TokenType.NUMBER))
                m.groups[4] != null -> {
                    val word = m.value
                    when {
                        word in keywords -> tokens.add(Token(start, end, TokenType.KEYWORD))
                        word in builtins -> tokens.add(Token(start, end, TokenType.BUILTIN))
                    }
                }
            }
        }
        return tokens
    }
}
