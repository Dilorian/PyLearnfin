package com.pylearn.app.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.pylearn.app.ui.theme.CodeBuiltin
import com.pylearn.app.ui.theme.CodeComment
import com.pylearn.app.ui.theme.CodeKeyword
import com.pylearn.app.ui.theme.CodeNumber
import com.pylearn.app.ui.theme.CodeString
import com.pylearn.app.ui.theme.CodeText
import com.pylearn.app.ui.theme.JetBrainsMono

val CodeTextStyle = TextStyle(
    fontFamily = JetBrainsMono,
    fontSize = 14.sp,
    lineHeight = 22.sp,
    color = CodeText
)

/** Возвращает код с подсветкой синтаксиса Python. */
fun highlightPython(code: String): AnnotatedString = buildAnnotatedString {
    append(code)
    for (token in PythonTokenizer.tokenize(code)) {
        val color = when (token.type) {
            TokenType.KEYWORD -> CodeKeyword
            TokenType.BUILTIN -> CodeBuiltin
            TokenType.STRING -> CodeString
            TokenType.NUMBER -> CodeNumber
            TokenType.COMMENT -> CodeComment
        }
        addStyle(SpanStyle(color = color), token.start, token.end)
    }
}
