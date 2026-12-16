package com.rstech.inventory.data.session

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.rstech.inventory.domain.model.ActiveBusinessContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActiveBusinessProvider @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun getContext(): Result<ActiveBusinessContext> = runCatching {
        val firebaseUser = auth.currentUser
            ?: throw IllegalStateException("No hay sesión activa")

        val uid = firebaseUser.uid
        val snapshot = firestore.collection("usuarios").document(uid).get().await()

        val name = snapshot.getString("nombre")
            ?.takeIf { it.isNotBlank() }
            ?: firebaseUser.displayName?.takeIf { it.isNotBlank() }
            ?: firebaseUser.email?.substringBefore("@")
            ?: "Usuario"

        val rawRole = (snapshot.getString("rol") ?: snapshot.getString("role") ?: "")
            .trim()
            .lowercase()

        val role = when {
            rawRole.isBlank() || rawRole == "user" -> "master"
            else -> rawRole
        }

        val plan = (snapshot.getString("plan") ?: "free")
            .trim()
            .lowercase()
            .ifBlank { "free" }

        val ownerId = snapshot.getString("ownerId")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: uid

        val isActive = snapshot.getBoolean("activo") ?: true

        if (!isActive) {
            throw IllegalStateException("Tu cuenta está desactivada. Contacta al administrador del negocio.")
        }

        ActiveBusinessContext(
            currentUserId = uid,
            currentUserName = name,
            ownerId = ownerId,
            role = role,
            plan = plan,
            isActive = isActive
        )
    }

    suspend fun getOwnerId(): Result<String> = getContext().map { it.ownerId }
}