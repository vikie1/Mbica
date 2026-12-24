package io.vikie1.github.mbica.background

import androidx.work.Constraints
import androidx.work.CoroutineWorker
import io.vikie1.github.mbica.util.StringResource

interface WorkerProperties {
    val name: Class<out CoroutineWorker>
    val tag: StringResource
    val constraints: Constraints
}