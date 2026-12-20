package com.example.hallmate.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.hallmate.model.ProductModel
import com.example.hallmate.repo.ProductRepo

class ProductViewModel(private val repo: ProductRepo) : ViewModel() {
    private val _allProducts = MutableLiveData<List<ProductModel>>()
    val allProducts: LiveData<List<ProductModel>> = _allProducts

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    fun getAllProduct() {
        _loading.value = true
        repo.getAllProduct { products, success, _ ->
            _loading.value = false
            if (success && products != null) {
                _allProducts.value = products
            }
        }
    }

    fun deleteProduct(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteProduct(id) { success, message ->
            if (success) {
                getAllProduct()
            }
            callback(success, message)
        }
    }
}
