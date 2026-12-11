package com.pylearn.app.ui.exercise

/**
 * Мини-интерпретатор простейших Python-программ (присваивания, print, input, f-строки,
 * int()/str(), сложение). Нужен, чтобы проверять задания вида CODE_OUTPUT без настоящего Python.
 *
 * run() возвращает вывод программы или null, если в коде встретилось что-то неподдерживаемое
 * (if, циклы, методы и т.п.) — тогда проверка опирается на сравнение с эталонным решением.
 */
object PythonMini {

    fun run(code: String, input: String = "Alex"): String? {
        return try {
            val vars = mutableMapOf<String, Any>()
            val out = StringBuilder()
            for (rawLine in code.lines()) {
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                when {
                    line.startsWith("print(") && line.endsWith(")") -> {
                        val inner = line.substring(6, line.length - 1)
                        val parts = if (inner.isBlank()) emptyList() else splitTopLevel(inner, ',')
                        out.append(parts.joinToString(" ") { show(eval(it, vars, input)) }).append('\n')
                    }
                    ASSIGN.matches(line) -> {
                        val idx = line.indexOf('=')
                        val name = line.substring(0, idx).trim()
                        vars[name] = eval(line.substring(idx + 1), vars, input)
                    }
                    else -> return null
                }
            }
            out.toString().trimEnd()
        } catch (e: Exception) {
            null
        }
    }

    private val ASSIGN = Regex("^[A-Za-z_][A-Za-z_0-9]*\\s*=(?!=).+$")

    private fun show(v: Any): String = v.toString()

    private fun eval(expr: String, vars: Map<String, Any>, input: String): Any {
        val s = expr.trim()
        require(s.isNotEmpty())

        val terms = splitTopLevel(s, '+')
        if (terms.size > 1) {
            val values = terms.map { evalAtom(it, vars, input) }
            return if (values.all { it is Int }) values.sumOf { it as Int }
            else if (values.all { it is String }) values.joinToString("") { it as String }
            else throw IllegalArgumentException("mixed types")
        }
        return evalAtom(s, vars, input)
    }

    private fun evalAtom(expr: String, vars: Map<String, Any>, input: String): Any {
        val s = expr.trim()
        return when {
            s.length >= 3 && (s.startsWith("f\"") || s.startsWith("f'")) && s.last() == s[1] ->
                formatString(s.substring(2, s.length - 1), vars, input)
            s.length >= 2 && (s[0] == '"' || s[0] == '\'') && s.last() == s[0] ->
                unescape(s.substring(1, s.length - 1))
            s.toIntOrNull() != null -> s.toInt()
            s.toDoubleOrNull() != null -> s.toDouble()
            s.startsWith("input(") && s.endsWith(")") -> input
            s.startsWith("int(") && s.endsWith(")") -> {
                val v = eval(s.substring(4, s.length - 1), vars, input)
                if (v is Int) v else v.toString().trim().toInt()
            }
            s.startsWith("str(") && s.endsWith(")") -> eval(s.substring(4, s.length - 1), vars, input).toString()
            s.startsWith("(") && s.endsWith(")") -> eval(s.substring(1, s.length - 1), vars, input)
            IDENT.matches(s) -> vars[s] ?: throw IllegalArgumentException("undefined $s")
            else -> throw IllegalArgumentException("unsupported: $s")
        }
    }

    private val IDENT = Regex("^[A-Za-z_][A-Za-z_0-9]*$")

    private fun formatString(template: String, vars: Map<String, Any>, input: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < template.length) {
            val c = template[i]
            if (c == '{') {
                val end = template.indexOf('}', i)
                require(end > i)
                sb.append(show(eval(template.substring(i + 1, end), vars, input)))
                i = end + 1
            } else {
                sb.append(c)
                i++
            }
        }
        return unescape(sb.toString())
    }

    private fun unescape(s: String): String =
        s.replace("\\n", "\n").replace("\\t", "\t").replace("\\\"", "\"").replace("\\'", "'")

    /** Делит строку по разделителю, не заходя внутрь кавычек и скобок. */
    private fun splitTopLevel(s: String, sep: Char): List<String> {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var quote: Char? = null
        var depth = 0
        for (c in s) {
            if (quote != null) {
                current.append(c)
                if (c == quote) quote = null
                continue
            }
            when {
                c == '"' || c == '\'' -> { quote = c; current.append(c) }
                c == '(' || c == '[' || c == '{' -> { depth++; current.append(c) }
                c == ')' || c == ']' || c == '}' -> { depth--; current.append(c) }
                c == sep && depth == 0 -> { parts.add(current.toString()); current.clear() }
                else -> current.append(c)
            }
        }
        parts.add(current.toString())
        return parts
    }
}
