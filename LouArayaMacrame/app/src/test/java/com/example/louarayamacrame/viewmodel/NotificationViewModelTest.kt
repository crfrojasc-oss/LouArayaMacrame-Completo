package com.example.louarayamacrame.viewmodel

import com.example.louarayamacrame.data.remote.BackendRepository
import com.example.louarayamacrame.model.AppNotification
import com.example.louarayamacrame.ui.viewmodel.NotificationViewModel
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
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val mockNotificationsFlow = MutableStateFlow<List<AppNotification>>(emptyList())
    private lateinit var viewModel: NotificationViewModel

    private val notif1 = AppNotification(
        id = "notif_01",
        title = "Nueva Colección",
        message = "Descubre Lámparas & Tapices",
        date = "2026-11-24",
        type = "Campaña",
        isRead = false
    )

    private val notif2 = AppNotification(
        id = "notif_02",
        title = "Solicitud Aprobada",
        message = "Tu presupuesto ha sido actualizado",
        date = "2026-11-23",
        type = "Solicitud",
        isRead = true
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(BackendRepository)
        every { BackendRepository.notifications } returns mockNotificationsFlow
        coEvery { BackendRepository.refreshNotifications() } returns Unit
        mockNotificationsFlow.value = listOf(notif1, notif2)
        viewModel = NotificationViewModel()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(BackendRepository)
    }

    @Test
    fun `unreadCount debe calcular correctamente las notificaciones no leidas`() = runTest {
        val count = viewModel.unreadCount.first()
        count shouldBe 1
    }

    @Test
    fun `markAsRead debe delegar en BackendRepository`() {
        coEvery { BackendRepository.markNotificationRead("notif_01") } returns Unit

        viewModel.markAsRead("notif_01")

        coVerify(exactly = 1) { BackendRepository.markNotificationRead("notif_01") }
    }

    @Test
    fun `markAllAsRead debe delegar en BackendRepository`() {
        coEvery { BackendRepository.markAllNotificationsRead() } returns Unit

        viewModel.markAllAsRead()

        coVerify(exactly = 1) { BackendRepository.markAllNotificationsRead() }
    }
}
