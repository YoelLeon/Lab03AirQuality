package com.joel.lab03airquality

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object Routes {
    const val HOME = "home"
    const val DETAIL_WITH_ARG = "detail/{query}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val nav = rememberNavController()

                NavHost(
                    navController = nav,
                    startDestination = Routes.HOME
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            onSeeClick = { text ->
                                val encoded = URLEncoder.encode(
                                    text,
                                    StandardCharsets.UTF_8.toString()
                                )
                                nav.navigate("detail/$encoded")
                            }
                        )
                    }

                    composable(
                        route = Routes.DETAIL_WITH_ARG,
                        arguments = listOf(navArgument("query") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val query = backStackEntry.arguments?.getString("query") ?: ""
                        DetailScreen(query = query)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onSeeClick: (String) -> Unit) {
    var text by remember { mutableStateOf(TextFieldValue("")) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Calidad del Aire • LAB 03") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("Ingresa un texto (ej. 'Arequipa') para enviarlo a la otra pantalla.")
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Texto a enviar") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onSeeClick(text.text) },
                enabled = text.text.isNotBlank(),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text("Ver")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(query: String) {
    val context = LocalContext.current

    // Codificamos la búsqueda para URL (maneja espacios y acentos)
    val url = remember(query) {
        val encoded = android.net.Uri.encode(query)
        "https://map.purpleair.com/#search=$encoded"
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Detalle") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Text(
                text = "Texto recibido: $query",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium
            )

            // Mapa de PurpleAir dentro de la app
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = {
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webViewClient = WebViewClient()
                        loadUrl(url)
                    }
                },
                update = { it.loadUrl(url) }
            )
        }
    }
}
