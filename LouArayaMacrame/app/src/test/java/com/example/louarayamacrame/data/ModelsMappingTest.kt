package com.example.louarayamacrame.data

import com.example.louarayamacrame.model.AppNotification
import com.example.louarayamacrame.model.CustomRequest
import com.example.louarayamacrame.model.EventShowroom
import com.example.louarayamacrame.model.MacrameCampaign
import com.example.louarayamacrame.model.MacrameCollection
import com.example.louarayamacrame.model.MacrameProduct
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ModelsMappingTest {

    @Test
    fun `UserProfile role displayName debe retornar la descripcion adecuada`() {
        UserRole.CLIENTE.displayName shouldBe "Cliente"
        UserRole.ADMIN.displayName shouldBe "Administrador"
    }

    @Test
    fun `MacrameProduct construccion y valores por defecto`() {
        val product = MacrameProduct(
            id = "prod_10",
            name = "Tapiz Muro",
            category = "Interiores",
            price = 45000.0,
            description = "Hermoso tapiz de macrame",
            dimensions = "100cm x 80cm",
            materials = "Algodón"
        )

        product.isAvailable.shouldBeTrue()
        product.isFavorite.shouldBeFalse()
        product.isCustomOrder.shouldBeFalse()
        product.qrCodeId shouldBe "QR-MAC-01"
    }

    @Test
    fun `CustomRequest construccion y valores por defecto`() {
        val request = CustomRequest(
            id = "req_10",
            folio = "SOL-2026-010",
            userId = "user_01",
            userAlias = "cami_silva",
            eventType = "Matrimonio",
            dimensions = "200cm x 150cm",
            materialPreference = "Algodón 5mm",
            colorPalette = "Blanco Crudo",
            requiredDate = "2026-12-25",
            comments = "Para altar",
            createdAt = "2026-11-24"
        )

        request.status shouldBe "Pendiente"
        request.estimatedPrice shouldBe 0.0
    }

    @Test
    fun `AppNotification estado por defecto`() {
        val notification = AppNotification(
            id = "notif_10",
            title = "Promoción de Verano",
            message = "Aprovecha descuentos en lámparas",
            date = "2026-11-24",
            type = "Campaña"
        )

        notification.isRead.shouldBeFalse()
        notification.targetRoute shouldBe "dashboard"
    }

    @Test
    fun `MacrameCampaign estado por defecto`() {
        val campaign = MacrameCampaign(
            id = "camp_01",
            title = "Especial Primavera",
            subtitle = "Lámparas y Tapices",
            category = "Festivales",
            startDate = "2026-11-01",
            endDate = "2026-11-30"
        )

        campaign.isActive.shouldBeTrue()
        campaign.badgeText shouldBe "Promoción Especial"
    }

    @Test
    fun `UserProfile construccion con valores por defecto`() {
        val user = UserProfile(
            id = "usr_99",
            name = "Juan Perez",
            alias = "jperez",
            email = "juan@mail.com",
            passwordHash = "hash123"
        )

        user.phone shouldBe "+56 9 1234 5678"
        user.role shouldBe UserRole.CLIENTE
        user.avatarId shouldBe "avatar_1"
        user.avatarColorHex shouldBe 0xFF7B2CBF
    }
}
