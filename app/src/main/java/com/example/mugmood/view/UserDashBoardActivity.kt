package com.example.mugmood.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import coil.compose.AsyncImage
import com.example.mugmood.model.CartItemModel
import com.example.mugmood.repository.*
import com.example.mugmood.viewmodel.*

private val Icons.Filled.LocalCafe: ImageVector

class UserDashboardActivity : ComponentActivity() {

    private lateinit var cartViewModel: CartViewModel
    private lateinit var userViewModel: UserViewModel
    private lateinit var orderViewModel: OrderViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        cartViewModel = ViewModelProvider(this, CartViewModelFactory(CartRepositoryImpl()))[CartViewModel::class.java]
        userViewModel = ViewModelProvider(this, UserViewModelFactory(UserRepositoryImplementation()))[UserViewModel::class.java]
        orderViewModel = ViewModelProvider(this, OrderViewModelFactory(OrderRepositoryImpl()))[OrderViewModel::class.java]

        setContent {
            com.example.mugmood.ui.theme.MugMoodTheme {
                UserDashboardBody(cartViewModel, userViewModel, orderViewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val currentUserId = userViewModel.getCurrentUser()?.uid
        currentUserId?.let {
            userViewModel.getUserById(it)
            orderViewModel.loadOrdersByUser(it)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDashboardBody(
    cartViewModel: CartViewModel,
    userViewModel: UserViewModel,
    orderViewModel: OrderViewModel
) {
    val context = LocalContext.current
    val productRepo = remember { ProductRepositoryImpl() }
    val productViewModel = remember { ProductViewModel(productRepo) }

    val user by userViewModel.users.observeAsState()
    val filteredProducts by productViewModel.filteredProducts.observeAsState(emptyList())
    val orders by orderViewModel.userOrders.observeAsState(emptyList())
    val loading by productViewModel.loading.observeAsState(true)

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val primaryColor = Color(0xFF6F4E37)
    val lightBackground = Color(0xFFFFF8F0)

    LaunchedEffect(user?.uid) {
        user?.uid?.let {
            userViewModel.getUserById(it)
            orderViewModel.loadOrdersByUser(it)
        }
        productViewModel.getAllProducts()
    }

    LaunchedEffect(searchQuery, selectedCategory) {
        productViewModel.filterByCategoryAndSearch(selectedCategory, searchQuery)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.heroo),
                            contentDescription = "MugMood Logo",
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("MugMood")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryColor),
                actions = {
                    IconButton(onClick = {
                        context.startActivity(Intent(context, EditProfileActivity::class.java))
                    }) {
                        Icon(Icons.Filled.Person, contentDescription = "Profile", tint = Color.White)
                    }
                    IconButton(onClick = {
                        context.startActivity(Intent(context, AddressActivity::class.java))
                    }) {
                        Icon(Icons.Filled.LocationOn, contentDescription = "Address", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = primaryColor) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Icon(Icons.Filled.Home, contentDescription = "Home", tint = Color.White)
                    },
                    label = { Text("Home", color = Color.White) }
                )
                NavigationBarItem(
                    onClick = { context.startActivity(Intent(context, CartActivity::class.java)) },
                    selected = false,
                    icon = {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart", tint = Color.White)
                    },
                    label = { Text("Cart", color = Color.White) }
                )
                NavigationBarItem(
                    onClick = { context.startActivity(Intent(context, UserOrderActivity::class.java)) },
                    selected = false,
                    icon = {
                        Icon(Icons.Filled.List, contentDescription = "Orders", tint = Color.White)
                    },
                    label = { Text("Orders", color = Color.White) }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(lightBackground)
        ) {
            Text(
                text = "Welcome, ${user?.firstName ?: "User"}!",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(12.dp),
                color = primaryColor
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search coffees...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            )

            val categories = listOf("All", "Espresso", "Latte", "Cappuccino", "Americano")
            LazyRow(modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                            productViewModel.filterByCategoryAndSearch(category, searchQuery)
                        },
                        label = { Text(category) },
                        modifier = Modifier.padding(end = 8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primaryColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primaryColor)
                }
                return@Column
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                item {
                    Text(
                        "Products",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(12.dp),
                        color = primaryColor
                    )
                }

                if (filteredProducts.isEmpty()) {
                    item {
                        Text(
                            text = "No products found",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    items(filteredProducts.filterNotNull()) { product ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Box {
                                    AsyncImage(
                                        model = product.image,
                                        contentDescription = product.productName,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp),
                                        contentScale = ContentScale.Crop,
                                        placeholder = painterResource(id = R.drawable.imhd),
                                        error = painterResource(id = R.drawable.imhd)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.LocalCafe,
                                        contentDescription = "Coffee Icon",
                                        modifier = Modifier
                                            .size(24.dp)
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp),
                                        tint = Color(0x99FFFFFF)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    product.productName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = primaryColor
                                )
                                Text(
                                    "Rs. ${product.productPrice}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            val cartItem = CartItemModel(
                                                productId = product.productId,
                                                productName = product.productName,
                                                productPrice = product.productPrice,
                                                image = product.image,
                                                quantity = 1
                                            )
                                            cartViewModel.addToCart(cartItem)
                                            Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                                    ) {
                                        Text("Add to Cart", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                // Orders section
                if (orders.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Your Orders",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(12.dp),
                            color = primaryColor
                        )
                    }
                    items(orders) { order ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8EDEB)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Order ID: ${order.orderId}", color = primaryColor)
                                Text("Total: Rs. ${order.totalAmount}", color = primaryColor)
                                Text("Status: ${order.orderStatus}", color = primaryColor)
                            }
                        }
                    }
                } else {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No orders yet",
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
