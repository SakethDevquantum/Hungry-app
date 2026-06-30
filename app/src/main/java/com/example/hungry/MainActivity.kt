package com.example.hungry

import android.content.Context
import android.location.Geocoder
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.hungry.ui.theme.HungryTheme
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.util.Locale
import android.Manifest
import androidx.compose.ui.text.font.FontStyle
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HungryTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val cartItems = remember { mutableStateListOf<String>() }
    val orderHistory = remember { mutableStateListOf<String>() } // Add orderHistory

    // Add NavHost
    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") { WelcomePage(navController) }
        composable("login") { LoginPage(navController) }
        composable("register") { RegistrationPage(navController) }
        composable("forgot_password") { ForgotPasswordPage(navController) }
        composable("home") {
            HomePage(
                navController = navController,
                cartItems = cartItems,
                onBuyNow = { item -> orderHistory.add(item) } // Add item to order history
            )
        }
        composable("delivery_address") { AddressManagement(navController) }
        composable("cart")  {
            CartPage(
                cartItems = cartItems,
                onCheckout = {
                    orderHistory.addAll(cartItems) // Add all cart items to order history
                    cartItems.clear() // Clear cart
                }
            )
        }
        composable("order_history") { OrderHistoryPage(orderHistory = orderHistory) } // Pass orderHistory
        composable("faqs") { FAQPage() }
        composable("logout") { LoginPage(navController) }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    navController: NavHostController,
    cartItems: MutableList<String>,
    onBuyNow: (String) -> Unit // Callback for "Buy Now"
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val itemPrices = mapOf(
        "Pizza 🍕" to 250, "Burger 🍔" to 120, "Ice Cream 🍨" to 80, "Coke Can 🥫" to 50, "Milkshake 🥤" to 100,
        "Pasta 🍝" to 180, "Sushi 🍣" to 300, "Hotdog 🌭" to 110, "Donut 🍩" to 70, "Cupcake 🧁" to 90,
        "Fries 🍟" to 100, "Salad 🥗" to 150, "Sandwich 🥪" to 130, "Fried Chicken 🍗" to 200, "Taco 🌮" to 160,
        "Burrito 🌯" to 180, "Steak 🥩" to 500, "Chicken Wings 🍗" to 220, "Ramen 🍜" to 250, "Noodles 🍜" to 140,
        "Cheeseburger 🍔" to 140, "Spaghetti 🍝" to 190, "Pancakes 🥞" to 150, "Waffles 🧇" to 160, "Toast 🍞" to 50,
        "Biryani 🍚" to 300, "Haleem 🍲" to 350, "Butter Chicken 🍗" to 320, "Chicken Tikka 🍗" to 280, "Mutton Korma 🍖" to 400,
        "Paneer Butter Masala 🧀" to 260, "Dosa 🥞" to 100, "Idli 🍚" to 80, "Vada 🍩" to 90, "Sambar 🍲" to 120,
        "Samosa 🥟" to 30, "Pani Puri 🌰" to 50, "Bhel Puri 🌰" to 60, "Jalebi 🍩" to 70, "Gulab Jamun 🍩" to 80
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavigationDrawer(navController = navController, closeDrawer = {
                scope.launch { drawerState.close() }
            })
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Hungry? Order now 😋", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = "Menu Icon"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            var searchQuery by remember { mutableStateOf("") }

            val filteredItems = itemPrices.keys.filter {
                it.lowercase().contains(searchQuery.lowercase())
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text("Menu", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search for an item") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredItems) { item ->
                        val price = itemPrices[item] ?: 100 // Default price if not in map

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .background(Color.LightGray, RoundedCornerShape(8.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("$item - ₹$price", style = TextStyle(fontSize = 18.sp), color = Color(0xFF008080), fontWeight = FontWeight.Bold)
                                Column(horizontalAlignment = Alignment.End) {
                                    Button(onClick = {
                                        cartItems.add("$item - ₹$price")
                                        showToast(context, "$item added to cart!")
                                    }) {
                                        Text("Add to Cart")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = {
                                        onBuyNow("$item - ₹$price") // Trigger "Buy Now" callback
                                        showToast(context, "Order placed for $item")
                                    }) {
                                        Text("Buy Now")
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navController.navigate("cart") }) {
                    Text("Go to Cart")
                }
            }
        }
    }
}


// Helper function to show Toast outside Composable scope
fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

@Composable
fun NavigationDrawer(navController: NavHostController, closeDrawer: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight() // Use full height but restrict the width
            .width(250.dp) // Set a fixed width for the navigation drawer
            .background(Color.White) // Set background to white
            .padding(16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            "Navigation",
            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val menuItems = listOf(
            "Home" to "home",
            "Cart" to "cart",
            "Delivery Address" to "delivery_address",
            "Order History" to "order_history",
            "FAQs" to "faqs",
            "Log out" to "logout"
        )

        menuItems.forEach { (title, route) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable {
                        navController.navigate(route) {
                            popUpTo("home") { inclusive = false }
                        }
                        closeDrawer()
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground), // Replace with specific icons if available
                    contentDescription = title,
                    tint = Color.Blue, // Set the icon color to blue
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, style = TextStyle(fontSize = 18.sp, color = Color.Black)) // Optional: Set text color to black
            }
        }
    }
}

@Composable
fun WelcomePage(navController: NavHostController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome to Hungry!😋", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { navController.navigate("login") }) {
            Text("Get Started")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = { navController.navigate("register") }) {
            Text("New? Register")
        }
    }
}



@Composable
fun LoginPage(navController: NavHostController) {
    val mobileNumber = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Login", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = mobileNumber.value,
            onValueChange = { mobileNumber.value = it },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontSize = 18.sp),
            placeholder = { Text("Mobile Number") }
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password.value,
            onValueChange = { password.value = it },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontSize = 18.sp),
            placeholder = { Text("Password") },
            visualTransformation = PasswordVisualTransformation() // For password masking
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { navController.navigate("home") }) {
            Text("Login")
        }
        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { navController.navigate("forgot_password") }) {
            Text("Forgot Password?")
        }
    }
}

@Composable
fun RegistrationPage(navController: NavHostController) {
    // State to hold values for mobile number and password
    var mobileNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Column to hold the UI elements
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        Text("Register", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))

        Spacer(modifier = Modifier.height(16.dp))

        // Mobile Number TextField
        OutlinedTextField(
            value = mobileNumber,
            onValueChange = { mobileNumber = it },  // Update state with user input
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontSize = 18.sp),
            placeholder = { Text("Mobile Number") },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Phone) // Phone keyboard
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Password TextField
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },  // Update state with user input
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontSize = 18.sp),
            placeholder = { Text("Password") },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password), // Password keyboard
            visualTransformation = PasswordVisualTransformation() // Mask input text for password
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Register Button
        Button(onClick = { navController.navigate("login") }) {
            Text("Register")
        }
    }
}

@Composable
fun ForgotPasswordPage(navController: NavHostController) {
    var mobileNumber by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Forgot Password", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = mobileNumber,
            onValueChange = { mobileNumber = it }, // Update the state when the user types
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontSize = 18.sp),
            placeholder = { Text("Mobile Number") }
        )

        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { navController.navigate("login") }) {
            Text("Reset Password")
        }
    }
}




@Composable
fun OrderHistoryPage(orderHistory: MutableList<String>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text("Order History", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))

        if (orderHistory.isEmpty()) {
            Text("No orders yet.", style = TextStyle(fontSize = 18.sp, fontStyle = FontStyle.Italic))
        } else {
            orderHistory.forEach { order ->
                Text(order, style = TextStyle(fontSize = 18.sp))
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun FAQPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "FAQs",
            style = TextStyle(fontSize = 18.sp),
            color = Color(0xFF008080),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Wrapping the FAQ content in a LazyColumn to make it scrollable
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(
                listOf(
                    "Q: How to place an order? A: Select items, go to the cart, and confirm.",
                    "Q: Can I cancel an order? A: Yes, before preparation starts.",
                    "Q: Are there discounts? A: Yes, check offers in the app.",
                    "Q: Is delivery free? A: Depends on the restaurant and distance.",
                    "Q: How to update my address? A: Use the profile page.",
                    "Q: How do I track my order? A: You can track your order status in the app.",
                    "Q: What payment methods are accepted? A: Credit cards, debit cards, net banking, and wallets.",
                    "Q: Can I pay cash on delivery? A: Yes, if the restaurant supports COD.",
                    "Q: Do I need to tip the delivery person? A: Tipping is optional, but appreciated.",
                    "Q: How do I contact customer support? A: Reach us via the help section in the app.",
                    "Q: Can I order from multiple restaurants in a single order? A: No, each order is placed per restaurant.",
                    "Q: How do I add items to my cart? A: Select items and click 'Add to Cart'.",
                    "Q: Is there a minimum order amount? A: Yes, it depends on the restaurant.",
                    "Q: How can I rate a restaurant? A: Go to your past orders and provide feedback.",
                    "Q: What happens if I receive a wrong item? A: Contact customer support for assistance.",
                    "Q: How long does delivery take? A: Delivery time depends on the restaurant and location.",
                    "Q: Can I schedule an order for later? A: Yes, you can schedule a delivery time.",
                    "Q: Are there any hidden charges? A: All charges will be displayed before confirming the order.",
                    "Q: How do I redeem a coupon? A: Apply the code during checkout in the app.",
                    "Q: Can I make special requests for my order? A: Yes, you can add instructions at checkout."
                )
            ) { faq ->
                Text(
                    faq,
                    style = TextStyle(fontSize = 18.sp),
                    color = Color(0xFF008080),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun CartPage(cartItems: MutableList<String>, onCheckout: () -> Unit) {
    var showMessage by remember { mutableStateOf(false) } // State to control the message visibility

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text("Cart", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))

        if (cartItems.isEmpty()) {
            Text("Your cart is empty!", style = TextStyle(fontSize = 18.sp))
        } else {
            cartItems.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .background(Color.LightGray, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item, style = TextStyle(fontSize = 18.sp))
                    IconButton(onClick = {
                        cartItems.remove(item)
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "Remove from Cart",
                            tint = Color.Red
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // "Buy All" Button
        Button(onClick = {
            onCheckout()
            showMessage = true // Show the "Order Placed" message
        }) {
            Text("Buy All")
        }

        // Show the "Order Placed" message if `showMessage` is true
        if (showMessage) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Order Placed",
                style = TextStyle(fontSize = 18.sp, color = Color.Green, fontWeight = FontWeight.Bold)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressManagement(navController: NavHostController) {
    val context = LocalContext.current
    var address by remember { mutableStateOf("Enter your address") }
    var name by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    val fusedLocationProviderClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                getCurrentLocation(context, fusedLocationProviderClient) { retrievedAddress ->
                    address = retrievedAddress
                }
            } else {
                Toast.makeText(context, "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Manage Address", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // Address field
        TextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Address") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }) {
            Text("Choose Current Location")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Name field
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            Toast.makeText(context, "Name saved: $name", Toast.LENGTH_SHORT).show()
        }) {
            Text("Save Name")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mobile Number field
        TextField(
            value = mobileNumber,
            onValueChange = { mobileNumber = it },
            label = { Text("Mobile Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            Toast.makeText(context, "Mobile Number saved: $mobileNumber", Toast.LENGTH_SHORT).show()
        }) {
            Text("Save Mobile Number")
        }
    }
}


fun getCurrentLocation(
    context: Context,
    fusedLocationProviderClient: FusedLocationProviderClient,
    onLocationRetrieved: (String) -> Unit
) {
    fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->
        if (location != null) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val addressList = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                if (!addressList.isNullOrEmpty()) {
                    onLocationRetrieved(addressList[0].getAddressLine(0))
                } else {
                    onLocationRetrieved("Unable to retrieve address")
                }
            } catch (e: IOException) {
                onLocationRetrieved("Geocoder service unavailable")
            }
        } else {
            onLocationRetrieved("Location not available")
        }
    }.addOnFailureListener {
        Toast.makeText(context, "Failed to get location", Toast.LENGTH_SHORT).show()
    }
}