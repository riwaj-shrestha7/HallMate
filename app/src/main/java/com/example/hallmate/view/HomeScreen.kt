package com.example.hallmate.view

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.hallmate.model.ProductModel
import com.example.hallmate.repo.ProductRepoImpl
import com.example.hallmate.viewmodel.ProductViewModel

@Composable
fun HomeScreen() {
    val viewmodel = remember { ProductViewModel(ProductRepoImpl()) }

    LaunchedEffect(Unit) {
        viewmodel.getAllProduct()
    }

    val products by viewmodel.allProducts.observeAsState(initial = emptyList())
    val loading by viewmodel.loading.observeAsState(initial = false)

    val context = LocalContext.current
    val activity = context as? Activity

    Box(modifier = Modifier.fillMaxSize()) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (products.isEmpty()) {
            Text(
                text = "No products found",
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(products) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(4f)
                            ) {
                                Text(product.name)
                                Text(product.price)
                                Text(product.desc)
                            }
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(onClick = {
                                    val intent = Intent(context, AddProductActivity::class.java)
                                    intent.putExtra("productId", product.id)
                                    activity?.startActivity(intent)
                                }) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit Product",
                                        tint = Color.Green
                                    )
                                }

                                IconButton(onClick = {
                                    viewmodel.deleteProduct(product.id) { _, message ->
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete Product",
                                        tint = Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
