package com.rstech.inventory.presentation.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.rstech.inventory.data.session.ActiveBusinessProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class PlanUiState(
    val isLoading: Boolean = true,
    val isUpdating: Boolean = false,
    val currentPlan: String = "free",
    val role: String = "master",
    val userName: String = "",
    val message: String? = null,
    val errorMessage: String? = null
) {
    val isUnlimited: Boolean get() = currentPlan == "unlimited"
    val isMaster: Boolean get() = role == "master" || role == "admin"
    val isMember: Boolean get() = role == "member"
}

@HiltViewModel
class PlanManagementViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val activeBusinessProvider: ActiveBusinessProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlanUiState())
    val uiState: StateFlow<PlanUiState> = _uiState.asStateFlow()

    init {
        loadPlanInfo()
    }

    fun loadPlanInfo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            activeBusinessProvider.getContext()
                .onSuccess { context ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentPlan = context.plan,
                            role = context.role,
                            userName = context.currentUserName
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo cargar el plan"
                        )
                    }
                }
        }
    }

    fun updatePlan(newPlan: String) {
        viewModelScope.launch {
            val context = activeBusinessProvider.getContext().getOrNull() ?: return@launch
            if (!context.isMaster && !context.isAdmin) {
                _uiState.update {
                    it.copy(errorMessage = "Solo el dueño de la cuenta puede cambiar el plan.")
                }
                return@launch
            }

            _uiState.update { it.copy(isUpdating = true, errorMessage = null, message = null) }

            try {
                firestore.collection("usuarios")
                    .document(context.currentUserId)
                    .update(
                        mapOf(
                            "plan" to newPlan,
                            "fecha_actualizacion_plan" to Timestamp.now()
                        )
                    )
                    .await()

                _uiState.update {
                    it.copy(
                        isUpdating = false,
                        currentPlan = newPlan,
                        message = if (newPlan == "unlimited") {
                            "¡Plan Unlimited activado! Ya puedes agregar y gestionar tu equipo."
                        } else {
                            "Plan cambiado a Free."
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isUpdating = false,
                        errorMessage = e.message ?: "Error al actualizar el plan"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(message = null, errorMessage = null) }
    }
}