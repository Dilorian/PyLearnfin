package com.pylearn.app.assistant

import kotlin.math.ln

/** Документ базы знаний. Сюда можно превратить любой урок/упражнение из Room. */
data class KnowledgeDoc(val id: String, val title: String, val text: String)

data class AssistantReply(val text: String, val sources: List<String> = emptyList())

/** Результат анализа пользовательского кода */
data class CodeAnalysis(
    val hasErrors: Boolean,
    val errors: List<String>,
    val warnings: List<String>,
    val suggestions: List<String>,
    val correctedCode: String?
)

/**
 * Полностью офлайн-помощник: без API, без моделей.
 * 1) объясняет ошибки Python по тексту traceback;
 * 2) отвечает на вопросы поиском BM25 по встроенной базе + урокам приложения;
 * 3) выдаёт подсказки к заданию по уровням (от намёка к решению);
 * 4) анализирует пользовательский код: ищет ошибки, предупреждения, предлагает исправления.
 */
class OfflineAssistant(extraDocs: List<KnowledgeDoc> = emptyList()) {

    private val docs: List<KnowledgeDoc> = BuiltInKnowledge.docs + extraDocs
    private val docTokens: List<List<String>> = docs.map { tokenize(it.title + " " + it.title + " " + it.text) }
    private val avgLen = docTokens.map { it.size }.average().coerceAtLeast(1.0)
    private val df: Map<String, Int> = buildMap {
        docTokens.forEach { toks -> toks.toSet().forEach { merge(it, 1, Int::plus) } }
    }

    fun reply(query: String): AssistantReply {
        val q = query.trim()
        if (q.isEmpty()) return AssistantReply("Напишите вопрос или вставьте текст ошибки из Python.")

        smallTalk(q)?.let { return AssistantReply(it) }

        if (PythonErrorExplainer.looksLikeError(q)) {
            PythonErrorExplainer.explain(q)?.let { return AssistantReply(it) }
        }

        val hits = search(q, limit = 2)
        if (hits.isEmpty()) {
            return AssistantReply(
                "Не нашёл ответа в моей офлайн-базе. Попробуйте переформулировать или спросить про тему: " +
                    "переменные, ввод/вывод, условия, циклы, списки, словари, функции, строки.\n" +
                    "Если у вас ошибка — вставьте её текст целиком, я объясню."
            )
        }
        val (best, _) = hits.first()
        val sb = StringBuilder()
        sb.append(bestParagraphs(best, q))
        if (hits.size > 1) sb.append("\n\nСмотрите также: «${hits[1].first.title}»")
        return AssistantReply(sb.toString(), hits.map { it.first.title })
    }

    /** Первая (мягкая) подсказка: направляет к нужной теме курса, не раскрывая ответа. */
    fun topicHint(taskText: String): String {
        val topic = search(taskText, 1).firstOrNull()?.first
        return "Подумайте, что дано и что нужно получить. " +
            (topic?.let { "Загляните в тему «${it.title}»." } ?: "Разбейте задачу на 2–3 маленьких шага.")
    }

    /** Анализ пользовательского кода: проверка синтаксиса, поиск частых ошибок, предложения исправлений */
    fun analyzeCode(code: String): CodeAnalysis {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val suggestions = mutableListOf<String>()
        var correctedCode = code

        // 1. Базовая проверка синтаксиса
        val syntaxIssues = checkBasicSyntax(code)
        errors.addAll(syntaxIssues)

        // 2. Частые ошибки новичков
        val commonErrors = checkCommonMistakes(code)
        errors.addAll(commonErrors.errors)
        warnings.addAll(commonErrors.warnings)
        suggestions.addAll(commonErrors.suggestions)
        if (commonErrors.correctedCode != null) {
            correctedCode = commonErrors.correctedCode!!
        }

        // 3. Проверка на потенциальные проблемы во время выполнения
        val runtimeIssues = checkRuntimeIssues(code)
        warnings.addAll(runtimeIssues.warnings)
        suggestions.addAll(runtimeIssues.suggestions)

        return CodeAnalysis(
            hasErrors = errors.isNotEmpty(),
            errors = errors,
            warnings = warnings,
            suggestions = suggestions,
            correctedCode = if (correctedCode != code) correctedCode else null
        )
    }

    private data class CommonCheckResult(
        val errors: List<String> = emptyList(),
        val warnings: List<String> = emptyList(),
        val suggestions: List<String> = emptyList(),
        val correctedCode: String? = null
    )

    /** Проверка базового синтаксиса (скобки, кавычки, отступы) */
    private fun checkBasicSyntax(code: String): List<String> {
        val issues = mutableListOf<String>()
        var parenDepth = 0
        var bracketDepth = 0
        var braceDepth = 0
        var inString = false
        var stringQuote: Char? = null
        var escaped = false
        var lineNum = 1

        for (i in code.indices) {
            val c = code[i]
            if (c == '\n') {
                lineNum++
                continue
            }
            if (escaped) {
                escaped = false
                continue
            }
            if (c == '\\') {
                escaped = true
                continue
            }
            if (inString) {
                if (c == stringQuote) {
                    inString = false
                    stringQuote = null
                }
                continue
            }
            when (c) {
                '"', '\'' -> { inString = true; stringQuote = c }
                '(' -> parenDepth++
                ')' -> { if (parenDepth > 0) parenDepth-- else issues.add("Лишняя закрывающая скобка ')' на строке $lineNum") }
                '[' -> bracketDepth++
                ']' -> { if (bracketDepth > 0) bracketDepth-- else issues.add("Лишняя закрывающая скобка ']' на строке $lineNum") }
                '{' -> braceDepth++
                '}' -> { if (braceDepth > 0) braceDepth-- else issues.add("Лишняя закрывающая скобка '}' на строке $lineNum") }
            }
        }
        if (inString) issues.add("Незакрытая строка (кавычка)")
        if (parenDepth > 0) issues.add("Незакрытые круглые скобки: $parenDepth")
        if (bracketDepth > 0) issues.add("Незакрытые квадратные скобки: $bracketDepth")
        if (braceDepth > 0) issues.add("Незакрытые фигурные скобки: $braceDepth")
        return issues
    }

    /** Проверка частых ошибок новичков с автоисправлением */
    private fun checkCommonMistakes(code: String): CommonCheckResult {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val suggestions = mutableListOf<String>()
        var corrected = code

        // 1. input() без int() для чисел
        if (Regex("""input\s*\(\s*\)\s*[+\-*/]""").containsMatchIn(code) ||
            Regex("""input\s*\(\s*\)\s*(?:==|!=|<|>|<=|>=)""").containsMatchIn(code)) {
            warnings.add("Результат `input()` — строка. Для математических операций используйте `int(input())` или `float(input())`.")
            suggestions.add("Замените `input()` на `int(input())` для целых чисел или `float(input())` для дробных.")
        }

        // 2. print без скобок (Python 2 стиль)
        if (Regex("""^print\s+[^\(]""", RegexOption.MULTILINE).containsMatchIn(code)) {
            errors.add("В Python 3 `print` — это функция, нужны скобки: `print(\"текст\")`.")
            corrected = Regex("""^print\s+([^\(].*)$""", RegexOption.MULTILINE)
                .replace(corrected) { "print(${it.groupValues[1]})" }
        }

        // 3. = вместо == в условиях
        if (Regex("""if\s+[^:]*\s=\s[^=]""").containsMatchIn(code) ||
            Regex("""elif\s+[^:]*\s=\s[^=]""").containsMatchIn(code) ||
            Regex("""while\s+[^:]*\s=\s[^=]""").containsMatchIn(code)) {
            errors.add("В условиях используйте `==` для сравнения, а не `=` (присваивание).")
            suggestions.add("Замените `=` на `==` в условиях `if`, `elif`, `while`.")
        }

        // 4. Неправильные отступы после двоеточия
        val lines = code.lines().toList()
        for (i in lines.indices) {
            val line = lines[i].trim()
            if ((line.startsWith("if ") || line.startsWith("elif ") || line.startsWith("else:") ||
                 line.startsWith("for ") || line.startsWith("while ") || line.startsWith("def ") ||
                 line.startsWith("class ") || line.startsWith("try:") || line.startsWith("except") ||
                 line.startsWith("finally:") || line.startsWith("with ")) && line.endsWith(":")) {
                if (i + 1 < lines.size) {
                    val nextLine = lines[i + 1]
                    if (nextLine.trim().isNotEmpty() && !nextLine.startsWith(" ") && !nextLine.startsWith("\t")) {
                        warnings.add("После `:` на строке ${i + 1} нужен отступ (4 пробела).")
                        suggestions.add("Добавьте отступ в 4 пробела перед следующей строкой.")
                    }
                }
            }
        }

        // 5. len() в сравнении вместо проверки на пустоту
        if (Regex("""len\s*\(\s*\w+\s*\)\s*==\s*0""").containsMatchIn(code) ||
            Regex("""len\s*\(\s*\w+\s*\)\s*!=\s*0""").containsMatchIn(code)) {
            suggestions.add("Вместо `len(x) == 0` лучше писать `not x`, а вместо `len(x) != 0` — просто `x`.")
        }

        // 6. range(len(...)) вместо enumerate
        if (Regex("""for\s+\w+\s+in\s+range\s*\(\s*len\s*\(""").containsMatchIn(code)) {
            suggestions.add("Вместо `for i in range(len(arr)):` лучше используйте `for i, val in enumerate(arr):`.")
        }

        // 7. Забытый двоеточие
        if (Regex("""\b(if|elif|else|for|while|def|class|try|except|finally|with)\s+[^:]*$""", RegexOption.MULTILINE).containsMatchIn(code)) {
            errors.add("Пропущено двоеточие `:` после `if`, `for`, `while`, `def` и т.д.")
        }

        // 8. Незакрытые скобки в print/input
        if (Regex("""print\s*\([^)]*$""", RegexOption.MULTILINE).containsMatchIn(code) ||
            Regex("""input\s*\([^)]*$""", RegexOption.MULTILINE).containsMatchIn(code)) {
            errors.add("Незакрытая скобка в `print()` или `input()`.")
        }

        return CommonCheckResult(errors, warnings, suggestions, corrected)
    }

    /** Проверка потенциальных проблем во время выполнения */
    private fun checkRuntimeIssues(code: String): CommonCheckResult {
        val warnings = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        // 1. Деление на возможный ноль
        if (Regex("""/\s*\w+""").containsMatchIn(code) && !Regex("""if\s+\w+\s*!=\s*0""").containsMatchIn(code)) {
            warnings.add("Возможное деление на ноль. Проверьте делитель перед делением: `if b != 0:`.")
            suggestions.add("Добавьте проверку: `if divisor != 0:` перед делением.")
        }

        // 2. Доступ к индексу без проверки длины
        if (Regex("""\[\s*\w+\s*\]""").containsMatchIn(code) && !Regex("""len\s*\(""").containsMatchIn(code)) {
            warnings.add("Доступ по индексу может вызвать IndexError. Проверяйте длину: `if i < len(arr):`.")
        }

        // 3. Ключ словаря без .get()
        if (Regex("""\w+\s*\[\s*["']\w+["']\s*\]""").containsMatchIn(code) && !Regex(""".get\s*\(""").containsMatchIn(code)) {
            suggestions.add("Для безопасного доступа к словарю используйте `d.get(ключ, значение_по_умолчанию)`.")
        }

        // 4. Модификация списка во время итерации
        if (Regex("""for\s+\w+\s+in\s+\w+\s*:""").containsMatchIn(code) &&
            (Regex(""".remove\s*\(""").containsMatchIn(code) || Regex(""".pop\s*\(""").containsMatchIn(code))) {
            warnings.add("Удаление элементов из списка во время итерации по нему может пропустить элементы.")
            suggestions.add("Создайте новый список: `new = [x for x in old if условие]` или итерируйте по копии: `for x in old[:]:`.")
        }

        return CommonCheckResult(warnings = warnings, suggestions = suggestions)
    }

    // ---------- поиск BM25 ----------

    private fun search(query: String, limit: Int): List<Pair<KnowledgeDoc, Double>> {
        val qt = tokenize(query).distinct()
        if (qt.isEmpty()) return emptyList()
        val n = docs.size
        val k1 = 1.4
        val b = 0.75
        return docs.indices.map { i ->
            val toks = docTokens[i]
            val tf = toks.groupingBy { it }.eachCount()
            var score = 0.0
            for (t in qt) {
                val f = tf[t] ?: continue
                val d = df[t] ?: 0
                val idf = ln(1 + (n - d + 0.5) / (d + 0.5))
                score += idf * (f * (k1 + 1)) / (f + k1 * (1 - b + b * toks.size / avgLen))
            }
            docs[i] to score
        }.filter { it.second > 0.5 }.sortedByDescending { it.second }.take(limit)
    }

    private fun bestParagraphs(doc: KnowledgeDoc, query: String): String {
        val qt = tokenize(query).toSet()
        val paras = doc.text.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
        if (paras.size <= 2) return "**${doc.title}**\n\n${doc.text.trim()}"
        val ranked = paras.withIndex().sortedByDescending { (_, p) -> tokenize(p).count { it in qt } }
        val picked = ranked.take(2).sortedBy { it.index }.joinToString("\n\n") { it.value }
        return "**${doc.title}**\n\n$picked"
    }

    private fun smallTalk(q: String): String? {
        val s = q.lowercase()
        return when {
            Regex("^(привет|здравствуй|добрый|хай|hello|hi)(\\s|$|[!.,?])").containsMatchIn(s) ->
                "Привет! Я офлайн-помощник по Python. Спросите про тему или вставьте текст ошибки."
            Regex("спасибо|благодар").containsMatchIn(s) -> "Пожалуйста! Спрашивайте ещё."
            Regex("кто ты|что ты умеешь|что умеешь").containsMatchIn(s) ->
                "Я работаю без интернета: объясняю ошибки Python, отвечаю по темам курса и даю подсказки к заданиям."
            else -> null
        }
    }

    companion object {
        /** Грубый стеммер: нижний регистр + обрезка до 6 символов (хватает для русских окончаний). */
        fun tokenize(text: String): List<String> =
            Regex("[\\p{L}\\p{N}_]+").findAll(text.lowercase().replace('ё', 'е'))
                .map { it.value }
                .filter { it.length > 1 && it !in STOP }
                .map { if (it.length > 6) it.take(6) else it }
                .toList()

        private val STOP = setOf(
            "и", "в", "на", "не", "что", "как", "это", "для", "по", "с", "к", "у", "а", "но", "или",
            "из", "за", "от", "до", "мне", "мой", "если", "ли", "бы", "же", "то", "все", "так"
        )
    }
}

/** Объяснение типичных ошибок Python простым языком. */
object PythonErrorExplainer {

    fun looksLikeError(text: String) =
        Regex("(Error|Exception|Traceback)").containsMatchIn(text)

    fun explain(text: String): String? {
        val line = text.lines().lastOrNull { Regex("\\w+(Error|Exception)").containsMatchIn(it) }?.trim() ?: return null
        val lineNo = Regex("line (\\d+)").findAll(text).lastOrNull()?.groupValues?.get(1)
        val where = lineNo?.let { "Ошибка в строке $it.\n\n" } ?: ""

        rules.forEach { (rx, build) ->
            rx.find(line)?.let { return where + build(it) }
        }
        return where + "Python сообщает: `$line`. Прочитайте последнюю строку ошибки — там тип и причина. " +
            "Посмотрите указанную строку и строку выше."
    }

    private fun r(pattern: String, build: (MatchResult) -> String): Pair<Regex, (MatchResult) -> String> =
        Regex(pattern) to build

    private val rules = listOf(
        r("NameError: name '(.+)' is not defined") {
            "**NameError** — имя `${it.groupValues[1]}` не определено.\n" +
                "Причины: опечатка в названии, переменная создана позже, чем используется, " +
                "или забыты кавычки у строки (`print(привет)` вместо `print(\"привет\")`)."
        },
        r("IndentationError") {
            "**IndentationError** — неправильные отступы.\n" +
                "Тело `if`, `for`, `while`, `def` должно сдвигаться на 4 пробела. Не смешивайте пробелы и Tab."
        },
        r("SyntaxError: (.*)") {
            "**SyntaxError** — нарушен синтаксис (`${it.groupValues[1]}`).\n" +
                "Проверьте: двоеточие после `if/for/while/def`, закрыты ли скобки и кавычки, " +
                "`==` в условии вместо `=`."
        },
        r("TypeError: unsupported operand type\\(s\\) for (.+): '(\\w+)' and '(\\w+)'") {
            "**TypeError** — нельзя применить `${it.groupValues[1]}` к типам `${it.groupValues[2]}` и `${it.groupValues[3]}`.\n" +
                "Частый случай: `input()` возвращает строку. Превратите её в число: `int(input())`."
        },
        r("TypeError: can only concatenate str") {
            "**TypeError** — склеивать `+` можно только строки со строками.\n" +
                "Число превратите в строку: `str(x)`, или используйте f-строку: `f\"Ответ: {x}\"`."
        },
        r("TypeError: '(\\w+)' object is not callable") {
            "**TypeError** — вы вызываете `${it.groupValues[1]}` как функцию.\n" +
                "Вероятно, переменная затёрла имя функции (например, `list = [1,2]`, а потом `list(...)`)."
        },
        r("ValueError: invalid literal for int\\(\\) with base 10: (.*)") {
            "**ValueError** — значение ${it.groupValues[1]} нельзя превратить в целое число.\n" +
                "Проверьте, что пользователь ввёл именно цифры, без пробелов и букв."
        },
        r("ZeroDivisionError") {
            "**ZeroDivisionError** — деление на ноль.\nПеред делением проверьте: `if b != 0:`."
        },
        r("IndexError: (list|string|tuple) index out of range") {
            "**IndexError** — индекс выходит за границы.\n" +
                "В списке из n элементов индексы от 0 до n-1. Последний элемент — `a[-1]` или `a[len(a)-1]`."
        },
        r("KeyError: (.*)") {
            "**KeyError** — в словаре нет ключа ${it.groupValues[1]}.\n" +
                "Проверьте написание ключа или используйте `d.get(ключ, значение_по_умолчанию)`."
        },
        r("AttributeError: '(\\w+)' object has no attribute '(\\w+)'") {
            "**AttributeError** — у типа `${it.groupValues[1]}` нет метода `${it.groupValues[2]}`.\n" +
                "Проверьте опечатку и тип переменной через `print(type(x))`."
        },
        r("ModuleNotFoundError: No module named '(.+)'") {
            "**ModuleNotFoundError** — модуль `${it.groupValues[1]}` не найден. Проверьте название в `import`."
        },
        r("UnboundLocalError") {
            "**UnboundLocalError** — переменная внутри функции используется до присваивания.\n" +
                "Передайте её параметром или присвойте значение до использования."
        },
        r("RecursionError") {
            "**RecursionError** — функция вызывает сама себя бесконечно. Добавьте условие выхода (базовый случай)."
        }
    )
}

/** Встроенная офлайн-база по основам Python (добавляйте свои темы сюда или через extraDocs). */
object BuiltInKnowledge {
    val docs = listOf(
        KnowledgeDoc("vars", "Переменные",
            "Переменная — это имя, под которым хранится значение: `age = 15`.\n\n" +
                "Имя пишут латиницей, без пробелов, не начинают с цифры. Значение можно менять: `age = age + 1`.\n\n" +
                "Тип узнают так: `type(age)`."),
        KnowledgeDoc("print", "Вывод print",
            "`print()` выводит текст на экран: `print(\"Привет\")`.\n\n" +
                "Несколько значений через запятую: `print(\"Мне\", 15, \"лет\")`.\n\n" +
                "Удобно подставлять значения в f-строку: `print(f\"Мне {age} лет\")`."),
        KnowledgeDoc("input", "Ввод input",
            "`input()` читает строку с клавиатуры: `name = input(\"Имя: \")`.\n\n" +
                "Результат всегда строка. Для числа: `n = int(input())`, для дробного: `float(input())`."),
        KnowledgeDoc("types", "Типы данных",
            "Основные типы: `int` (целые), `float` (дробные), `str` (строки), `bool` (True/False), `list`, `dict`.\n\n" +
                "Преобразование: `int(\"5\")`, `str(5)`, `float(\"2.5\")`."),
        KnowledgeDoc("operators", "Арифметические операции",
            "`+ - * /` — обычные действия. `//` — целочисленное деление, `%` — остаток, `**` — степень.\n\n" +
                "Пример: `7 // 2` даёт 3, `7 % 2` даёт 1, `2 ** 3` даёт 8."),
        KnowledgeDoc("if", "Условия if else elif",
            "Условие выбирает ветку выполнения:\n```\nif x > 0:\n    print(\"плюс\")\nelif x == 0:\n    print(\"ноль\")\nelse:\n    print(\"минус\")\n```\n\n" +
                "Сравнения: `==`, `!=`, `<`, `>`, `<=`, `>=`. Объединяют `and`, `or`, `not`. Не забывайте двоеточие и отступ."),
        KnowledgeDoc("for", "Цикл for и range",
            "`for` повторяет действие для каждого элемента:\n```\nfor i in range(5):\n    print(i)\n```\n\n" +
                "`range(5)` даёт 0,1,2,3,4. `range(1, 6)` даёт 1..5. `range(0, 10, 2)` — с шагом 2.\n\n" +
                "Перебор списка: `for x in items:`."),
        KnowledgeDoc("while", "Цикл while",
            "`while` повторяет, пока условие истинно:\n```\nn = 3\nwhile n > 0:\n    print(n)\n    n -= 1\n```\n\n" +
                "Следите, чтобы условие когда-нибудь стало ложным, иначе цикл бесконечный. `break` выходит из цикла, `continue` переходит к следующему шагу."),
        KnowledgeDoc("list", "Списки",
            "Список хранит несколько значений: `a = [3, 5, 7]`.\n\n" +
                "Элемент по индексу (с нуля): `a[0]`. Добавить: `a.append(9)`. Длина: `len(a)`. Удалить: `a.remove(5)`.\n\n" +
                "Срезы: `a[1:3]`. Сортировка: `a.sort()` или `sorted(a)`."),
        KnowledgeDoc("dict", "Словари",
            "Словарь хранит пары ключ-значение: `d = {\"имя\": \"Аня\", \"возраст\": 14}`.\n\n" +
                "Получить: `d[\"имя\"]` или `d.get(\"имя\")`. Добавить: `d[\"город\"] = \"Орал\"`. Перебор: `for k, v in d.items():`."),
        KnowledgeDoc("func", "Функции def return",
            "Функция — именованный кусок кода:\n```\ndef square(x):\n    return x * x\n\nprint(square(4))\n```\n\n" +
                "`def` создаёт функцию, `return` возвращает результат. Параметры указываются в скобках."),
        KnowledgeDoc("str", "Строки",
            "Строки — текст в кавычках. Склейка: `\"a\" + \"b\"`. Повтор: `\"ab\" * 3`.\n\n" +
                "Методы: `s.upper()`, `s.lower()`, `s.split()`, `s.replace(\"а\", \"о\")`, `len(s)`. Символ по индексу: `s[0]`."),
        KnowledgeDoc("errors", "Ошибки и отладка",
            "Ошибка — это подсказка. Читайте последнюю строку traceback: там тип ошибки, выше — номер строки.\n\n" +
                "Отладка: выводите значения через `print()` и проверяйте типы через `type()`.\n\n" +
                "Вставьте текст ошибки в чат — я объясню её."),
        KnowledgeDoc("comments", "Комментарии",
            "Комментарий начинается с `#` и Python его игнорирует: `# это пояснение`. Пишите их, чтобы объяснить, зачем нужен код.")
    )
}
