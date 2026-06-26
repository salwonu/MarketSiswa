package com.example.marketsiswa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ============================================================
// DATA CLASS 
// ============================================================
data class Product(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val price: String,
    val description: String
)

// ============================================================
// THEME 
// ============================================================
private val Purple = Color(0xFF6200EE)
private val Teal = Color(0xFF03DAC6)

private val MarketColorScheme = lightColorScheme(
    primary = Purple,
    secondary = Teal
)

@Composable
fun MarketplaceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MarketColorScheme,
        content = content
    )
}

// ============================================================
// MAIN ACTIVITY
// ============================================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarketplaceTheme {
                MainScreen()
            }
        }
    }
}

// ============================================================
// MAIN SCREEN - Scaffold + NavBar + FAB 
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val products = remember { mutableStateListOf<Product>() }
    var selectedTab by remember { mutableStateOf(0) }
    var showAddScreen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Inisialisasi 3 produk awal
    LaunchedEffect(Unit) {
        products.addAll(
            listOf(
                Product(name = "Brownies Lumer", price = "15000", description = "Brownies coklat lumer homemade, enak banget!"),
                Product(name = "Kaos Custom", price = "85000", description = "Kaos sablon custom desain sendiri, bahan adem."),
                Product(name = "Jasa Print Tugas", price = "500", description = "Print hitam putih & warna, cepat dan murah.")
            )
        )
    }

    val topBarTitle = when {
        showAddScreen -> "Tambah Produk"
        selectedTab == 1 -> "Profil Saya"
        else -> "MarketSiswa"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = topBarTitle,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Purple,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (!showAddScreen) {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
                        label = { Text("Profil") }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0 && !showAddScreen) {
                ExtendedFloatingActionButton(
                    onClick = { showAddScreen = true },
                    icon = { Icon(Icons.Filled.Add, contentDescription = "Tambah") },
                    text = { Text("Jual Produk") },
                    containerColor = Purple,
                    contentColor = Color.White
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->

        Box(modifier = Modifier.padding(innerPadding)) {
            when {
                showAddScreen -> {
                    AddProductScreen(
                        onProductAdded = { newProduct ->
                            products.add(newProduct)
                            showAddScreen = false
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("✅ Produk berhasil ditambahkan!")
                            }
                        },
                        onBack = { showAddScreen = false }
                    )
                }
                selectedTab == 0 -> HomeScreen(products = products)
                selectedTab == 1 -> ProfileScreen()
            }
        }
    }
}

// ============================================================
// HOME SCREEN - LazyColumn + Card 
// ============================================================
@Composable
fun HomeScreen(products: List<Product>) {
    if (products.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Belum ada produk.", color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products) { product ->
                ProductCard(product = product)
            }
        }
    }
}

@Composable
fun ProductCard(product: Product) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rp ${product.price}",
                color = Purple,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = product.description,
                color = Color.Gray,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { },
                colors = ButtonDefaults.buttonColors(containerColor = Purple)
            ) {
                Text("Beli", color = Color.White)
            }
        }
    }
}

// ============================================================
// ADD PRODUCT SCREEN 
// ============================================================
@Composable
fun AddProductScreen(
    onProductAdded: (Product) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Form Produk Baru",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama Produk") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Harga (Rp)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.isNotEmpty() && price.isNotEmpty()) {
                    coroutineScope.launch {
                        isLoading = true
                        delay(1000)
                        isLoading = false
                        onProductAdded(
                            Product(name = name, price = price, description = description)
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Purple),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Simpan Produk", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onBack) {
            Text("Batal", color = Color.Gray)
        }
    }
}

// ============================================================
// PROFILE SCREEN 
// ============================================================
@Composable
fun ProfileScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.AccountCircle,
            contentDescription = "Avatar",
            modifier = Modifier.size(120.dp),
            tint = Purple
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Nama Siswa",      
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Kelas XII RPL 1", 
            fontSize = 16.sp,
            color = Color.Gray
        )
    }
}
