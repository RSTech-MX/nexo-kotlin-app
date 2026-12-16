package com.rstech.inventory.presentation.users

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.rstech.inventory.data.session.ActiveBusinessProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class UserItem(
    val id: String,
    val nombre: String,
    val nombreUsuario: String,
    val edad: String,
    val rol: String = "member",
    val activo: Boolean = true
)

@HiltViewModel
class UserListViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val firestore: FirebaseFirestore,
    private val activeBusinessProvider: ActiveBusinessProvider
) : ViewModel() {

    private val _isAdmin = MutableStateFlow<Boolean?>(null)
    val isAdmin: StateFlow<Boolean?> = _isAdmin.asStateFlow()

    private val _isMaster = MutableStateFlow(false)
    val isMaster: StateFlow<Boolean> = _isMaster.asStateFlow()

    private val _plan = MutableStateFlow("free")
    val plan: StateFlow<String> = _plan.asStateFlow()

    private val _users = MutableStateFlow<List<UserItem>>(emptyList())
    val users: StateFlow<List<UserItem>> = _users.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isCreatingMember = MutableStateFlow(false)
    val isCreatingMember: StateFlow<Boolean> = _isCreatingMember.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var usersListener: ListenerRegistration? = null

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            activeBusinessProvider.getContext()
                .onSuccess { context ->
                    val admin = context.isAdmin
                    val master = context.isMaster

                    _isAdmin.value = admin
                    _isMaster.value = master
                    _plan.value = context.plan

                    if (admin || master) {
                        loadUsers(
                            currentUserId = context.currentUserId,
                            isAdmin = admin
                        )
                    } else {
                        usersListener?.remove()
                        _users.value = emptyList()
                    }
                }
                .onFailure { error ->
                    _isAdmin.value = false
                    _isMaster.value = false
                    _errorMessage.value = error.message
                }

            _isLoading.value = false
        }
    }

    private fun loadUsers(currentUserId: String, isAdmin: Boolean) {
        usersListener?.remove()

        val query = if (isAdmin) {
            firestore.collection("usuarios")
        } else {
            firestore.collection("usuarios").whereEqualTo("ownerId", currentUserId)
        }

        usersListener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                _errorMessage.value = error.message
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val list = snapshot.documents
                    .filter { doc -> isAdmin || doc.id != currentUserId }
                    .map { doc ->
                        UserItem(
                            id = doc.id,
                            nombre = doc.getString("nombre") ?: "Sin nombre",
                            nombreUsuario = doc.getString("nombreUsuario")
                                ?: doc.getString("nombre_usuario")
                                ?: "",
                            edad = doc.get("edad")?.toString() ?: "",
                            rol = doc.getString("rol")
                                ?: doc.getString("role")
                                ?: "member",
                            activo = doc.getBoolean("activo") ?: true
                        )
                    }
                _users.value = list
            }
        }
    }

    fun addTeamMember(
        name: String,
        username: String,
        age: Int,
        email: String,
        password: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isCreatingMember.value = true
            _errorMessage.value = null
            _statusMessage.value = null

            var secondaryAuth: FirebaseAuth? = null

            try {
                val context = activeBusinessProvider.getContext().getOrThrow()
                if (!context.isMaster && !context.isAdmin) {
                    throw IllegalStateException("Solo el dueño (Master) puede agregar miembros.")
                }
                if (!context.isUnlimited && !context.isAdmin) {
                    throw IllegalStateException("Necesitas el Plan Unlimited para agregar miembros.")
                }

                val cleanName = name.trim()
                val cleanUsername = username.trim()
                val cleanEmail = email.trim()
                val cleanPassword = password.trim()

                if (
                    cleanName.isBlank() ||
                    cleanUsername.isBlank() ||
                    cleanEmail.isBlank() ||
                    cleanPassword.length < 6
                ) {
                    throw IllegalArgumentException(
                        "Completa todos los campos (contraseña de mínimo 6 caracteres)."
                    )
                }

                val secondaryApp = getOrCreateSecondaryApp()
                secondaryAuth = FirebaseAuth.getInstance(secondaryApp)

                val authResult = secondaryAuth
                    .createUserWithEmailAndPassword(cleanEmail, cleanPassword)
                    .await()

                val newUid = authResult.user?.uid
                    ?: throw IllegalStateException("No se pudo obtener el UID del nuevo miembro.")

                val ownerTargetId = if (context.isMaster) context.currentUserId else context.ownerId

                val memberDoc = hashMapOf<String, Any>(
                    "uid" to newUid,
                    "nombre" to cleanName,
                    "nombre_usuario" to cleanUsername,
                    "nombreUsuario" to cleanUsername,
                    "edad" to age,
                    "correo" to cleanEmail,
                    "rol" to "member",
                    "plan" to "unlimited",
                    "ownerId" to ownerTargetId,
                    "activo" to true,
                    "fecha_creacion" to Timestamp.now()
                )

                firestore.collection("usuarios")
                    .document(newUid)
                    .set(memberDoc)
                    .await()

                _statusMessage.value = "Miembro $cleanName agregado al equipo."
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "No se pudo agregar al miembro."
            } finally {
                try {
                    secondaryAuth?.signOut()
                } catch (_: Exception) {
                }
                _isCreatingMember.value = false
            }
        }
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            _errorMessage.value = null
            _statusMessage.value = null
            try {
                firestore.collection("usuarios").document(userId).delete().await()
                _statusMessage.value = "Usuario eliminado."
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "No se pudo eliminar el usuario."
            }
        }
    }

    fun updateUser(
        userId: String,
        name: String,
        username: String,
        age: Int,
        active: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _errorMessage.value = null
            _statusMessage.value = null

            try {
                val cleanName = name.trim()
                val cleanUsername = username.trim()
                if (cleanName.isBlank() || cleanUsername.isBlank() || age <= 0) {
                    throw IllegalArgumentException("Completa nombre, usuario y una edad válida.")
                }

                val updates = hashMapOf<String, Any>(
                    "nombre" to cleanName,
                    "nombre_usuario" to cleanUsername,
                    "nombreUsuario" to cleanUsername,
                    "edad" to age,
                    "activo" to active,
                    "fecha_actualizacion" to Timestamp.now()
                )

                firestore.collection("usuarios")
                    .document(userId)
                    .update(updates)
                    .await()

                _statusMessage.value = "Usuario $cleanName actualizado."
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "No se pudo actualizar el usuario."
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _statusMessage.value = null
    }

    private fun getOrCreateSecondaryApp(): FirebaseApp {
        val secondaryName = "SecondaryMemberAuth"
        return try {
            FirebaseApp.getInstance(secondaryName)
        } catch (_: IllegalStateException) {
            val primaryApp = FirebaseApp.getInstance()
            FirebaseApp.initializeApp(appContext, primaryApp.options, secondaryName)
        }
    }

    override fun onCleared() {
        super.onCleared()
        usersListener?.remove()
    }
}