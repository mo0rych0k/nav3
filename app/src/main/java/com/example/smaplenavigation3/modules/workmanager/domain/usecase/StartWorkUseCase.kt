package com.example.smaplenavigation3.modules.workmanager.domain.usecase

import com.example.smaplenavigation3.modules.workmanager.domain.repository.WorkManagerRepository
import javax.inject.Inject

class StartWorkUseCase @Inject constructor(
    private val repository: WorkManagerRepository
) {
    suspend operator fun invoke(testName: String) = repository.startWorker(testName)
}
