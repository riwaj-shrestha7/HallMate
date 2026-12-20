package com.example.hallmate.repo

import com.example.hallmate.model.ProductModel

interface ProductRepo {
    fun getAllProduct(callback: (List<ProductModel>?, Boolean, String) -> Unit)
    fun deleteProduct(id: String, callback: (Boolean, String) -> Unit)
}
