package com.example.louarayamacrame.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.louarayamacrame.model.MacrameProduct
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [UserEntity::class, ProductEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "louaraya_macrame.db"
                )
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getDatabase(context)
                populateInitialData(database.userDao(), database.productDao())
            }
        }

        private suspend fun populateInitialData(userDao: UserDao, productDao: ProductDao) {
            // Seed initial users
            val admin = UserProfile(
                id = "admin_01",
                name = "Lou Araya (Administración)",
                alias = "lou_admin",
                email = "admin@louaraya.cl",
                passwordHash = "admin123",
                phone = "+56 9 8765 4321",
                role = UserRole.ADMIN,
                avatarId = "avatar_admin",
                avatarColorHex = 0xFF8B5A2B
            ).toEntity()

            val client1 = UserProfile(
                id = "user_01",
                name = "Camila Silva",
                alias = "cami_silva",
                email = "camila@mail.com",
                passwordHash = "123456",
                phone = "+56 9 5555 1234",
                role = UserRole.CLIENTE,
                avatarId = "avatar_1",
                avatarColorHex = 0xFFC86D51
            ).toEntity()

            val client2 = UserProfile(
                id = "user_02",
                name = "Matías Morales",
                alias = "mati_boho",
                email = "matias@mail.com",
                passwordHash = "123456",
                phone = "+56 9 4444 8888",
                role = UserRole.CLIENTE,
                avatarId = "avatar_2",
                avatarColorHex = 0xFF7A8B7B
            ).toEntity()

            userDao.insertUsers(listOf(admin, client1, client2))

            // Seed initial products
            val sampleProducts = listOf(
                MacrameProduct(
                    id = "prod_01",
                    name = "Arco Nupcial 'Brisa de Cobre'",
                    category = "Matrimonios",
                    price = 180000.0,
                    description = "Estructura monumental tejida a mano en hilo de algodón de 5mm con detalles en madera nativa chilena y flecos largos.",
                    dimensions = "220 cm alto x 180 cm ancho",
                    materials = "Algodón 100% natural recuperado, argollas de madera de roble",
                    isAvailable = true,
                    isFavorite = true
                ).toEntity(),
                MacrameProduct(
                    id = "prod_02",
                    name = "Tapiz de Pared 'Bosque Nativo'",
                    category = "Interiores",
                    price = 65000.0,
                    description = "Tapiz artesanal con diseño geométrico y tonos tierra, suspendido sobre una rama natural seleccionada de la cordillera.",
                    dimensions = "110 cm alto x 80 cm ancho",
                    materials = "Cordoncillo de algodón 4mm, varilla de avellano",
                    isAvailable = true,
                    isFavorite = false
                ).toEntity(),
                MacrameProduct(
                    id = "prod_03",
                    name = "Lámpara Colgante 'Sol del Sur'",
                    category = "Festivales",
                    price = 48000.0,
                    description = "Lámpara de macramé con ondas envolventes que filtran la luz cálida proyectando patrones geométricos en las paredes.",
                    dimensions = "70 cm largo x 40 cm diámetro",
                    materials = "Estructura metálica inoxidable, cordel de algodón ecocertificado",
                    isAvailable = true,
                    isFavorite = true
                ).toEntity(),
                MacrameProduct(
                    id = "prod_04",
                    name = "Camino de Mesa 'Fiesta Silvestre'",
                    category = "Matrimonios",
                    price = 35000.0,
                    description = "Camino de mesa calado ideal para banquetes y cenas rústicas chic, lavable y de alta firmeza.",
                    dimensions = "200 cm largo x 35 cm ancho",
                    materials = "Hilo de lino y algodón beige",
                    isAvailable = true,
                    isFavorite = false
                ).toEntity()
            )

            productDao.insertProducts(sampleProducts)
        }
    }
}
