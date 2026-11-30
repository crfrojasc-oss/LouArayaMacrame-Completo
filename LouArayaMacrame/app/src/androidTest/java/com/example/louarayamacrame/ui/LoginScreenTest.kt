package com.example.louarayamacrame.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.louarayamacrame.ui.screens.LoginScreen
import com.example.louarayamacrame.ui.theme.LouArayaMacrameTheme
import com.example.louarayamacrame.ui.viewmodel.AuthViewModel
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_MuestraCamposFormularioYBoton() {
        val authViewModel = AuthViewModel()

        composeTestRule.setContent {
            LouArayaMacrameTheme {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateBack = {},
                    onLoginSuccess = {},
                    onNavigateToRegister = {}
                )
            }
        }

        // Verifica que los elementos clave del formulario estén presentes
        composeTestRule.onNodeWithText("Correo electrónico o alias").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeTestRule.onNodeWithText("Iniciar Sesión").assertIsDisplayed()
    }

    @Test
    fun loginScreen_PermiteIngresarTextoEnCampos() {
        val authViewModel = AuthViewModel()

        composeTestRule.setContent {
            LouArayaMacrameTheme {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateBack = {},
                    onLoginSuccess = {},
                    onNavigateToRegister = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Correo electrónico o alias")
            .performTextInput("camila@mail.com")

        composeTestRule.onNodeWithText("Contraseña")
            .performTextInput("123456")

        composeTestRule.onNodeWithText("Iniciar Sesión").assertIsDisplayed()
    }
}
