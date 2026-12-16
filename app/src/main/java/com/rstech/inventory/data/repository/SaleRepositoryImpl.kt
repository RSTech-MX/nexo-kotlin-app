package com.rstech.inventory.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.rstech.inventory.data.remote.dto.SaleItemDto
import com.rstech.inventory.data.remote.dto.toDomain
import com.rstech.inventory.data.session.ActiveBusinessProvider
import com.rstech.inventory.domain.model.Sale
import com.rstech.inventory.domain.model.SaleItem
import com.rstech.inventory.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Date
import javax.inject.Inject

class SaleRepositoryImpl @Inject constructor(
    private val activeBusinessProvider: ActiveBusinessProvider,
    private val firestore: FirebaseFirestore
) : SaleRepository {

    private suspend fun businessDoc() =
        firestore.collection("usuarios")
            .document(activeBusinessProvider.getOwnerId().getOrThrow())

    private suspend fun salesCollection() =
        businessDoc().collection("ventas")

    override suspend fun registerSale(
        items: List<SaleItem>,
        total: Double,
        paymentMethod: String
    ): Result<Unit> = runCatching {
        val context = activeBusinessProvider.getContext().getOrThrow()
        val ownerBusinessDoc = firestore.collection("usuarios").document(context.ownerId)
        val ownerSalesRef = ownerBusinessDoc.collection("ventas")
        val ownerProductsRef = ownerBusinessDoc.collection("productos")

        val newSaleRef = ownerSalesRef.document()

        val productosMap = items.associate { item ->
            item.productId to hashMapOf(
                "nombre" to item.name,
                "precio" to item.price,
                "cantidad" to item.quantity,
                "subtotal" to item.subtotal
            )
        }

        val saleData = hashMapOf(
            "productos" to productosMap,
            "total" to total,
            "metodoPago" to paymentMethod,
            "vendedorId" to context.currentUserId,
            "vendedorNombre" to context.currentUserName,
            "fecha" to Timestamp.now()
        )

        newSaleRef.set(saleData).await()

        for (item in items) {
            val productDocRef = ownerProductsRef.document(item.productId)

            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(productDocRef)

                if (!snapshot.exists()) {
                    throw IllegalStateException("El producto '${item.name}' ya no existe")
                }

                val currentStock = snapshot.getLong("cantidad")?.toInt() ?: 0

                if (currentStock < item.quantity) {
                    throw IllegalStateException("Stock insuficiente para '${item.name}'. Disponible: $currentStock")
                }

                transaction.update(productDocRef, "cantidad", currentStock - item.quantity)
            }.await()
        }
    }

    override fun getSalesStream(
        startDate: Date,
        endDate: Date,
        paymentMethod: String
    ): Flow<List<Sale>> = flow {
        try {
            val ownerId = withTimeoutOrNull(5_000L) {
                activeBusinessProvider.getOwnerId().getOrThrow()
            } ?: throw IllegalStateException("Tiempo agotado obteniendo ownerId")

            val query: Query = firestore.collection("usuarios")
                .document(ownerId)
                .collection("ventas")
                .whereGreaterThanOrEqualTo("fecha", Timestamp(startDate))
                .whereLessThan("fecha", Timestamp(endDate))
                .orderBy("fecha", Query.Direction.DESCENDING)

            val snapshot = query.get().await()

            val salesList = snapshot.documents.mapNotNull { doc ->
                try {
                    mapDocumentToSale(doc, fallbackToSubcollection = false)
                } catch (e: Exception) {
                    Log.e("SaleRepo", "Error mapeando documento ${doc.id}", e)
                    null
                }
            }.filter { sale ->
                paymentMethod.equals("Todos", ignoreCase = true) ||
                        sale.paymentMethod.equals(paymentMethod, ignoreCase = true)
            }

            emit(salesList)
        } catch (e: Exception) {
            Log.e("SaleRepo", "Error obteniendo ventas", e)
            throw e
        }
    }

    override suspend fun getSalesWithDetails(
        startDate: Date,
        endDate: Date,
        paymentMethod: String
    ): Result<List<Sale>> = runCatching {
        val query: Query = salesCollection()
            .whereGreaterThanOrEqualTo("fecha", Timestamp(startDate))
            .whereLessThan("fecha", Timestamp(endDate))
            .orderBy("fecha", Query.Direction.DESCENDING)

        val salesSnap = query.get().await()

        salesSnap.documents.mapNotNull { doc ->
            try {
                mapDocumentToSale(doc, fallbackToSubcollection = true)
            } catch (_: Exception) {
                null
            }
        }.filter { sale ->
            paymentMethod.equals("Todos", ignoreCase = true) ||
                    sale.paymentMethod.equals(paymentMethod, ignoreCase = true)
        }
    }

    private suspend fun mapDocumentToSale(
        doc: DocumentSnapshot,
        fallbackToSubcollection: Boolean
    ): Sale? {
        val rawDate = try {
            doc.getTimestamp("fecha")?.toDate() ?: Date()
        } catch (_: Exception) {
            Date()
        }

        val rawPayment = (
                doc.getString("metodoPago")
                    ?: doc.getString("metodo_pago")
                    ?: doc.getString("paymentMethod")
                    ?: ""
                ).trim()

        val rawTotal = (doc.get("total") as? Number)?.toDouble() ?: 0.0
        val parsedItems = mutableListOf<SaleItem>()

        val productosRaw = doc.get("productos")
        if (productosRaw is Map<*, *>) {
            for ((key, value) in productosRaw) {
                if (value is Map<*, *>) {
                    val productId = key?.toString().orEmpty()
                    val name = value["nombre"]?.toString()
                        ?: value["name"]?.toString()
                        ?: "Producto"
                    val price = (value["precio"] as? Number)?.toDouble()
                        ?: (value["price"] as? Number)?.toDouble()
                        ?: 0.0
                    val quantity = (value["cantidad"] as? Number)?.toInt()
                        ?: (value["quantity"] as? Number)?.toInt()
                        ?: 0
                    val subtotal = (value["subtotal"] as? Number)?.toDouble()
                        ?: (price * quantity)

                    parsedItems.add(
                        SaleItem(
                            productId = productId,
                            name = name,
                            price = price,
                            quantity = quantity,
                            subtotal = subtotal
                        )
                    )
                }
            }
        }

        if (parsedItems.isEmpty() && fallbackToSubcollection) {
            val detailSnap = withTimeoutOrNull(4000L) {
                try {
                    doc.reference.collection("detalle").get().await()
                } catch (_: Exception) {
                    null
                }
            }

            detailSnap?.documents?.forEach { detailDoc ->
                try {
                    detailDoc.toObject(SaleItemDto::class.java)?.toDomain()?.let {
                        parsedItems.add(it)
                    }
                } catch (_: Exception) {
                }
            }
        }

        val totalItemsCount = parsedItems.sumOf { it.quantity }.let { sumQty ->
            if (sumQty > 0) sumQty else ((doc.get("cantidad_productos") as? Number)?.toInt() ?: 0)
        }

        val effectiveTotal = if (rawTotal > 0.0) {
            rawTotal
        } else {
            parsedItems.sumOf { if (it.subtotal > 0.0) it.subtotal else it.price * it.quantity }
        }

        return Sale(
            id = doc.id,
            total = effectiveTotal,
            paymentMethod = rawPayment,
            totalItems = totalItemsCount,
            date = rawDate,
            items = parsedItems
        )
    }
}