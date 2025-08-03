package com.example.mugmood.repository

import android.content.Context
import android.net.Uri
import com.example.mugmood.model.ProductModel
import com.google.firebase.database.*
import com.google.firebase.storage.FirebaseStorage

class ProductRepositoryImpl : ProductRepository {
    private val database = FirebaseDatabase.getInstance()
    private val ref = database.reference.child("products")
    private val storageRef = FirebaseStorage.getInstance().reference.child("product_images")

    override fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit) {
        val fileName = System.currentTimeMillis().toString() + ".jpg"
        val imageRef = storageRef.child(fileName)
        imageRef.putFile(imageUri)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { uri ->
                    callback(uri.toString())
                }.addOnFailureListener {
                    callback(null)
                }
            }
            .addOnFailureListener {
                callback(null)
            }
    }

    override fun getFileNameFromUri(context: Context, uri: Uri): String? {
        return uri.lastPathSegment
    }

    override fun addProduct(model: ProductModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key.toString()
        model.productId = id
        ref.child(model.productId).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Product added")
            else callback(false, it.exception?.message ?: "Error adding product")
        }
    }

    override fun updateProduct(productId: String, data: MutableMap<String, Any?>, callback: (Boolean, String) -> Unit) {
        ref.child(productId).updateChildren(data).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Product updated")
            else callback(false, it.exception?.message ?: "Error updating product")
        }
    }

    override fun deleteProduct(productId: String, callback: (Boolean, String) -> Unit) {
        ref.child(productId).removeValue().addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Product deleted")
            else callback(false, it.exception?.message ?: "Error deleting product")
        }
    }

    override fun getProductById(productId: String, callback: (ProductModel?, Boolean, String) -> Unit) {
        ref.child(productId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val product = snapshot.getValue(ProductModel::class.java)
                if (product != null) callback(product, true, "Fetched")
                else callback(null, false, "Not found")
            }

            override fun onCancelled(error: DatabaseError) {
                callback(null, false, error.message)
            }
        })
    }

    override fun getAllProducts(callback: (List<ProductModel?>, Boolean, String) -> Unit) {
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<ProductModel>()
                for (child in snapshot.children) {
                    val product = child.getValue(ProductModel::class.java)
                    if (product != null) list.add(product)
                }
                callback(list, true, "Fetched")
            }

            override fun onCancelled(error: DatabaseError) {
                callback(emptyList(), false, error.message)
            }
        })
    }
}
