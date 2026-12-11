package com.pylearn.app.data.repository

import androidx.room.withTransaction
import com.pylearn.app.data.dao.ExerciseDao
import com.pylearn.app.data.dao.LessonDao
import com.pylearn.app.data.dao.TestQuestionDao
import com.pylearn.app.data.dao.TopicDao
import com.pylearn.app.data.dao.UserProgressDao
import com.pylearn.app.data.database.PyLearnDatabase
import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.ExerciseType
import com.pylearn.app.data.entity.Lesson
import com.pylearn.app.data.entity.TestQuestion
import com.pylearn.app.data.entity.Topic
import com.pylearn.app.data.entity.UserProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataInitializer @Inject constructor(
    private val database: PyLearnDatabase,
    private val topicDao: TopicDao,
    private val lessonDao: LessonDao,
    private val exerciseDao: ExerciseDao,
    private val testQuestionDao: TestQuestionDao,
    private val userProgressDao: UserProgressDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Заполняет БД при первом запуске. Весь засев идёт одной транзакцией — без «половинчатых» данных. */
    fun initializeIfEmpty() {
        scope.launch {
            if (topicDao.count() == 0) {
                database.withTransaction { insertSampleData() }
            }
            // Второй блок курса добавляется отдельно, чтобы он появлялся и у тех, у кого база уже создана
            if (lessonDao.count() < ExtraContent.TOTAL_LESSONS) {
                database.withTransaction {
                    lessonDao.insertAllLessons(ExtraContent.lessons)
                    exerciseDao.insertAllExercises(ExtraContent.exercises)
                    testQuestionDao.insertAllQuestions(ExtraContent.questions)
                }
            }
            if (userProgressDao.getProgressOnce(1) == null) {
                userProgressDao.insertProgress(UserProgress(userId = 1))
            }
        }
    }

    private suspend fun insertSampleData() {
        // Topics
        val topics = listOf(
            Topic(id = 1, title = "Основы Python", description = "Переменные, типы данных, базовый ввод/вывод", orderIndex = 1, iconRes = "code"),
            Topic(id = 2, title = "Условные операторы", description = "if, elif, else, логические выражения", orderIndex = 2, iconRes = "rule"),
            Topic(id = 3, title = "Циклы", description = "for, while, break, continue, range", orderIndex = 3, iconRes = "sync"),
            Topic(id = 4, title = "Списки и кортежи", description = "Создание, индексация, срезы, методы списков", orderIndex = 4, iconRes = "list"),
            Topic(id = 5, title = "Функции", description = "Определение, аргументы, возврат значений, lambda", orderIndex = 5, iconRes = "functions"),
            Topic(id = 6, title = "Строки", description = "Методы строк, форматирование, f-строки", orderIndex = 6, iconRes = "text_fields"),
            Topic(id = 7, title = "Словари и множества", description = "Создание, доступ, методы, операции", orderIndex = 7, iconRes = "data_object"),
            Topic(id = 8, title = "Работа с файлами", description = "Чтение, запись, контекстные менеджеры", orderIndex = 8, iconRes = "folder")
        )
        topicDao.insertAllTopics(topics)

        // Lessons for Topic 1: Основы Python
        val lessons1 = listOf(
            Lesson(id = 1, topicId = 1, title = "Привет, Python!", theory = """
                Python — это высокоуровневый язык программирования с простым и читаемым синтаксисом.
                Он используется для веб-разработки, анализа данных, ИИ, автоматизации и многого другого.

                Первая программа традиционно выводит «Hello, World!»:
                """.trimIndent(), codeExample = "print(\"Hello, World!\")", orderIndex = 1, xpReward = 10),
            Lesson(id = 2, topicId = 1, title = "Переменные и типы данных", theory = """
                В Python переменные создаются при присваивании значения. Тип определяется автоматически.

                Основные типы:
                - int — целые числа (1, 42, -5)
                - float — числа с плавающей точкой (3.14, -0.5)
                - str — строки («текст», 'текст')
                - bool — логические значения (True, False)
                """.trimIndent(), codeExample = """name = "Alice"
age = 25
height = 1.75
is_student = True

print(name, age, height, is_student)""", orderIndex = 2, xpReward = 10),
            Lesson(id = 3, topicId = 1, title = "Ввод и вывод", theory = """
                Функция print() выводит данные на экран.
                Функция input() считывает строку, введённую пользователем.
                """.trimIndent(), codeExample = """name = input("Ваше имя: ")
age = int(input("Ваш возраст: "))

print(f"Привет, {name}! Через год вам будет {age + 1}.")""", orderIndex = 3, xpReward = 10)
        )
        lessonDao.insertAllLessons(lessons1)

        // Exercises for Lesson 1
        val exercises1 = listOf(
            Exercise(id = 1, lessonId = 1, type = ExerciseType.CODE_OUTPUT,
                question = "Напишите код, который выводит «Hello, Python!»",
                starterCode = "# Ваш код здесь",
                expectedOutput = "Hello, Python!",
                correctAnswer = "print(\"Hello, Python!\")",
                explanation = "Функция print() выводит текст в консоль. Текст заключается в кавычки.",
                hint = "Используйте print() с текстом в кавычках",
                orderIndex = 1, xpReward = 5),
            Exercise(id = 2, lessonId = 1, type = ExerciseType.MULTIPLE_CHOICE,
                question = "Какая функция выводит текст на экран?",
                starterCode = "",
                expectedOutput = "",
                options = "print()|input()|output()|show()",
                correctAnswer = "A",
                explanation = "print() — основная функция для вывода в Python.",
                hint = "Подумайте о самом базовом выводе",
                orderIndex = 2, xpReward = 5)
        )
        exerciseDao.insertAllExercises(exercises1)

        // Exercises for Lesson 2
        val exercises2 = listOf(
            Exercise(id = 3, lessonId = 2, type = ExerciseType.FILL_BLANK,
                question = "Заполните пропуск: age = 25 — это переменная типа ______",
                starterCode = "",
                expectedOutput = "",
                correctAnswer = "int",
                explanation = "Целые числа в Python имеют тип int.",
                hint = "Тип для целых чисел",
                orderIndex = 1, xpReward = 5),
            Exercise(id = 4, lessonId = 2, type = ExerciseType.CODE_OUTPUT,
                question = "Создайте переменную name со значением \"Alex\" и выведите её",
                starterCode = "# Ваш код здесь",
                expectedOutput = "Alex",
                correctAnswer = "name = \"Alex\"\nprint(name)",
                explanation = "Строки задаются в кавычках. print() выводит значение переменной.",
                hint = "Строка записывается в кавычках: name = \"Alex\"",
                orderIndex = 2, xpReward = 5)
        )
        exerciseDao.insertAllExercises(exercises2)

        // Exercises for Lesson 3
        val exercises3 = listOf(
            Exercise(id = 5, lessonId = 3, type = ExerciseType.CODE_OUTPUT,
                question = "Считайте имя через input() и выведите приветствие «Привет, <имя>!» (при вводе Alex должно получиться «Привет, Alex!»)",
                starterCode = "name = input()\n# Выведите приветствие",
                expectedOutput = "Привет, Alex!",
                correctAnswer = "name = input()\nprint(f\"Привет, {name}!\")",
                explanation = "input() считывает строку, f-строка позволяет вставить переменную в текст.",
                hint = "Используйте f-строку с фигурными скобками",
                orderIndex = 1, xpReward = 5)
        )
        exerciseDao.insertAllExercises(exercises3)

        // Lessons for Topic 2: Условные операторы
        val lessons2 = listOf(
            Lesson(id = 4, topicId = 2, title = "Оператор if", theory = """
                Условный оператор if позволяет выполнять код только при выполнении условия.

                Синтаксис:
                if условие:
                    # код, если True
                else:
                    # код, если False
                """.trimIndent(), codeExample = """age = 18
if age >= 18:
    print("Совершеннолетний")
else:
    print("Несовершеннолетний")""", orderIndex = 1, xpReward = 10),
            Lesson(id = 5, topicId = 2, title = "elif и множественные условия", theory = """
                Для проверки нескольких условий используется elif (else if).

                Логические операторы: and, or, not
                """.trimIndent(), codeExample = """score = 85
if score >= 90:
    print("Отлично")
elif score >= 70:
    print("Хорошо")
elif score >= 50:
    print("Удовлетворительно")
else:
    print("Неудовлетворительно")""", orderIndex = 2, xpReward = 10)
        )
        lessonDao.insertAllLessons(lessons2)

        // Exercises for Topic 2
        val exercises4 = listOf(
            Exercise(id = 6, lessonId = 4, type = ExerciseType.CODE_OUTPUT,
                question = "Напишите код: если число больше 0 — выведите «Положительное», иначе — «Неположительное»",
                starterCode = "x = 5\n# Ваш код",
                expectedOutput = "Положительное",
                correctAnswer = "x = 5\nif x > 0:\n    print(\"Положительное\")\nelse:\n    print(\"Неположительное\")",
                explanation = "if-else позволяет ветвить выполнение программы.",
                hint = "Используйте if x > 0: и else:",
                orderIndex = 1, xpReward = 5),
            Exercise(id = 7, lessonId = 5, type = ExerciseType.MULTIPLE_CHOICE,
                question = "Что выведет код?\n\nx = 0\nif x:\n    print('A')\nelse:\n    print('B')",
                starterCode = "",
                expectedOutput = "",
                options = "A|B|Ошибка|Ничего не выведет",
                correctAnswer = "B",
                explanation = "В Python 0 считается False в логическом контексте.",
                hint = "0 — это False",
                orderIndex = 1, xpReward = 5)
        )
        exerciseDao.insertAllExercises(exercises4)

        // Add lessons and exercises for remaining topics (abbreviated for brevity)
        // Topic 3: Циклы
        val lessons3 = listOf(
            Lesson(id = 6, topicId = 3, title = "Цикл for", theory = """
                Цикл for перебирает элементы последовательности (range, список, строку).
                """.trimIndent(), codeExample = """for i in range(5):
    print(i)

for char in "Python":
    print(char)""", orderIndex = 1, xpReward = 10),
            Lesson(id = 7, topicId = 3, title = "Цикл while", theory = """
                Цикл while выполняется, пока условие истинно.
                """.trimIndent(), codeExample = """count = 0
while count < 3:
    print(count)
    count += 1""", orderIndex = 2, xpReward = 10)
        )
        lessonDao.insertAllLessons(lessons3)

        // Topic 4: Списки и кортежи
        val lessons4 = listOf(
            Lesson(id = 8, topicId = 4, title = "Списки (list)", theory = """
                Список — изменяемая упорядоченная коллекция. Индексация с 0.
                """.trimIndent(), codeExample = """fruits = ["яблоко", "банан", "апельсин"]
print(fruits[0])  # яблоко
fruits.append("груша")
print(fruits[-1]) # груша""", orderIndex = 1, xpReward = 10),
            Lesson(id = 9, topicId = 4, title = "Кортежи (tuple)", theory = """
                Кортеж — неизменяемая упорядоченная коллекция.
                """.trimIndent(), codeExample = """coordinates = (10, 20)
x, y = coordinates
print(x, y)""", orderIndex = 2, xpReward = 10)
        )
        lessonDao.insertAllLessons(lessons4)

        // Topic 5: Функции
        val lessons5 = listOf(
            Lesson(id = 10, topicId = 5, title = "Определение функций", theory = """
                Функция — блок кода, который можно вызывать многократно.
                def имя(параметры):
                    тело
                """.trimIndent(), codeExample = """def greet(name):
    return f"Привет, {name}!"

print(greet("Мир"))""", orderIndex = 1, xpReward = 10),
            Lesson(id = 11, topicId = 5, title = "Аргументы и lambda", theory = """
                Функции могут иметь позиционные, именованные и значением по умолчанию аргументы.
                Lambda — анонимные функции в одну строку.
                """.trimIndent(), codeExample = """def power(x, n=2):
    return x ** n

square = lambda x: x ** 2
print(power(3), square(4))""", orderIndex = 2, xpReward = 10)
        )
        lessonDao.insertAllLessons(lessons5)

        // Topic 6: Строки
        val lessons6 = listOf(
            Lesson(id = 12, topicId = 6, title = "Методы строк", theory = """
                Строки имеют много полезных методов: upper, lower, strip, replace, split и др.
                """.trimIndent(), codeExample = """text = "  Hello World  "
print(text.strip())
print(text.upper())
print(text.replace("World", "Python"))""", orderIndex = 1, xpReward = 10),
            Lesson(id = 13, topicId = 6, title = "f-строки и форматирование", theory = """
                f-строки (Python 3.6+) — удобный способ вставки выражений в строки.
                """.trimIndent(), codeExample = """name = "Alex"
age = 20
print(f"{name} — {age} лет")
print(f"Возраст в днях: {age * 365}")""", orderIndex = 2, xpReward = 10)
        )
        lessonDao.insertAllLessons(lessons6)

        // Topic 7: Словари и множества
        val lessons7 = listOf(
            Lesson(id = 14, topicId = 7, title = "Словари (dict)", theory = """
                Словарь — коллекция пар ключ-значение. Ключи уникальны.
                """.trimIndent(), codeExample = """student = {"name": "Alex", "age": 20, "grade": 5}
print(student["name"])
student["city"] = "Москва"
print(student)""", orderIndex = 1, xpReward = 10),
            Lesson(id = 15, topicId = 7, title = "Множества (set)", theory = """
                Множество — неупорядоченная коллекция уникальных элементов.
                """.trimIndent(), codeExample = """nums = {1, 2, 2, 3, 3, 3}
print(nums)  # {1, 2, 3}

a = {1, 2, 3}
b = {3, 4, 5}
print(a | b)  # объединение
print(a & b)  # пересечение""", orderIndex = 2, xpReward = 10)
        )
        lessonDao.insertAllLessons(lessons7)

        // Topic 8: Работа с файлами
        val lessons8 = listOf(
            Lesson(id = 16, topicId = 8, title = "Чтение и запись файлов", theory = """
                Функция open() открывает файл. Режимы: 'r' (чтение), 'w' (запись), 'a' (дозапись).
                Лучше использовать with — файл закроется автоматически.
                """.trimIndent(), codeExample = """with open("notes.txt", "w", encoding="utf-8") as f:
    f.write("Моя заметка\nВторая строка")

with open("notes.txt", "r", encoding="utf-8") as f:
    content = f.read()
    print(content)""", orderIndex = 1, xpReward = 10)
        )
        lessonDao.insertAllLessons(lessons8)

        // Задания для уроков 6–16
        val exercisesRest = listOf(
            Exercise(id = 8, lessonId = 6, type = ExerciseType.MULTIPLE_CHOICE,
                question = "Сколько раз выполнится тело цикла for i in range(4)?",
                options = "3|4|5|0", correctAnswer = "B",
                explanation = "range(4) даёт 0, 1, 2, 3 — четыре значения.",
                hint = "Считайте числа от 0 до 3", orderIndex = 1, xpReward = 5),
            Exercise(id = 9, lessonId = 7, type = ExerciseType.FILL_BLANK,
                question = "Заполните пропуск: цикл ______ выполняется, пока условие истинно",
                correctAnswer = "while",
                explanation = "Цикл while повторяется, пока условие равно True.",
                hint = "Английское слово «пока»", orderIndex = 1, xpReward = 5),
            Exercise(id = 10, lessonId = 8, type = ExerciseType.MULTIPLE_CHOICE,
                question = "Что выведет fruits[-1], если fruits = [\"яблоко\", \"банан\", \"груша\"]?",
                options = "яблоко|банан|груша|Ошибка", correctAnswer = "C",
                explanation = "Индекс -1 — это последний элемент списка.",
                hint = "Отрицательные индексы считаются с конца", orderIndex = 1, xpReward = 5),
            Exercise(id = 11, lessonId = 9, type = ExerciseType.MULTIPLE_CHOICE,
                question = "Можно ли изменить элемент кортежа после его создания?",
                options = "Да|Нет|Только первый|Только последний", correctAnswer = "B",
                explanation = "Кортеж (tuple) неизменяем.",
                hint = "Вспомните разницу между list и tuple", orderIndex = 1, xpReward = 5),
            Exercise(id = 12, lessonId = 10, type = ExerciseType.FILL_BLANK,
                question = "Ключевое слово для объявления функции: ______ greet(name):",
                correctAnswer = "def",
                explanation = "Функции объявляются с помощью def.",
                hint = "Три буквы, от слова define", orderIndex = 1, xpReward = 5),
            Exercise(id = 13, lessonId = 11, type = ExerciseType.MULTIPLE_CHOICE,
                question = "Что вернёт (lambda x: x + 1)(4)?",
                options = "3|4|5|Ошибка", correctAnswer = "C",
                explanation = "Lambda прибавляет 1 к аргументу: 4 + 1 = 5.",
                hint = "Подставьте 4 вместо x", orderIndex = 1, xpReward = 5),
            Exercise(id = 14, lessonId = 12, type = ExerciseType.FILL_BLANK,
                question = "Метод для перевода строки в верхний регистр: text.______()",
                correctAnswer = "upper",
                explanation = "upper() возвращает копию строки в верхнем регистре.",
                hint = "Английское «верхний»", orderIndex = 1, xpReward = 5),
            Exercise(id = 15, lessonId = 13, type = ExerciseType.FILL_BLANK,
                question = "Какая буква ставится перед кавычками, чтобы создать f-строку?",
                correctAnswer = "f",
                explanation = "f\"...{выражение}...\" — форматированная строка.",
                hint = "Одна буква из названия", orderIndex = 1, xpReward = 5),
            Exercise(id = 16, lessonId = 14, type = ExerciseType.MULTIPLE_CHOICE,
                question = "Как получить значение по ключу \"name\" из словаря student?",
                options = "student.name|student[\"name\"]|student(\"name\")|student->name", correctAnswer = "B",
                explanation = "Доступ к значению словаря — через квадратные скобки.",
                hint = "Квадратные скобки", orderIndex = 1, xpReward = 5),
            Exercise(id = 17, lessonId = 15, type = ExerciseType.MULTIPLE_CHOICE,
                question = "Что выведет print(len({1, 2, 2, 3}))?",
                options = "2|3|4|Ошибка", correctAnswer = "B",
                explanation = "Множество хранит только уникальные элементы: {1, 2, 3}.",
                hint = "Повторы в множестве не сохраняются", orderIndex = 1, xpReward = 5),
            Exercise(id = 18, lessonId = 16, type = ExerciseType.FILL_BLANK,
                question = "Режим открытия файла для записи: open(\"a.txt\", \"__\")",
                correctAnswer = "w",
                explanation = "'w' — write: файл создаётся или перезаписывается.",
                hint = "Первая буква слова write", orderIndex = 1, xpReward = 5)
        )
        exerciseDao.insertAllExercises(exercisesRest)

        // Test Questions for each topic
        val testQuestions = listOf(
            // Topic 1
            TestQuestion(topicId = 1, question = "Какая функция выводит текст на экран?", optionA = "print()", optionB = "input()", optionC = "output()", optionD = "show()", correctOption = 0, explanation = "print() — стандартная функция вывода в Python.", orderIndex = 1),
            TestQuestion(topicId = 1, question = "Какой тип данных у числа 3.14?", optionA = "int", optionB = "float", optionC = "str", optionD = "bool", correctOption = 1, explanation = "Числа с плавающей точкой имеют тип float.", orderIndex = 2),
            TestQuestion(topicId = 1, question = "Как считать строку от пользователя?", optionA = "read()", optionB = "scan()", optionC = "input()", optionD = "get()", correctOption = 2, explanation = "input() считывает строку из стандартного ввода.", orderIndex = 3),
            TestQuestion(topicId = 1, question = "Что выведет: print(type(42))?", optionA = "<class 'int'>", optionB = "<class 'float'>", optionC = "<class 'str'>", optionD = "<class 'bool'>", correctOption = 0, explanation = "42 — целое число, тип int.", orderIndex = 4),
            TestQuestion(topicId = 1, question = "Какой оператор преобразует строку в число?", optionA = "str()", optionB = "int()", optionC = "float()", optionD = "bool()", correctOption = 1, explanation = "int() преобразует строку в целое число.", orderIndex = 5),

            // Topic 2
            TestQuestion(topicId = 2, question = "Какой оператор проверяет условие?", optionA = "if", optionB = "when", optionC = "case", optionD = "check", correctOption = 0, explanation = "if — оператор условного выполнения.", orderIndex = 1),
            TestQuestion(topicId = 2, question = "Что означает elif?", optionA = "else if", optionB = "end if", optionC = "error if", optionD = "empty if", correctOption = 0, explanation = "elif — сокращение от else if.", orderIndex = 2),
            TestQuestion(topicId = 2, question = "Результат: 5 > 3 and 2 < 1", optionA = "True", optionB = "False", optionC = "Error", optionD = "None", correctOption = 1, explanation = "and требует истинности обеих частей. 2 < 1 — False.", orderIndex = 3),
            TestQuestion(topicId = 2, question = "Как проверить, что число чётное?", optionA = "x % 2 == 0", optionB = "x / 2 == 0", optionC = "x * 2 == 0", optionD = "x // 2 == 0", correctOption = 0, explanation = "Остаток от деления на 2 равен 0 для чётных чисел.", orderIndex = 4),
            TestQuestion(topicId = 2, question = "Что выведет: bool(0)?", optionA = "True", optionB = "False", optionC = "0", optionD = "Error", correctOption = 1, explanation = "0, пустые коллекции и None — это False в булевом контексте.", orderIndex = 5),

            // Topic 3
            TestQuestion(topicId = 3, question = "Какая функция создаёт последовательность чисел?", optionA = "range()", optionB = "sequence()", optionC = "numbers()", optionD = "list()", correctOption = 0, explanation = "range() генерирует последовательность целых чисел.", orderIndex = 1),
            TestQuestion(topicId = 3, question = "Что делает break в цикле?", optionA = "Пропускает итерацию", optionB = "Выходит из цикла", optionC = "Повторяет цикл", optionD = "Останавливает программу", correctOption = 1, explanation = "break прерывает выполнение цикла полностью.", orderIndex = 2),
            TestQuestion(topicId = 3, question = "Что делает continue?", optionA = "Выходит из цикла", optionB = "Пропускает текущую итерацию", optionC = "Начинает цикл сначала", optionD = "Ничего", correctOption = 1, explanation = "continue переходит к следующей итерации.", orderIndex = 3),
            TestQuestion(topicId = 3, question = "Сколько раз выполнится: for i in range(3)?", optionA = "2", optionB = "3", optionC = "4", optionD = "0", correctOption = 1, explanation = "range(3) даёт 0, 1, 2 — три числа.", orderIndex = 4),
            TestQuestion(topicId = 3, question = "Какой цикл подходит, когда число итераций неизвестно?", optionA = "for", optionB = "while", optionC = "do-while", optionD = "foreach", correctOption = 1, explanation = "while выполняется, пока условие истинно.", orderIndex = 5),

            // Topic 4
            TestQuestion(topicId = 4, question = "Как получить последний элемент списка?", optionA = "list[-1]", optionB = "list[last]", optionC = "list.end()", optionD = "list[len]", correctOption = 0, explanation = "Отрицательные индексы считаются с конца.", orderIndex = 1),
            TestQuestion(topicId = 4, question = "Метод для добавления элемента в конец списка?", optionA = "add()", optionB = "push()", optionC = "append()", optionD = "insert()", correctOption = 2, explanation = "append() добавляет элемент в конец.", orderIndex = 2),
            TestQuestion(topicId = 4, question = "В чём разница list и tuple?", optionA = "Нет разницы", optionB = "list неизменяем, tuple изменяем", optionC = "list изменяем, tuple неизменяем", optionD = "tuple быстрее всегда", correctOption = 2, explanation = "Списки изменяемые, кортежи — нет.", orderIndex = 3),
            TestQuestion(topicId = 4, question = "Что вернёт: [1,2,3][1:3]?", optionA = "[1, 2]", optionB = "[2, 3]", optionC = "[1, 2, 3]", optionD = "[2]", correctOption = 1, explanation = "Срез [1:3] — элементы с индексами 1 и 2.", orderIndex = 4),
            TestQuestion(topicId = 4, question = "Метод для удаления элемента по значению?", optionA = "delete()", optionB = "remove()", optionC = "pop()", optionD = "clear()", correctOption = 1, explanation = "remove(x) удаляет первое вхождение x.", orderIndex = 5),

            // Topic 5
            TestQuestion(topicId = 5, question = "Ключевое слово для определения функции?", optionA = "function", optionB = "def", optionC = "func", optionD = "define", correctOption = 1, explanation = "def — определение функции в Python.", orderIndex = 1),
            TestQuestion(topicId = 5, question = "Как вернуть значение из функции?", optionA = "return", optionB = "yield", optionC = "send", optionD = "give", correctOption = 0, explanation = "return возвращает значение и завершает функцию.", orderIndex = 2),
            TestQuestion(topicId = 5, question = "Что такое lambda?", optionA = "Именованная функция", optionB = "Анонимная функция в одну строку", optionC = "Цикл", optionD = "Переменная", correctOption = 1, explanation = "lambda — анонимная функция для простых операций.", orderIndex = 3),
            TestQuestion(topicId = 5, question = "Как задать значение по умолчанию для параметра?", optionA = "def f(x=5):", optionB = "def f(x:=5):", optionC = "def f(x==5):", optionD = "def f(x:5):", correctOption = 0, explanation = "Параметры по умолчанию задаются через =.", orderIndex = 4),
            TestQuestion(topicId = 5, question = "Что выведет: (lambda x: x*2)(5)?", optionA = "5", optionB = "10", optionC = "25", optionD = "Error", correctOption = 1, explanation = "Lambda удваивает аргумент: 5*2=10.", orderIndex = 5),

            // Topic 6
            TestQuestion(topicId = 6, question = "Метод для приведения к верхнему регистру?", optionA = "upper()", optionB = "uppercase()", optionC = "toUpper()", optionD = "capitalize()", correctOption = 0, explanation = "upper() возвращает строку в верхнем регистре.", orderIndex = 1),
            TestQuestion(topicId = 6, question = "Что делает strip()?", optionA = "Удаляет пробелы по краям", optionB = "Удаляет все пробелы", optionC = "Разбивает строку", optionD = "Заменяет пробелы", correctOption = 0, explanation = "strip() убирает пробелы в начале и конце.", orderIndex = 2),
            TestQuestion(topicId = 6, question = "Как вставить переменную в f-строку?", optionA = "{var}", optionB = "\$var", optionC = "%var", optionD = "#var", correctOption = 0, explanation = "В f-строках выражения берутся в фигурные скобки.", orderIndex = 3),
            TestQuestion(topicId = 6, question = "Метод для разделения строки по разделителю?", optionA = "split()", optionB = "join()", optionC = "cut()", optionD = "divide()", correctOption = 0, explanation = "split() делит строку на список подстрок.", orderIndex = 4),
            TestQuestion(topicId = 6, question = "Что вернёт: 'hello'.replace('l', 'L')?", optionA = "heLLo", optionB = "heLlo", optionC = "Hello", optionD = "helLo", correctOption = 0, explanation = "replace заменяет все вхождения подстроки.", orderIndex = 5),

            // Topic 7
            TestQuestion(topicId = 7, question = "Как создать пустой словарь?", optionA = "{}", optionB = "[]", optionC = "()", optionD = "dict", correctOption = 0, explanation = "{} — литерал пустого словаря.", orderIndex = 1),
            TestQuestion(topicId = 7, question = "Как получить значение по ключу?", optionA = "dict.key", optionB = "dict[key]", optionC = "dict(key)", optionD = "dict->key", correctOption = 1, explanation = "Доступ по ключу через квадратные скобки.", orderIndex = 2),
            TestQuestion(topicId = 7, question = "Метод для получения значений словаря?", optionA = "keys()", optionB = "values()", optionC = "items()", optionD = "get()", correctOption = 1, explanation = "values() возвращает все значения.", orderIndex = 3),
            TestQuestion(topicId = 7, question = "Что делает множество {1,2,2,3}?", optionA = "Ошибка", optionB = "{1, 2, 3}", optionC = "{1, 2, 2, 3}", optionD = "{1, 2}", correctOption = 1, explanation = "Множества хранят только уникальные значения.", orderIndex = 4),
            TestQuestion(topicId = 7, question = "Оператор объединения множеств?", optionA = "&", optionB = "|", optionC = "+", optionD = "-", correctOption = 1, explanation = "| — объединение (union) множеств.", orderIndex = 5),

            // Topic 8
            TestQuestion(topicId = 8, question = "Режим открытия для чтения?", optionA = "'r'", optionB = "'w'", optionC = "'a'", optionD = "'x'", correctOption = 0, explanation = "'r' — read (чтение), режим по умолчанию.", orderIndex = 1),
            TestQuestion(topicId = 8, question = "Зачем нужен with при работе с файлами?", optionA = "Для скорости", optionB = "Автоматически закрывает файл", optionC = "Для кодировки", optionD = "Для буферизации", correctOption = 1, explanation = "with гарантирует закрытие файла даже при ошибке.", orderIndex = 2),
            TestQuestion(topicId = 8, question = "Метод для чтения всего файла?", optionA = "read()", optionB = "readline()", optionC = "readlines()", optionD = "all()", correctOption = 0, explanation = "read() читает весь файл в строку.", orderIndex = 3),
            TestQuestion(topicId = 8, question = "Как записать строку в файл?", optionA = "file.write()", optionB = "file.put()", optionC = "file.save()", optionD = "file.output()", correctOption = 0, explanation = "write() записывает строку в файл.", orderIndex = 4),
            TestQuestion(topicId = 8, question = "Параметр encoding для open() нужен для?", optionA = "Скорости", optionB = "Кодировки текста (utf-8)", optionC = "Прав доступа", optionD = "Буферизации", correctOption = 1, explanation = "encoding задаёт кодировку (обычно utf-8).", orderIndex = 5)
        )
        testQuestionDao.insertAllQuestions(testQuestions)
    }
}