package com.example.mugmood.view

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mugmood.repository.ProductRepositoryImpl
import com.example.mugmood.viewmodel.ProductViewModel

class UpdateProductActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            com.example.mugmood.ui.theme.MugMoodTheme {
                UpdateProductBody()
            }
        }
    }
}

@Composable
fun UpdateProductBody() {
    val mutedBrown = Color(0xFF6F4E37)
    val lightBg = Color(0xFFFFF8F0)
    val repo = remember { ProductRepositoryImpl() }
    val viewModel = remember { ProductViewModel(repo) }
    val context = LocalContext.current
    val activity = context as? Activity
    val productId: String? = activity?.intent?.getStringExtra("productId")
    val product by viewModel.product.observeAsState()

    var pName by remember { mutableStateOf("") }
    var pPrice by remember { mutableStateOf("") }
    var pDesc by remember { mutableStateOf("") }

    LaunchedEffect(productId) {
        productId?.let { viewModel.getProductById(it) }
    }

    LaunchedEffect(product) {
        product?.let {
            pName = it.productName
            pPrice = it.productPrice.toString()
            pDesc = it.productDescription
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(lightBg)
                .padding(innerPadding)
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = pName,
                onValueChange = { pName = it },
                placeholder = { Text("Update product name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = pPrice,
                onValueChange = { pPrice = it },
                placeholder = { Text("Update price") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = pDesc,
                onValueChange = { pDesc = it },
                placeholder = { Text("Update Description") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val priceDouble = pPrice.toDoubleOrNull() ?: 0.0
                    if (productId == null) {
                        Toast.makeText(context, "Invalid product ID", Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    val updateData = mutableMapOf<String, Any?>(
                        "productName" to pName,
                        "productPrice" to priceDouble,
                        "productDescription" to pDesc
                    )
                    viewModel.updateProduct(productId, updateData) { success, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        if (success) activity.finish()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = mutedBrown),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Update Product", color = Color.White)
            }
        }
    }
}
