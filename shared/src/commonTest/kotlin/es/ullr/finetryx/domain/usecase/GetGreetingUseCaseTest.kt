package es.ullr.finetryx.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals

class GetGreetingUseCaseTest {
    @Test
    fun returnsTheMessageFromTheRepository() {
        val useCase = GetGreetingUseCase(
            object : GreetingRepository {
                override fun getGreeting() = GreetingMessage("Test greeting")
            },
        )

        assertEquals("Test greeting", useCase().value)
    }
}
