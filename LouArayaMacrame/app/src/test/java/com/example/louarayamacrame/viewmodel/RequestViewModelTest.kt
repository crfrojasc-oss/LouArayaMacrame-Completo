package com.example.louarayamacrame.viewmodel

import com.example.louarayamacrame.data.remote.BackendRepository
import com.example.louarayamacrame.model.CustomRequest
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole
import com.example.louarayamacrame.ui.viewmodel.RequestViewModel
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RequestViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val mockRequestsFlow = MutableStateFlow<List<CustomRequest>>(emptyList())
    private lateinit var viewModel: RequestViewModel

    private val sampleUser = UserProfile(
        id = "user_01",
        name = "Camila Silva",
        alias = "cami_silva",
        email = "camila@mail.com",
        passwordHash = "123456",
        phone = "955551234",
        role = UserRole.CLIENTE,
        avatarId = "avatar_1",
        avatarColorHex = 0xFFC86D51
    )

    private val sampleRequest1 = CustomRequest(
        id = "req_01",
        folio = "SOL-2026-001",
        userId = "user_01",
        userAlias = "cami_silva",
        eventType = "Matrimonio",
        dimensions = "250cm x 200cm",
        materialPreference = "Algodón 5mm",
        colorPalette = "Crudo / Dorado",
        requiredDate = "2026-12-20",
        comments = "Para altar principal",
        status = "Pendiente",
        createdAt = "2026-11-20",
        estimatedPrice = 150000.0
    )

    private val sampleRequest2 = CustomRequest(
        id = "req_02",
        folio = "SOL-2026-002",
        userId = "user_02",
        userAlias = "mati_boho",
        eventType = "Lámpara",
        dimensions = "80cm x 40cm",
        materialPreference = "Lino",
        colorPalette = "Tierra",
        requiredDate = "2026-12-15",
        comments = "Lámpara de techo",
        status = "Aprobado",
        createdAt = "2026-11-22",
        estimatedPrice = 45000.0
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(BackendRepository)
        every { BackendRepository.requests } returns mockRequestsFlow
        coEvery { BackendRepository.refreshRequests() } returns Unit
        mockRequestsFlow.value = listOf(sampleRequest1, sampleRequest2)
        viewModel = RequestViewModel()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(BackendRepository)
    }

    @Test
    fun `getRequestsForUser debe filtrar las solicitudes por el ID de usuario`() {
        val userRequests = viewModel.getRequestsForUser("user_01")

        userRequests shouldHaveSize 1
        userRequests.first().id shouldBe "req_01"
    }

    @Test
    fun `createRequest debe invocar BackendRepository y retornar la solicitud creada`() = runTest {
        coEvery {
            BackendRepository.createRequest(
                sampleUser,
                "Matrimonio",
                "250cm x 200cm",
                "Algodón 5mm",
                "Crudo / Dorado",
                "2026-12-20",
                "Para altar principal"
            )
        } returns sampleRequest1

        val result = viewModel.createRequest(
            sampleUser,
            "Matrimonio",
            "250cm x 200cm",
            "Algodón 5mm",
            "Crudo / Dorado",
            "2026-12-20",
            "Para altar principal"
        )

        result shouldBe sampleRequest1
        coVerify(exactly = 1) {
            BackendRepository.createRequest(
                sampleUser,
                "Matrimonio",
                "250cm x 200cm",
                "Algodón 5mm",
                "Crudo / Dorado",
                "2026-12-20",
                "Para altar principal"
            )
        }
    }

    @Test
    fun `updateStatus debe delegar en BackendRepository`() {
        coEvery { BackendRepository.updateRequestStatus("req_01", "Aprobado") } returns Unit

        viewModel.updateStatus("req_01", "Aprobado")

        coVerify(exactly = 1) { BackendRepository.updateRequestStatus("req_01", "Aprobado") }
    }
}
