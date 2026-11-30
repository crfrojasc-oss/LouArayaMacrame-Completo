package com.example.louarayamacrame.ui

import com.example.louarayamacrame.BuildConfig
import com.example.louarayamacrame.ui.components.getProductImageUrl
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ProductImageTest {

    @Test
    fun `genera la URL del recurso publico del catalogo`() {
        getProductImageUrl("arco_nupcial") shouldBe
            "${BuildConfig.API_BASE_URL.trimEnd('/')}/images/productos/arco_nupcial.jpg"
    }

    @Test
    fun `rechaza nombres que no corresponden a imagenes del catalogo`() {
        getProductImageUrl("../arco_nupcial") shouldBe null
    }
}
