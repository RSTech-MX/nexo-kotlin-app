package com.rstech.inventory.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.rstech.inventory.data.remote.dto.PurchaseDto
import com.rstech.inventory.data.remote.dto.toDomain
import com.rstech.inventory.data.session.ActiveBusinessProvider
import com.rstech.inventory.domain.model.Purchase
import com.rstech.inventory.domain.repository.PurchaseRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class PurchaseRepositoryImpl @Inject constructor(
    private val activeBusinessProvider: ActiveBusinessProvider,
    private val firestore: FirebaseFirestore
) : PurchaseRepository {

    private suspend fun purchasesCollection() =
        firestore.collection("usuarios")
            .document(activeBusinessProvider.getOwnerId().getOrThrow())
            .collection("compras")

    override suspend fun addPurchase(purchase: Purchase): Result<Unit> = runCatching {
        val context = activeBusinessProvider.getContext().getOrThrow()
        val purchaseData = hashMapOf<String, Any?>(
            "fecha de compra" to purchase.fechaCompra,
            "descripcion" to purchase.descripcion,
            "rfc provedor" to purchase.rfcProveedor,
            "provedor" to purchase.proveedor,
            "costo" to purchase.costo,
            "tipo de pago" to purchase.tipoPago,
            "tipo de tarjeta" to purchase.tipoTarjeta,
            "ticket" to purchase.ticket,
            "fecha de factura" to purchase.fechaFactura,
            "folio fiscal" to purchase.folioFiscal,
            "set" to purchase.set,
            "imagen" to purchase.imagen,
            "creado_por_id" to context.currentUserId,
            "creado_por_nombre" to context.currentUserName,
            "fecha" to Timestamp.now()
        )
        firestore.collection("usuarios")
            .document(context.ownerId)
            .collection("compras")
            .add(purchaseData)
            .await()
    }

    override fun getPurchasesStream(): Flow<List<Purchase>> = callbackFlow {
        var listener: com.google.firebase.firestore.ListenerRegistration? = null

        val job = launch {
            try {
                val ref = purchasesCollection()
                    .orderBy("fecha", Query.Direction.DESCENDING)

                listener = ref.addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }

                    val purchases = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            val dto = doc.toObject(PurchaseDto::class.java)
                            dto?.id = doc.id
                            dto?.toDomain()
                        } catch (_: Exception) {
                            null
                        }
                    } ?: emptyList()

                    trySend(purchases)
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
    override suspend fun getAllPurchases(): Result<List<Purchase>> = runCatching {
        val snapshot = purchasesCollection()
            .orderBy("fecha", Query.Direction.DESCENDING)
            .get()
            .await()

        snapshot.documents.mapNotNull { doc ->
            val dto = doc.toObject(PurchaseDto::class.java)
            dto?.id = doc.id
            dto?.toDomain()
        }
    }
}