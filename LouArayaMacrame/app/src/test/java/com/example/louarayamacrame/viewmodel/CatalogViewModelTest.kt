package com.example.louarayamacrame.viewmodel

import com.example.louarayamacrame.data.remote.BackendRepository
import com.example.louarayamacrame.model.MacrameProduct
import com.example.louarayamacrame.ui.viewmodel.CatalogViewModel
import io.kotest.matchers.collections.shouldContainExactly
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
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val mockProductsFlow = MutableStateFlow<List<MacrameProduct>>(emptyList())
    private lateinit var viewModel: CatalogViewModel

    private val sampleProduct1 = MacrameProduct(
        id = "prod_01",
        name = "Arco Nupcial",
        category = "Matrimonios",
        price = 180000.0,
        description = "Arco de macramé",
        dimensions = "200cm x 180cm",
        materials = "Algodón",
        isAvailable = true,
        isFavorite = true,
        isCustomOrder = false,
        qrCodeId = "QR-MAC-01"
    )

    private val sampleProduct2 = MacrameProduct(
        id = "prod_02",
        name = "Porta Macetero Sol",
        category = "Interiores",
        price = 22000.0,
        description = "Soporte plantas",
        dimensions = "120cm",
        materials = "Algodón",
        isAvailable = true,
        isFavorite = false,
        isCustomOrder = false,
        qrCodeId = "QR-MAC-02"
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(BackendRepository)
        every { BackendRepository.products } returns mockProductsFlow
        mockProductsFlow.value = listOf(sampleProduct1, sampleProduct2)
        viewModel = CatalogViewModel()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(BackendRepository)
    }

    @Test
    fun `filteredProducts debe retornar todos los productos cuando la categoria es 'Todas'`() = runTest {
        viewModel.setCategory("Todas")
        viewModel.setSearchQuery("")

        val list = viewModel.filteredProducts.first { it.isNotEmpty() }
        list shouldHaveSize 2
    }

    @Test
    fun `filteredProducts debe filtrar correctamente por categoria`() = runTest {
        viewModel.setCategory("Matrimonios")

        val list = viewModel.filteredProducts.first { it.isNotEmpty() }
        list shouldHaveSize 1
        list.first().id shouldBe "prod_01"
    }

    @Test
    fun `filteredProducts debe filtrar correctamente por query de busqueda`() = runTest {
        viewModel.setCategory("Todas")
        viewModel.setSearchQuery("Sol")

        val list = viewModel.filteredProducts.first { it.isNotEmpty() }
        list shouldHaveSize 1
        list.first().id shouldBe "prod_02"
    }

    @Test
    fun `favoriteProducts debe retornar solo los productos marcados como favoritos`() = runTest {
        val list = viewModel.favoriteProducts.first { it.isNotEmpty() }
        list shouldHaveSize 1
        list.first().id shouldBe "prod_01"
    }

    @Test
    fun `toggleFavorite debe llamar a BackendRepository`() {
        coEvery { BackendRepository.toggleFavorite("prod_02") } returns Unit

        viewModel.toggleFavorite("prod_02")

        coVerify(exactly = 1) { BackendRepository.toggleFavorite("prod_02") }
    }

    @Test
    fun `getProductById debe delegar a BackendRepository`() {
        every { BackendRepository.findProductById("prod_01") } returns sampleProduct1

        val result = viewModel.getProductById("prod_01")

        result shouldBe sampleProduct1
        coVerify(exactly = 1) { BackendRepository.findProductById("prod_01") }
    }
}
