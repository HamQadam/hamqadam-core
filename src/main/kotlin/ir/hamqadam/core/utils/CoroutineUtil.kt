package ir.hamqadam.core.utils

import kotlinx.coroutines.*

class CoroutineUtil {
    companion object {
        // Multi-thread a single threaded function call
        fun <T> processConcurrentlySuspend(
            records: List<T>,
            exceptionHandler: CoroutineExceptionHandler,
            handler: suspend (T) -> Unit,
        ) {
            runBlocking(Dispatchers.IO + exceptionHandler) {
                supervisorScope {
                    records.forEach { record ->
                        launch {
                            handler(record)
                        }
                    }
                }
            }
        }
    }
}
