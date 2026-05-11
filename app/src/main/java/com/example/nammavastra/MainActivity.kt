package com.example.nammavastra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammavastra.ui.theme.NammaVastraTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBar
import androidx.navigation.compose.*
import androidx.compose.runtime.*
import androidx.compose.material3.OutlinedTextField
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import androidx.navigation.NavHostController
import com.google.firebase.firestore.FirebaseFirestore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.firebase.storage.FirebaseStorage
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.AutoAwesome
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
sealed class Screen(val route: String) {

    object Home : Screen("home")

    object Gallery : Screen("gallery")

    object Calculator : Screen("calculator")

    object Story : Screen("story")

    object StoryDetail : Screen("storyDetail/{title}") {

        fun createRoute(title: String) =
            "storyDetail/$title"
    }
    object SareeDetail : Screen("sareeDetail/{name}") {

        fun createRoute(name: String) =
            "sareeDetail/$name"
    }
    object AI : Screen("ai")
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            NammaVastraTheme {

                NammaVastraApp()

            }
        }
    }
}

data class Saree(
    val name: String,
    val trend: String,
    val image: Int
)
data class SareeData(

    val name: String = "",

    val price: String = "",

    val imageUrl: String = ""
)
@Composable
fun NammaVastraApp() {

    val navController = rememberNavController()

    Scaffold(

        bottomBar = {

            NavigationBar {

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate(Screen.Home.route)
                    },
                    icon = {
                        Icon(Icons.Default.Home, contentDescription = null)
                    },
                    label = {
                        Text("Home")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate(Screen.Gallery.route)
                    },
                    icon = {
                        Icon(Icons.Default.Collections, contentDescription = null)
                    },
                    label = {
                        Text("Gallery")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate(Screen.Calculator.route)
                    },
                    icon = {
                        Icon(Icons.Default.Calculate, contentDescription = null)
                    },
                    label = {
                        Text("Calculator")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate(Screen.Story.route)
                    },
                    icon = {
                        Icon(Icons.Default.Info, contentDescription = null)
                    },
                    label = {
                        Text("Story")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate(Screen.AI.route)
                    },
                    icon = {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text("AI")
                    }
                )
            }
        }

    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {

            composable(Screen.Home.route) {
                HomeScreen(navController)
            }

            composable(Screen.Gallery.route) {
                GalleryScreen()
            }

            composable(Screen.Calculator.route) {
                CalculatorScreen()
            }

            composable(Screen.Story.route) {
                StoryScreen(navController)
            }

            composable(Screen.AI.route) {

                AIScreen()
            }
            composable(
                route = Screen.SareeDetail.route
            ) { backStackEntry ->

                val name =
                    backStackEntry.arguments
                        ?.getString("name") ?: ""

                SareeDetailScreen(name)
            }

            composable(
                route = Screen.StoryDetail.route
            ) { backStackEntry ->

                val title =
                    backStackEntry.arguments?.getString("title") ?: ""

                StoryDetailScreen(title)
            }
        }
    }
}
@Composable
fun GalleryScreen() {

    val context = LocalContext.current

    val db = FirebaseFirestore.getInstance()

    val storage = FirebaseStorage.getInstance()

    var imageUri by remember {

        mutableStateOf<Uri?>(null)
    }

    var sareeList by remember {

        mutableStateOf<List<SareeData>>(emptyList())
    }

    val launcher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts.GetContent()

        ) { uri: Uri? ->

            imageUri = uri
        }

    LaunchedEffect(Unit) {

        db.collection("sarees")

            .get()

            .addOnSuccessListener { result ->

                sareeList =
                    result.documents.map {

                        SareeData(

                            name =
                                it.getString("name") ?: "",

                            price =
                                it.getString("price") ?: "",

                            imageUrl =
                                it.getString("imageUrl") ?: ""
                        )
                    }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Loom Gallery",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6A1B9A)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {

                launcher.launch("image/*")
            }
        ) {

            Text("Pick Saree Image")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(

            onClick = {

                if (imageUri != null) {

                    val imageRef =
                        storage.reference.child(
                            "sarees/${System.currentTimeMillis()}.jpg"
                        )

                    imageRef.putFile(imageUri!!)

                        .addOnSuccessListener {

                            imageRef.downloadUrl
                                .addOnSuccessListener { uri ->

                                    val saree =
                                        hashMapOf(

                                            "name" to "Royal Silk Saree",

                                            "price" to "4500",

                                            "imageUrl" to uri.toString()
                                        )

                                    db.collection("sarees")
                                        .add(saree)

                                    android.widget.Toast
                                        .makeText(
                                            context,
                                            "Upload Success",
                                            android.widget.Toast.LENGTH_SHORT
                                        )
                                        .show()
                                }
                        }

                        .addOnFailureListener {

                            android.widget.Toast
                                .makeText(
                                    context,
                                    "Upload Failed",
                                    android.widget.Toast.LENGTH_SHORT
                                )
                                .show()
                        }
                }
            }

        ) {

            Text("Upload Test Saree")
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            items(sareeList) { saree ->

                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column {

                        AsyncImage(

                            model = saree.imageUrl,

                            contentDescription = null,

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),

                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = saree.name,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "₹ ${saree.price}",
                                fontSize = 18.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun GalleryCard(saree: Saree) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        Column {

            Image(
                painter = painterResource(id = saree.image),
                contentDescription = saree.name,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),

                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = saree.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = saree.trend,
                    fontSize = 18.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {

                        val phoneNumber = "918310330186"

                        val message =
                            "Hi, I am interested in the ${saree.name}"

                        val url =
                            "https://wa.me/$phoneNumber?text=${Uri.encode(message)}"

                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(url)
                        )

                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Inquire on WhatsApp")
                }
            }
        }
    }
}

@Composable
fun SareeCard(
    saree: Saree,
    navController: NavHostController
) {

    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        Column {

            Image(
                painter = painterResource(id = saree.image),
                contentDescription = saree.name,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp
                        )
                    ),

                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = saree.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = saree.trend,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {

                        navController.navigate(
                            Screen.SareeDetail.createRoute(
                                saree.name
                            )
                        )
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {

                    Text("View")
                }
            }
        }
    }
}
@Composable
fun HomeScreen(
    navController: NavHostController
) {

    val sareeList = listOf(

        Saree(
            "Pastel Silk Saree",
            "Trending in Bengaluru",
            R.drawable.saree1
        ),

        Saree(
            "Grey Handloom Saree",
            "Modern City Trend",
            R.drawable.saree2
        ),

        Saree(
            "Traditional Ilkal Saree",
            "Festival Favorite",
            R.drawable.saree3
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Namma Vastra",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6A1B9A)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Weaver to Market Trend Guide",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            items(sareeList) { saree ->

                SareeCard(
                    saree,
                    navController
                )
            }
        }
    }
}
@Composable
fun CalculatorScreen() {

    var silkCost by remember {
        mutableStateOf("")
    }

    var laborCost by remember {
        mutableStateOf("")
    }

    var transportCost by remember {
        mutableStateOf("")
    }

    var finalPrice by remember {
        mutableStateOf(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Saree Price Calculator",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6A1B9A)
        )

        OutlinedTextField(
            value = silkCost,
            onValueChange = {
                silkCost = it
            },
            label = {
                Text("Silk Cost")
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = laborCost,
            onValueChange = {
                laborCost = it
            },
            label = {
                Text("Labor Cost")
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = transportCost,
            onValueChange = {
                transportCost = it
            },
            label = {
                Text("Transport Cost")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                val silk = silkCost.toIntOrNull() ?: 0
                val labor = laborCost.toIntOrNull() ?: 0
                val transport = transportCost.toIntOrNull() ?: 0

                finalPrice = silk + labor + transport
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Calculate Price")
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Final Saree Price",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "₹ $finalPrice",
                    fontSize = 28.sp,
                    color = Color(0xFF6A1B9A),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
@Composable
fun AIScreen() {

    var userPrompt by remember {

        mutableStateOf("")
    }

    var aiResponse by remember {

        mutableStateOf("")
    }

    val client = OkHttpClient()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "AI Saree Assistant",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6A1B9A)
        )

        OutlinedTextField(
            value = userPrompt,
            onValueChange = {

                userPrompt = it
            },
            label = {

                Text("Ask AI anything")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                aiResponse = "Thinking..."

                val apiKey =
                    "YOUR_API_KEY"

                val json =
                    """
                    {
                      "contents": [{
                        "parts": [{
                          "text": "$userPrompt"
                        }]
                      }]
                    }
                    """.trimIndent()

                val body =
                    json.toRequestBody(
                        "application/json".toMediaTypeOrNull()
                    )

                val request =
                    Request.Builder()

                        .url(
                            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3-flash-preview:generateContent?key=$apiKey"
                        )

                        .post(body)

                        .build()

                client.newCall(request)
                    .enqueue(object : Callback {

                        override fun onFailure(
                            call: Call,
                            e: IOException
                        ) {

                            aiResponse =
                                "AI Error: ${e.message}"
                        }

                        override fun onResponse(
                            call: Call,
                            response: Response
                        ) {

                            val result =
                                response.body?.string()

                            try {

                                val jsonObject =
                                    JSONObject(result)

                                val candidates =
                                    jsonObject.getJSONArray("candidates")

                                val content =
                                    candidates
                                        .getJSONObject(0)
                                        .getJSONObject("content")

                                val parts =
                                    content.getJSONArray("parts")

                                val text =
                                    parts
                                        .getJSONObject(0)
                                        .getString("text")

                                aiResponse = text

                            } catch (e: Exception) {

                                aiResponse =
                                    "AI Error:\n$result"
                            }
                        }
                    })
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Ask AI")
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = aiResponse,
                    fontSize = 18.sp
                )
            }
        }
    }
}
@Composable
fun StoryScreen(
    navController: NavHostController
) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        item {

            Text(
                text = "Weaver Stories",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
        }

        item {

            StoryCard(
                title = "Ilkal Sarees",
                description =
                    "Traditional handwoven sarees from Karnataka.",

                image = R.drawable.saree1,

                onClick = {

                    navController.navigate(
                        Screen.StoryDetail.createRoute(
                            "Ilkal Sarees"
                        )
                    )
                }
            )
        }

        item {

            StoryCard(
                title = "Molakalmuru Weaving",
                description =
                    "Luxury silk weaving tradition of Karnataka.",

                image = R.drawable.saree2,

                onClick = {

                    navController.navigate(
                        Screen.StoryDetail.createRoute(
                            "Molakalmuru Weaving"
                        )
                    )
                }
            )
        }

        item {

            StoryCard(
                title = "Empowering Weavers",
                description =
                    "Helping artisans through digital platforms.",

                image = R.drawable.saree3,

                onClick = {

                    navController.navigate(
                        Screen.StoryDetail.createRoute(
                            "Empowering Weavers"
                        )
                    )
                }
            )
        }
    }
}

@Composable
fun StoryCard(
    title: String,
    description: String,
    image: Int,
    onClick: () -> Unit
) {

    Card(
        shape = RoundedCornerShape(20.dp),

        modifier = Modifier
            .fillMaxWidth()
            .clickable {

                onClick()
            }
    ) {

        Column {

            Image(
                painter = painterResource(id = image),
                contentDescription = title,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),

                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = description,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Tap to read full story",
                    color = Color.Gray
                )
            }
        }
    }
}
@Composable
fun StoryDetailScreen(title: String) {

    val storyText = when(title) {

        "Ilkal Sarees" ->

            "Ilkal sarees are among the oldest traditional handwoven sarees in Karnataka. These sarees are famous for their vibrant colors, strong fabric, and unique pallu weaving style. The weaving tradition has been passed through generations of artisan families who dedicate their lives to preserving this craft. Earlier, these sarees were mostly used during weddings and festivals, but today they are gaining popularity in modern urban fashion markets as well. Despite their beauty, many weavers face challenges such as low profits and dependence on wholesalers."

        "Molakalmuru Weaving" ->

            "Molakalmuru sarees are known for luxurious silk weaving, temple-inspired borders, and artistic craftsmanship. These sarees reflect Karnataka's rich cultural heritage and require high weaving precision. Many artisans spend years mastering the intricate weaving methods. However, due to modernization and machine-made competition, traditional weaving communities struggle to maintain stable income and visibility."

        else ->

            "Namma Vastra is designed to digitally empower traditional weavers by helping them showcase products, understand trends, and connect directly with customers using modern technology."
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {

            Text(
                text = title,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
        }

        item {

            Image(
                painter = painterResource(id = R.drawable.saree1),
                contentDescription = title,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),

                contentScale = ContentScale.Crop
            )
        }

        item {

            Text(
                text = storyText,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                color = Color.DarkGray
            )
        }
    }
}
@Composable
fun SareeDetailScreen(name: String) {

    val context = LocalContext.current

    val description = when(name) {

        "Pastel Silk Saree" ->

            "A lightweight modern silk saree popular among urban fashion buyers. This saree combines traditional weaving with contemporary pastel aesthetics and is trending strongly in metro cities."

        "Grey Handloom Saree" ->

            "This handloom saree represents modern minimalist weaving trends. Comfortable for daily wear and highly preferred by younger consumers."

        else ->

            "Traditional Ilkal saree crafted by skilled Karnataka weavers. Famous for rich cultural heritage, durability, and festival demand."
    }

    val price = when(name) {

        "Pastel Silk Saree" -> "₹4500"

        "Grey Handloom Saree" -> "₹3200"

        else -> "₹5000"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        item {

            Text(
                text = name,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
        }

        item {

            Image(
                painter = painterResource(
                    id = R.drawable.saree1
                ),
                contentDescription = name,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),

                contentScale = ContentScale.Crop
            )
        }

        item {

            Text(
                text = description,
                fontSize = 18.sp,
                lineHeight = 30.sp
            )
        }

        item {

            Text(
                text = "Price: $price",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
        }

        item {

            Button(
                onClick = {

                    val phoneNumber =
                        "918310330186"

                    val message =
                        "Hi, I am interested in the $name"

                    val url =
                        "https://wa.me/$phoneNumber?text=${Uri.encode(message)}"

                    val intent =
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(url)
                        )

                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Inquire on WhatsApp")
            }
        }
    }
}