package com.rstech.inventory.domain.repository

import com.rstech.inventory.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ProductRepository {

    // Obtener flujo en tiempo real (Equivalente al Stream/snapshots() de Flutter)
    fun getProductsStream(): Flow<List<Product>>

    // Obtener productos filtrados por usuario (implementación base hasta que el repositorio/modelo lo soporte directo)
    fun getProductsByUserStream(userId: String): Flow<List<Product>> {
        return getProductsStream().map { products ->
            if (userId.isBlank()) products else products
        }
    }

    // Obtener lista de productos una sola vez
    suspend fun getProductsOnce(): Result<List<Product>>

    // Agregar un producto nuevo
    suspend fun addProduct(product: Product): Result<Unit>

    // Actualizar un producto existente
    suspend fun updateProduct(product: Product): Result<Unit>

    // Eliminar un producto por ID
    suspend fun deleteProduct(productId: String): Result<Unit>
}