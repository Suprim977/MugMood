package com.example.mugmood.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.mugmood.model.CartItemModel
import com.example.mugmood.model.OrderModel
import com.example.mugmood.repository.CartRepositoryImpl
import com.example.mugmood.repository.OrderRepositoryImpl
import com.example.mugmood.viewmodel.CartViewModel
import com.example.mugmood.viewmodel.CartViewModelFactory
import com.example.mugmood.viewmodel.OrderViewModelFactory
import com.example.mugmood.viewmodel.OrderViewModel

class CartActivity : ComponentActivity() {

    private lateinit var cartViewModel: CartViewModel
    private lateinit var orderViewModel: OrderViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val cartRepo = CartRepositoryImpl()
        val orderRepo = OrderRepositoryImpl()

        val cartFactory = CartViewModelFactory(cartRepo)
        cartViewModel = ViewModelProvider(this, cartFactory)[CartViewModel::class.java]

        val orderFactory = OrderViewModelFactory(orderRepo)
        orderViewModel = ViewModelProvider(this, orderFactory)[OrderViewModel::class.java]

        cartViewModel.loadCartItems()

        setContent {
            com.example.mugmood.ui.theme.MugMoodTheme {
                CartScreen(cartViewModel = cartViewModel, orderViewModel = orderViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(cartViewModel: CartViewModel, orderViewModel: OrderViewModel) {
    val cartItems by cartViewModel.cartItems.observeAsState(emptyList())
    val errorMessage by cartViewModel.error.observeAsState()
    val orderError by orderViewModel.error.observeAsState()
    val context = LocalContext.current

    val mutedBrown = Color(0xFF6F4E37)
    val lightBackground = Color(0xFFFFF8F0)
    val cardBackground = Color(0xFFF8EDEB)
    val errorColor = Color(0xFFB00020)
    val textColor = mutedBrown.copy(alpha = 0.9f)

    val totalPrice = cartItems.sumOf { it.productPrice * it.quantity }

    LaunchedEffect(orderError) {
        orderError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            orderViewModel.clearError()
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Your Cart", color = Color.White) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = mutedBrown))
    }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(lightBackground)
                .padding(padding)
                .padding(16.dp)
        ) {
            if (!errorMessage.isNullOrEmpty()) {
                Text(text = errorMessage ?: "", color = errorColor)
            }

            if (cartItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Your cart is empty.", color = mutedBrown)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(cartItems) { item ->
                        CartItemCard(
                            item = item,
                            onIncrease = { cartViewModel.updateQuantity(item.id, item.quantity + 1) },
                            onDecrease = {
                                if (item.quantity > 1) {
                                    cartViewModel.updateQuantity(item.id, item.quantity - 1)
                                }
                            },
                            onRemove = { cartViewModel.removeCartItem(item.id) },
                            cardColor = cardBackground,
                            textColor = textColor,
                            priceColor = mutedBrown,
                            errorColor = errorColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total:", fontSize = MaterialTheme.typography.titleMedium.fontSize, color = textColor)
                    Text("Rs. ${"%.2f".format(totalPrice)}", fontSize = MaterialTheme.typography.titleLarge.fontSize, color = textColor)
                }

                Button(
                    onClick = {
                        if (cartItems.isNotEmpty()) {
                            val userId = "USR001"
                            val order = OrderModel(
                                orderId = "",
                                userId = userId,
                                items = cartItems,
                                totalAmount = totalPrice,
                                orderStatus = "Pending"
                            )
                            orderViewModel.placeOrder(order)
                            Toast.makeText(context, "Order placed!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Cart is empty", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = mutedBrown)
                ) {
                    Text("Proceed to Checkout", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun CartItemCard(
    item: CartItemModel,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
    cardColor: Color,
    textColor: Color,
    priceColor: Color,
    errorColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.image,
                contentDescription = item.productName,
                modifier = Modifier.size(80.dp).padding(end = 16.dp),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(id = R.drawable.imageplaceholder),
                error = painterResource(id = R.drawable.imageplaceholder)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.productName, color = textColor)
                Text(text = "Rs. ${item.productPrice}", color = priceColor)
                Row {
                    Button(onClick = onDecrease, contentPadding = PaddingValues(4.dp)) { Text("-", fontSize = 14.sp) }
                    Text("${item.quantity}", modifier = Modifier.padding(horizontal = 8.dp), color = textColor)
                    Button(onClick = onIncrease, contentPadding = PaddingValues(4.dp)) { Text("+", fontSize = 14.sp) }
                }
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = errorColor)
            }
        }
    }
}
