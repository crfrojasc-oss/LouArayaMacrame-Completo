package com.example.louarayamacrame.viewmodel

import com.example.louarayamacrame.data.remote.BackendRepository
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole
import com.example.louarayamacrame.ui.viewmodel.AuthViewModel
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: AuthViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(BackendRepository)
        viewModel = AuthViewModel()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(BackendRepository)
    }

    @Test
    fun `login con campos vacios debe fallar y establecer error`() = runTest {
        val result = viewModel.login("", "")

        result.shouldBeFalse()
        viewModel.loginError.value.shouldNotBeNull()
        viewModel.loginError.value shouldBe "Por favor ingresa correo/alias y contraseña."
    }

    @Test
    fun `login con credenciales validas debe llamar a BackendRepository`() = runTest {
        val mockUser = UserProfile(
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
        coEvery { BackendRepository.login("camila@mail.com", "123456") } returns mockUser

        val result = viewModel.login("camila@mail.com", "123456")

        result.shouldBeTrue()
        viewModel.loginError.value.shouldBeNull()
        coVerify(exactly = 1) { BackendRepository.login("camila@mail.com", "123456") }
    }

    @Test
    fun `register con nombre corto debe mostrar error de validacion`() {
        viewModel.register(
            name = "Ana",
            alias = "alias_valido",
            email = "ana@mail.com",
            password = "password123",
            confirmPassword = "password123",
            phone = "+56 9 1234 5678",
            avatarId = "avatar_1"
        )

        viewModel.registerError.value shouldBe "El nombre y el alias deben tener al menos 5 caracteres."
        viewModel.registerSuccess.value.shouldBeFalse()
    }

    @Test
    fun `register con telefono invalido debe mostrar error`() {
        viewModel.register(
            name = "Nombre Valido",
            alias = "alias_valido",
            email = "test@mail.com",
            password = "password123",
            confirmPassword = "password123",
            phone = "123", // Telefono de menos de 9 digitos
            avatarId = "avatar_1"
        )

        viewModel.registerError.value shouldBe "El teléfono debe tener 9 dígitos."
        viewModel.registerSuccess.value.shouldBeFalse()
    }

    @Test
    fun `register con contrasenas no coincidentes debe mostrar error`() {
        viewModel.register(
            name = "Nombre Valido",
            alias = "alias_valido",
            email = "test@mail.com",
            password = "password123",
            confirmPassword = "diferente123",
            phone = "912345678",
            avatarId = "avatar_1"
        )

        viewModel.registerError.value shouldBe "Las contraseñas no coinciden."
        viewModel.registerSuccess.value.shouldBeFalse()
    }

    @Test
    fun `logout debe invocar logout en BackendRepository`() {
        coEvery { BackendRepository.logout() } returns Unit

        viewModel.logout()

        coVerify(exactly = 1) { BackendRepository.logout() }
    }

    @Test
    fun `clearErrors debe reiniciar estado de errores`() {
        viewModel.register(
            name = "Short",
            alias = "short",
            email = "email@mail.com",
            password = "123",
            confirmPassword = "123",
            phone = "123",
            avatarId = "avatar_1"
        )
        viewModel.registerError.value.shouldNotBeNull()

        viewModel.clearErrors()

        viewModel.registerError.value.shouldBeNull()
        viewModel.loginError.value.shouldBeNull()
        viewModel.registerSuccess.value.shouldBeFalse()
    }
}
