package com.pylearn.app.assistant

import com.pylearn.app.data.repository.LessonRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Один общий офлайн-помощник на всё приложение.
 * Встроенная база + уроки из Room; индекс пересобирается, когда уроки в БД меняются.
 */
@Singleton
class AssistantProvider @Inject constructor(
    lessonRepository: LessonRepository
) {
    @Volatile
    var assistant: OfflineAssistant = OfflineAssistant()
        private set

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            lessonRepository.getAllLessons()
                .catch { /* остаёмся на встроенной базе */ }
                .collect { lessons ->
                    assistant = OfflineAssistant(
                        lessons.map {
                            KnowledgeDoc(
                                id = "lesson_${it.id}",
                                title = it.title,
                                text = buildString {
                                    append(it.theory.trim())
                                    if (it.codeExample.isNotBlank()) append("\n\n```\n${it.codeExample.trim()}\n```")
                                }
                            )
                        }
                    )
                }
        }
    }
}
