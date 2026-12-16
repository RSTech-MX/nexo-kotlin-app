package com.rstech.inventory.data.repository

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.rstech.inventory.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override val authStateStream: Flow<Boolean> = callbackFlow {
        trySend(auth.currentUser != null)

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser != null)
        }

        auth.addAuthStateListener(listener)

        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    override fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    override suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password.trim()).await()
    }

    override suspend fun loginWithGoogle(idToken: String): Result<Unit> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val authResult = auth.signInWithCredential(credential).await()
        val firebaseUser = authResult.user
            ?: throw IllegalStateException("No se obtuvo la información del usuario de Google")

        val uid = firebaseUser.uid
        val userDocRef = firestore.collection("usuarios").document(uid)
        val snapshot = userDocRef.get().await()

        val email = firebaseUser.email.orEmpty().trim()
        val displayName = firebaseUser.displayName.orEmpty().trim()
        val suggestedUsername = email.substringBefore("@").ifBlank { "usuario_${uid.take(6)}" }

        val existingUsername = snapshot.getString("nombreUsuario")
        val existingAge = snapshot.getLong("edad")?.toInt()
        val existingPlan = snapshot.getString("plan")
        val existingRole = snapshot.getString("rol")
        val existingOwnerId = snapshot.getString("ownerId")
        val existingActive = snapshot.getBoolean("activo")

        val datosUsuario = hashMapOf<String, Any>(
            "uid" to uid,
            "nombre" to if (displayName.isNotBlank()) displayName else (snapshot.getString("nombre") ?: ""),
            "nombreUsuario" to if (!existingUsername.isNullOrBlank()) existingUsername else suggestedUsername,
            "edad" to (existingAge ?: 0),
            "correo" to if (email.isNotBlank()) email else (snapshot.getString("correo") ?: ""),
            "plan" to (existingPlan ?: "free"),
            "rol" to (existingRole ?: "master"),
            "ownerId" to (existingOwnerId ?: uid),
            "activo" to (existingActive ?: true)
        )

        userDocRef.set(datosUsuario, SetOptions.merge()).await()
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    override suspend fun registrarUsuario(
        nombre: String,
        nombreUsuario: String,
        edad: Int,
        correo: String,
        password: String
    ): Result<Unit> = runCatching {
        val authResult = auth.createUserWithEmailAndPassword(correo.trim(), password.trim()).await()
        val uid = authResult.user?.uid ?: throw IllegalStateException("No se obtuvo el UID del usuario")

        val datosUsuario = hashMapOf<String, Any>(
            "uid" to uid,
            "nombre" to nombre.trim(),
            "nombreUsuario" to nombreUsuario.trim(),
            "edad" to edad,
            "correo" to correo.trim(),
            "plan" to "free",
            "rol" to "master",
            "ownerId" to uid,
            "activo" to true
        )

        firestore.collection("usuarios")
            .document(uid)
            .set(datosUsuario, SetOptions.merge())
            .await()
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        auth.signOut()
    }

    override suspend fun updateEmail(newEmail: String, currentPassword: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("Usuario no autenticado")
        val currentEmail = user.email ?: throw IllegalStateException("El usuario no tiene un correo registrado")

        val credential = EmailAuthProvider.getCredential(currentEmail, currentPassword)
        user.reauthenticate(credential).await()

        user.updateEmail(newEmail.trim()).await()

        firestore.collection("usuarios")
            .document(user.uid)
            .update("correo", newEmail.trim())
            .await()
    }
}