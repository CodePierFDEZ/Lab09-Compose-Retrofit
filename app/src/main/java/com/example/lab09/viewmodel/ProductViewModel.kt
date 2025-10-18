package com.example.lab09.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab09.ProductApiService
import com.example.lab09.ProductModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Definimos los posibles estados de la interfaz (UI)
sealed class ProductUiState {
    object Loading : ProductUiState()
    data class Success(val products: List<ProductModel>) : ProductUiState()
    data class Error(val message: String) : ProductUiState()
}

class ProductViewModel(private val api: ProductApiService) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductUiState>(ProductUiState.Loading)
    val uiState: StateFlow<ProductUiState> = _uiState

    fun loadProducts() {
        viewModelScope.launch {
            try {
                _uiState.value = ProductUiState.Loading
                val response = api.getAllProducts()
                _uiState.value = ProductUiState.Success(response.products)
            } catch (e: Exception) {
                _uiState.value = ProductUiState.Error("Error al cargar los productos")
                e.printStackTrace()
            }
        }
    }
}
