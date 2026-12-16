package com.rstech.inventory.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.rstech.inventory.data.remote.dto.UserDto
import com.rstech.inventory.data.remote.dto.toDomainUser
import com.rstech.inventory.data.remote.dto.toDomainUserProfile
import com.rstech.inventory.data.session.ActiveBusinessProvider
import com.rstech.inventory.domain.model.User
import com.rstech.inventory.domain.model.UserProfile
import com.rstech.inventory.domain.repository.UserRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val activeBusinessProvider: ActiveBusinessProvider
) : UserRepository {

    private val usersRef get() = firestore.collection("usuarios")

    override suspend fun registerUser(user: User, password: String): Result<Unit> = runCatching {
        val authResult = auth.createUserWithEmailAndPassword(user.email.trim(), password.trim()).await()
        val uid = authResult.user?.uid ?: throw IllegalStateException("UID nulo al crear usuario")

        val userMap = hashMapOf<String, Any>(
            "uid" to uid,
            "nombre" to user.name.trim(),
            "nombre_usuario" to user.username.trim(),
            "nombreUsuario" to user.username.trim(),
            "edad" to user.age,
            "correo" to user.email.trim(),
            "plan" to "free",
            "rol" to "master",
            "ownerId" to uid,
            "activo" to true,
            "fecha_creacion" to Timestamp.now()
        )

        usersRef.document(uid).set(userMap, SetOptions.merge()).await()
    }

    override suspend fun getUserRole(uid: String): Result<String> = runCatching {
        val snapshot = usersRef.document(uid).get().await()
        if (!snapshot.exists()) return@runCatching "master"
        snapshot.getString("rol") ?: snapshot.getString("role") ?: "master"
    }

    override fun getUsersStreamByRole(currentUid: String): Flow<List<User>> = callbackFlow {
        var listener: ListenerRegistration? = null

        val job = launch {
            try {
                val context = activeBusinessProvider.getContext().getOrThrow()
                val query: Query? = when (context.role) {
                    "admin" -> usersRef.orderBy("nombre", Query.Direction.ASCENDING)
                    "master" -> usersRef.whereEqualTo("ownerId", currentUid)
                    else -> null
                }

                if (query == null) {
                    trySend(emptyList())
                    return@launch
                }

                listener = query.addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val users = snapshot?.documents
                        ?.mapNotNull { doc ->
                            val dto = doc.toObject(UserDto::class.java)
                            dto?.uid = doc.id
                            dto?.toDomainUser()
                        }
                        ?.sortedBy { it.name.lowercase() }
                        ?: emptyList()
                    trySend(users)
                }
            } catch (e: Exception) {
                close(e)
            }
        }

        awaitClose {
            job.cancel()
            listener?.remove()
        }
    }

    override fun getUsersStream(): Flow<List<User>> = callbackFlow {
        var listener: ListenerRegistration? = null

        val job = launch {
            try {
                val context = activeBusinessProvider.getContext().getOrThrow()
                val query: Query = if (context.isAdmin) {
                    usersRef.orderBy("nombre", Query.Direction.ASCENDING)
                } else {
                    usersRef.whereEqualTo("ownerId", context.ownerId)
                }

                listener = query.addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val users = snapshot?.documents
                        ?.mapNotNull { doc ->
                            val dto = doc.toObject(UserDto::class.java)
                            dto?.uid = doc.id
                            dto?.toDomainUser()
                        }
                        ?.sortedBy { it.name.lowercase() }
                        ?: emptyList()
                    trySend(users)
                }
            } catch (e: Exception) {
                close(e)
            }
        }

        awaitClose {
            job.cancel()
            listener?.remove()
        }
    }

    override suspend fun updateUser(user: User): Result<Unit> = runCatching {
        val updates = hashMapOf<String, Any>(
            "nombre" to user.name.trim(),
            "nombre_usuario" to user.username.trim(),
            "nombreUsuario" to user.username.trim(),
            "edad" to user.age,
            "fecha_actualizacion" to Timestamp.now()
        )
        usersRef.document(user.uid).update(updates).await()
    }

    override suspend fun deleteUser(uid: String): Result<Unit> = runCatching {
        usersRef.document(uid).delete().await()
    }

    override suspend fun getUserProfile(uid: String): Result<UserProfile> = runCatching {
        val snapshot = usersRef.document(uid).get().await()
        val dto = snapshot.toObject(UserDto::class.java)
            ?: throw NoSuchElementException("Perfil no encontrado")
        dto.uid = snapshot.id
        dto.toDomainUserProfile()
    }

    override suspend fun updateUserProfile(
        uid: String,
        name: String,
        username: String,
        age: Int
    ): Result<Unit> = runCatching {
        val updates = hashMapOf<String, Any>(
            "nombre" to name.trim(),
            "nombre_usuario" to username.trim(),
            "nombreUsuario" to username.trim(),
            "edad" to age
        )
        usersRef.document(uid).update(updates).await()
    }

    override suspend fun changeEmail(
        newEmail: String,
        currentPassword: String
    ): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("No hay sesión activa")
        val userEmail = user.email ?: throw IllegalStateException("Correo actual de usuario no disponible")

        val credential = EmailAuthProvider.getCredential(userEmail, currentPassword)
        user.reauthenticate(credential).await()

        user.updateEmail(newEmail.trim()).await()

        usersRef.document(user.uid).update("correo", newEmail.trim()).await()
    }
}