package com.example.louarayamacrame.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.louarayamacrame.model.MacrameProduct
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userIdString: String,
    val name: String,
    val alias: String,
    val email: String,
    val passwordHash: String,
    val phone: String,
    val role: String, // "CLIENTE", "ADMIN"
    val avatarId: String,
    val avatarColorHex: Long
)

fun UserEntity.toDomain(): UserProfile {
    val userRole = try {
        UserRole.valueOf(role)
    } catch (e: Exception) {
        UserRole.CLIENTE
    }
    return UserProfile(
        id = userIdString,
        name = name,
        alias = alias,
        email = email,
        passwordHash = passwordHash,
        phone = phone,
        role = userRole,
        avatarId = avatarId,
        avatarColorHex = avatarColorHex
    )
}

fun UserProfile.toEntity(): UserEntity {
    return UserEntity(
        userIdString = id,
        name = name,
        alias = alias,
        email = email,
        passwordHash = passwordHash,
        phone = phone,
        role = role.name,
        avatarId = avatarId,
        avatarColorHex = avatarColorHex
    )
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productIdString: String,
    val name: String,
    val category: String,
    val price: Double,
    val description: String,
    val dimensions: String,
    val materials: String,
    val isAvailable: Boolean = true,
    val isFavorite: Boolean = false,
    val isCustomOrder: Boolean = false
)

fun ProductEntity.toDomain(): MacrameProduct {
    return MacrameProduct(
        id = productIdString,
        name = name,
        category = category,
        price = price,
        description = description,
        dimensions = dimensions,
        materials = materials,
        isAvailable = isAvailable,
        isFavorite = isFavorite,
        isCustomOrder = isCustomOrder
    )
}

fun MacrameProduct.toEntity(): ProductEntity {
    return ProductEntity(
        productIdString = id,
        name = name,
        category = category,
        price = price,
        description = description,
        dimensions = dimensions,
        materials = materials,
        isAvailable = isAvailable,
        isFavorite = isFavorite,
        isCustomOrder = isCustomOrder
    )
}
