package com.example.lab09

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.lab09.viewmodel.ProductUiState
import com.example.lab09.viewmodel.ProductViewModel
import androidx.navigation.NavController


@Composable
fun ScreenProducts(
    servicio: ProductApiService,
    navController: NavController
) {
    val viewModel = remember { ProductViewModel(servicio) }

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        is ProductUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
                Text(
                    text = "Cargando productos...",
                    modifier = Modifier.padding(top = 80.dp)
                )
            }
        }

        is ProductUiState.Success -> {
            val listaProductos = (uiState as ProductUiState.Success).products
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                items(listaProductos) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                // Pasamos a la pantalla de detalle con el ID
                                navController.currentBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("product", product)
                                navController.navigate("detalle")
                            },
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Row(modifier = Modifier.padding(8.dp)) {
                            Image(
                                painter = rememberAsyncImagePainter(product.thumbnail),
                                contentDescription = product.title,
                                modifier = Modifier.size(80.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(product.title, fontWeight = FontWeight.Bold)
                                Text(product.description, maxLines = 2)
                                Text("Precio: $${product.price}")
                            }
                        }
                    }
                }
            }
        }

        is ProductUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (uiState as ProductUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

