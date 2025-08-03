package com.example.mugmood.viewmodel

import androidx.compose.runtime.Composable
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mugmood.model.ProductModel
import com.example.mugmood.repository.ProductRepository

class ProductViewModel(private val repo: ProductRepository) : ViewModel() {

    private val _allProducts = MutableLiveData<List<ProductModel?>>(emptyList())
    val allProducts: LiveData<List<ProductModel?>> = _allProducts

    private val _filteredProducts = MutableLiveData<List<ProductModel?>>(emptyList())
    val filteredProducts: LiveData<List<ProductModel?>> = _filteredProducts

    private val _product = MutableLiveData<ProductModel?>()
    val product: LiveData<ProductModel?> = _product

    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun getAllProducts() {
        _loading.value = true
        repo.getAllProducts { list, success, msg ->
            _loading.value = false
            if (success) {
                _allProducts.value = list
                _filteredProducts.value = list
            } else {
                _error.value = msg
            }
        }
    }

    fun getProductById(id: String) {
        _loading.value = true
        repo.getProductById(id) { productModel, success, msg ->
            _loading.value = false
            if (success && productModel != null) {
                _product.value = productModel
            } else {
                _error.value = msg
            }
        }
    }

    fun filterByCategoryAndSearch(category: String, query: String) {
        val base = _allProducts.value ?: emptyList()
        val filtered = base.filter { p ->
            val matchesCategory = (category == "All" || p?.category.equals(category, ignoreCase = true))
            val matchesSearch = query.isBlank() || (p?.productName?.contains(query, ignoreCase = true) == true)
            matchesCategory && matchesSearch
        }
        _filteredProducts.value = filtered
    }

    fun addProduct(model: ProductModel, callback: @Composable (Boolean, String) -> Unit) {
        repo.addProduct(model) { success, msg ->
            if (success) getAllProducts()
            else _error.value = msg
            callback(success, msg)
        }
    }

    fun updateProduct(productId: String, data: MutableMap<String, Any?>, callback: (Boolean, String) -> Unit) {
        repo.updateProduct(productId, data) { success, msg ->
            if (success) getAllProducts()
            else _error.value = msg
            callback(success, msg)
        }
    }

    fun deleteProduct(productId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteProduct(productId) { success, msg ->
            if (success) getAllProducts()
            else _error.value = msg
            callback(success, msg)
        }
    }

    fun uploadImage(context: android.content.Context, uri: android.net.Uri, callback: @Composable (String?) -> Unit) {
        repo.uploadImage(context, uri) { url ->
            if (url == null) _error.value = "Image upload failed"
            callback(url)
        }
    }

    fun clearError() {
        _error.value = null
    }
}
