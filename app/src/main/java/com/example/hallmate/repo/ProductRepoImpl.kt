package com.example.hallmate.repo

import com.example.hallmate.model.ProductModel

class ProductRepoImpl : ProductRepo {
    private val productList = mutableListOf<ProductModel>()

    override fun getAllProduct(callback: (List<ProductModel>?, Boolean, String) -> Unit) {
        callback(productList, true, "Products fetched successfully")
    }

    override fun deleteProduct(id: String, callback: (Boolean, String) -> Unit) {
        val removed = productList.removeAll { it.id == id }
        if (removed) {
            callback(true, "Product deleted successfully")
        } else {
            callback(false, "Product not found")
        }
    }
}
