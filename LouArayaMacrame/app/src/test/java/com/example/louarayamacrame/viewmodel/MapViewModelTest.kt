package com.example.louarayamacrame.viewmodel

import com.example.louarayamacrame.data.remote.BackendRepository
import com.example.louarayamacrame.model.EventShowroom
import com.example.louarayamacrame.ui.viewmodel.MapViewModel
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val mockEventsFlow = MutableStateFlow<List<EventShowroom>>(emptyList())
    private lateinit var viewModel: MapViewModel

    private val sampleEvent1 = EventShowroom(
        id = "event_01",
        title = "Feria de Artesanía Santiago",
        locationName = "Parque Bustamante",
        address = "Av. Bustamante 50",
        city = "Santiago",
        latitude = -33.4489,
        longitude = -70.6338,
        startDate = "2026-12-01",
        endDate = "2026-12-05",
        schedule = "10:00 - 20:00",
        standNumber = "Stand 12",
        description = "Feria artesanal navideña",
        status = "En curso",
        featuredCollection = "Navidad"
    )

    private val sampleEvent2 = EventShowroom(
        id = "event_02",
        title = "Showroom Viña del Mar",
        locationName = "Hotel Enjoy",
        address = "Av. San Martín 199",
        city = "Viña del Mar",
        latitude = -33.0153,
        longitude = -71.5511,
        startDate = "2026-12-10",
        endDate = "2026-12-12",
        schedule = "11:00 - 21:00",
        standNumber = "Stand 05",
        description = "Muestra de macramé de diseño",
        status = "Próximo",
        featuredCollection = "Colección Verano"
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(BackendRepository)
        every { BackendRepository.events } returns mockEventsFlow
        mockEventsFlow.value = listOf(sampleEvent1, sampleEvent2)
        viewModel = MapViewModel()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(BackendRepository)
    }

    @Test
    fun `filteredEvents debe retornar todos los eventos cuando no hay filtros aplicados`() = runTest {
        viewModel.setCity("Todas")
        viewModel.setStatus("Todos")
        viewModel.setSearchQuery("")

        val list = viewModel.filteredEvents.first { it.isNotEmpty() }
        list shouldHaveSize 2
    }

    @Test
    fun `filteredEvents debe filtrar por ciudad`() = runTest {
        viewModel.setCity("Santiago")

        val list = viewModel.filteredEvents.first { it.isNotEmpty() }
        list shouldHaveSize 1
        list.first().id shouldBe "event_01"
    }

    @Test
    fun `filteredEvents debe filtrar por estado`() = runTest {
        viewModel.setStatus("Próximo")

        val list = viewModel.filteredEvents.first { it.isNotEmpty() }
        list shouldHaveSize 1
        list.first().id shouldBe "event_02"
    }

    @Test
    fun `selectEvent debe actualizar el evento seleccionado`() {
        viewModel.selectEvent(sampleEvent2)

        viewModel.selectedEvent.value shouldBe sampleEvent2
    }

    @Test
    fun `addEvent debe agregar un evento y actualizar el seleccionado`() = runTest {
        coEvery { BackendRepository.addEvent(any()) } returns sampleEvent1

        viewModel.addEvent(
            title = "Feria de Artesanía Santiago",
            locationName = "Parque Bustamante",
            address = "Av. Bustamante 50",
            city = "Santiago",
            schedule = "10:00 - 20:00",
            standNumber = "Stand 12",
            description = "Feria artesanal navideña"
        )

        viewModel.selectedEvent.value shouldBe sampleEvent1
        coVerify(exactly = 1) { BackendRepository.addEvent(any()) }
    }
}
