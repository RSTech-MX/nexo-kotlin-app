package com.rstech.inventory.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.rstech.inventory.data.remote.dto.ProductDto
import com.rstech.inventory.data.remote.dto.toDomain
import com.rstech.inventory.data.session.ActiveBusinessProvider
import com.rstech.inventory.domain.model.Product
import com.rstech.inventory.domain.repository.ProductRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val activeBusinessProvider: ActiveBusinessProvider,
    private val firestore: FirebaseFirestore
) : ProductRepository {

    private suspend fun productsCollection() =
        firestore.collection("usuarios")
            .document(activeBusinessProvider.getOwnerId().getOrThrow())
            .collection("productos")

    override fun getProductsStream(): Flow<List<Product>> = callbackFlow {
        var listener: ListenerRegistration? = null

        val job = launch {
            try {
                val ref = productsCollection()
                    .orderBy("nombre", Query.Direction.ASCENDING)

                listener = ref.addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }

                    val products = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            val dto = doc.toObject(ProductDto::class.java)
                            dto?.id = doc.id
                            dto?.toDomain()
                        } catch (_: Exception) {
                            null
                        }
                    } ?: emptyList()

                    trySend(products)
                }
            } catch (_: Exception) {
                trySend(emptyList())
            }
        }

        awaitClose {
            listener?.remove()
            job.cancel()
        }
    }

    override suspend fun getProductsOnce(): Result<List<Product>> = runCatching {
        val snapshot = productsCollection()
            .orderBy("nombre", Query.Direction.ASCENDING)
            .get()
            .await()

        snapshot.documents.mapNotNull { doc ->
            val dto = doc.toObject(ProductDto::class.java)
            dto?.id = doc.id
            dto?.toDomain()
        }
    }

    override suspend fun addProduct(product: Product): Result<Unit> = runCatching {
        val context = activeBusinessProvider.getContext().getOrThrow()
        val now = Timestamp.now()
        val productData = hashMapOf<String, Any>(
            "nombre" to product.name,
            "sku" to product.sku,
            "categoria" to product.category,
            "costo" to product.cost,
            "precio" to product.price,
            "cantidad" to product.stock,
            "stock_minimo" to product.minStock,
            "unidad" to product.unit.ifBlank { "unidad" },
            "descripcion" to product.description,
            "activo" to product.isActive,
            "creado_por_id" to context.currentUserId,
            "creado_por_nombre" to context.currentUserName,
            "fecha_creacion" to now,
            "fecha_actualizacion" to now
        )
        firestore.collection("usuarios")
            .document(context.ownerId)
            .collection("productos")
            .add(productData)
            .await()
    }

    override suspend fun updateProduct(product: Product): Result<Unit> = runCatching {
        val context = activeBusinessProvider.getContext().getOrThrow()
        val updateData = hashMapOf<String, Any>(
            "nombre" to product.name,
            "sku" to product.sku,
            "categoria" to product.category,
            "costo" to product.cost,
            "precio" to product.price,
            "cantidad" to product.stock,
            "stock_minimo" to product.minStock,
            "unidad" to product.unit.ifBlank { "unidad" },
            "descripcion" to product.description,
            "activo" to product.isActive,
            "actualizado_por_id" to context.currentUserId,
            "fecha_actualizacion" to Timestamp.now()
        )
        firestore.collection("usuarios")
            .document(context.ownerId)
            .collection("productos")
            .document(product.id)
            .update(updateData)
            .await()
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> = runCatching {
        val ownerId = activeBusinessProvider.getOwnerId().getOrThrow()
        firestore.collection("usuarios")
            .document(ownerId)
            .collection("productos")
            .document(productId)
            .delete()
            .await()
    }
}