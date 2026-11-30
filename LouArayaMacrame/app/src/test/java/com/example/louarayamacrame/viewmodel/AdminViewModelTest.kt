package com.example.louarayamacrame.viewmodel

import com.example.louarayamacrame.data.QrRepository
import com.example.louarayamacrame.data.remote.BackendRepository
import com.example.louarayamacrame.model.MacrameCampaign
import com.example.louarayamacrame.model.MacrameProduct
import com.example.louarayamacrame.model.QrScanHistoryItem
import com.example.louarayamacrame.ui.viewmodel.AdminViewModel
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.slot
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
class AdminViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val mockCampaignsFlow = MutableStateFlow<List<MacrameCampaign>>(emptyList())
    private val mockScanHistoryFlow = MutableStateFlow<List<QrScanHistoryItem>>(emptyList())
    private lateinit var viewModel: AdminViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(BackendRepository)
        mockkObject(QrRepository)
        every { BackendRepository.campaigns } returns mockCampaignsFlow
        every { QrRepository.scanHistory } returns mockScanHistoryFlow
        viewModel = AdminViewModel()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(BackendRepository)
        unmockkObject(QrRepository)
    }

    @Test
    fun `saveProduct debe invocar BackendRepository saveProduct`() = runTest {
        coEvery { BackendRepository.findProductById("prod_01") } returns null
        coEvery { BackendRepository.saveProduct(any()) } returns Unit

        viewModel.saveProduct(
            id = "prod_01",
            name = "Nuevo Tapiz",
            category = "Interiores",
            price = 50000.0,
            description = "Descripción del tapiz",
            dimensions = "100cm x 80cm",
            materials = "Hilo de algodón",
            isAvailable = true,
            isCustomOrder = false,
            qrCodeId = "QR-NEW-01"
        )

        coVerify(exactly = 1) { BackendRepository.saveProduct(any()) }
    }

    @Test
    fun `saveProduct debe conservar la imagen existente al editar`() = runTest {
        val existingProduct = MacrameProduct(
            id = "prod_01",
            name = "Arco Nupcial",
            category = "Matrimonios",
            price = 180000.0,
            description = "Arco artesanal",
            dimensions = "220 x 180 cm",
            materials = "Algodón",
            imageResourceName = "arco_nupcial"
        )
        val savedProduct = slot<MacrameProduct>()
        coEvery { BackendRepository.findProductById("prod_01") } returns existingProduct
        coEvery { BackendRepository.saveProduct(capture(savedProduct)) } returns Unit

        viewModel.saveProduct(
            id = "prod_01",
            name = "Arco Nupcial actualizado",
            category = "Matrimonios",
            price = 190000.0,
            description = "Arco artesanal",
            dimensions = "220 x 180 cm",
            materials = "Algodón",
            isAvailable = true,
            isCustomOrder = false,
            qrCodeId = "QR-MAC-01"
        )

        savedProduct.captured.imageResourceName shouldBe "arco_nupcial"
    }

    @Test
    fun `deleteProduct debe invocar BackendRepository deleteProduct`() = runTest {
        coEvery { BackendRepository.deleteProduct("prod_01") } returns Unit

        viewModel.deleteProduct("prod_01")

        coVerify(exactly = 1) { BackendRepository.deleteProduct("prod_01") }
    }

    @Test
    fun `createCampaign debe invocar BackendRepository createCampaign`() = runTest {
        coEvery {
            BackendRepository.createCampaign(
                "Especial Navidad",
                "Descuentos en tapices",
                "Navidad",
                "2026-12-01",
                "2026-12-25",
                "Oferta Navideña",
                true
            )
        } returns Unit

        viewModel.createCampaign(
            "Especial Navidad",
            "Descuentos en tapices",
            "Navidad",
            "2026-12-01",
            "2026-12-25",
            "Oferta Navideña",
            true
        )

        coVerify(exactly = 1) {
            BackendRepository.createCampaign(
                "Especial Navidad",
                "Descuentos en tapices",
                "Navidad",
                "2026-12-01",
                "2026-12-25",
                "Oferta Navideña",
                true
            )
        }
    }

    @Test
    fun `recordQrScan debe invocar QrRepository recordScan`() {
        val mockScanItem = QrScanHistoryItem(
            id = "scan_01",
            qrCode = "QR-MAC-01",
            productId = "prod_01",
            productName = "Arco Nupcial",
            scannedAt = "2026-11-24"
        )
        coEvery { QrRepository.recordScan("QR-MAC-01", any()) } returns mockScanItem

        viewModel.recordQrScan("QR-MAC-01", null)

        coVerify(exactly = 1) { QrRepository.recordScan("QR-MAC-01", null) }
    }
}
