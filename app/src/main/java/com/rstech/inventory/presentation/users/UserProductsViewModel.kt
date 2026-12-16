package com.rstech.inventory.presentation.users

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rstech.inventory.domain.model.Product
import com.rstech.inventory.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserProductsUiState(
    val isLoading: Boolean = true,
    val products: List<Product> = emptyList(),
    val recentProducts: List<Product> = emptyList(),
    val totalInventoryValue: Double = 0.0,
    val errorMessage: String? = null,
)

@HiltViewModel
class UserProductsViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val userId: String = savedStateHandle.get<String>("userId").orEmpty()

    private val _uiState = MutableStateFlow(UserProductsUiState(isLoading = true))
    val uiState: StateFlow<UserProductsUiState> = _uiState.asStateFlow()

    init {
        observeProducts()
    }

    private fun observeProducts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            productRepository.getProductsByUserStream(userId)
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Error al cargar productos",
                    )
                }
                .collect { rawProducts ->
                    val userProducts = if (userId.isBlank()) {
                        rawProducts
                    } else {
                        rawProducts.filter { it.createdById == userId }
                    }

                    val sorted = userProducts.sortedByDescending { it.createdAt?.time ?: 0L }
                    val totalValue = sorted.sumOf { it.cost * it.stock }

                    _uiState.value = _uiState.value.copy(
                        products = sorted,
                        recentProducts = sorted.take(5),
                        totalInventoryValue = totalValue,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
        }
    }
}