package com.example.smaplenavigation3.modules.workmanager

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.workDataOf
import androidx.work.testing.TestListenableWorkerBuilder
import com.example.smaplenavigation3.modules.workmanager.data.works.DynamicSimulationWorker
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DynamicSimulationWorkerTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun testDynamicSimulationWorker_success() = runBlocking {
        val inputData = workDataOf(
            DynamicSimulationWorker.KEY_NAME to "TestWorker",
            DynamicSimulationWorker.KEY_DELAY to 0L,
            DynamicSimulationWorker.KEY_STATUSES to arrayOf("STEP_1", "STEP_2")
        )

        val worker = TestListenableWorkerBuilder<DynamicSimulationWorker>(context)
            .setInputData(inputData)
            .build()

        val result = worker.doWork()

        assertTrue(result is ListenableWorker.Result.Success)
        val outputData = (result as ListenableWorker.Result.Success).outputData
        val parentOutput = outputData.getString(DynamicSimulationWorker.KEY_PARENT_OUTPUT)
        assertTrue(parentOutput != null && parentOutput.contains("Result from TestWorker"))
    }
}
