package com.example.mugmood.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.glance.layout.Alignment
import androidx.lifecycle.ViewModelProvider
import com.example.mugmood.model.OrderModel
import com.example.mugmood.repository.OrderRepositoryImpl
import com.example.mugmood.viewmodel.OrderViewModel
import com.example.mugmood.viewmodel.OrderViewModelFactory

private val Int.orderId: String

class UserOrderActivity : ComponentActivity() {

    private lateinit var orderViewModel: OrderViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val userId = intent.getStringExtra("userId") ?: ""

        val orderRepo = OrderRepositoryImpl()
        val orderFactory = OrderViewModelFactory(orderRepo)
        orderViewModel = ViewModelProvider(this, orderFactory)[OrderViewModel::class.java]

        setContent {
            com.example.mugmood.ui.theme.MugMoodTheme {
                UserOrderScreen(userId, orderViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserOrderScreen(userId: String, orderViewModel: OrderViewModel) {
    val orders by orderViewModel.userOrders.observeAsState(emptyList())
    val context = LocalContext.current

    LaunchedEffect(userId) {
        orderViewModel.loadOrdersByUser(userId)
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("My Orders") })
    }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            if (orders.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No orders found.")
                }
            } else {
                LazyColumn {
                    items(orders) { order ->
                        OrderCardWithCancel(
                            order = order,
                            onCancel = {
                                orderViewModel.cancelOrder(order.orderId) { success, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (success) orderViewModel.loadOrdersByUser(userId)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderCardWithCancel(order: OrderModel, onCancel: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Order ID: ${order.orderId}", style = MaterialTheme.typography.titleMedium)
            Text("Status: ${order.orderStatus}")
            Text("Total: Rs. ${order.totalAmount}")
            Spacer(modifier = Modifier.height(8.dp))
            if (order.orderStatus != "Cancelled") {
                Button(onClick = onCancel, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text("Cancel Order")
                }
            }
        }
    }
}
