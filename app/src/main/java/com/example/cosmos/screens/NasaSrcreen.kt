package com.example.cosmos.screens

import android.graphics.Bitmap
import android.widget.ImageView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.volley.Request
import com.android.volley.toolbox.ImageRequest
import com.android.volley.toolbox.Volley
import com.example.cosmos.ui.theme.*
import com.android.volley.toolbox.JsonArrayRequest
import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.toArgb
import androidx.core.text.HtmlCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NasaScreen(onBackClick: () -> Unit = {}) {

    val context = LocalContext.current
    val queue = remember { Volley.newRequestQueue(context) }

    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var image by remember { mutableStateOf<Bitmap?>(null) }

    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }


    fun loadNasaPhoto() {
        loading = true
        error = ""
        image = null
        title = ""
        date = ""
        explanation = ""

        val url = "https://science.nasa.gov/wp-json/wp/v2/apod-basic?per_page=1"

        val request = JsonArrayRequest(
            Request.Method.GET,
            url,
            null,
            { response ->

                if (response.length() == 0) {
                    error = "NASA пока не опубликовало фотографию."
                    loading = false
                    return@JsonArrayRequest
                }

                val photo = response.getJSONObject(0)

                title = photo.optString("title", "Фотография дня")
                date = photo.optString("date", "")
                explanation = photo.optString("explanation", "")

                val imageUrl = photo.optString("hdurl", "")
                    .ifEmpty { photo.optString("featured_image", "") }

                val mediaType = photo.optString("media_type", "image")

                if (mediaType == "image" && imageUrl.isNotEmpty()) {

                    val imageRequest = ImageRequest(
                        imageUrl,
                        { bitmap ->
                            image = bitmap
                            loading = false
                        },
                        0,
                        0,
                        ImageView.ScaleType.CENTER_CROP,
                        Bitmap.Config.RGB_565,
                        {
                            error = "Не удалось загрузить изображение NASA."
                            loading = false
                        }
                    )

                    queue.add(imageRequest)

                } else {
                    error = "Сегодня NASA опубликовало не фотографию."
                    loading = false
                }
            },
            { volleyError ->

                val statusCode = volleyError.networkResponse?.statusCode

                error = if (statusCode != null) {
                    "Ошибка NASA: HTTP $statusCode"
                } else {
                    "Не удалось подключиться к NASA. Проверь интернет."
                }

                loading = false
            }
        )

        queue.add(request)
    }


    LaunchedEffect(Unit) {
        loadNasaPhoto()
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Космос от NASA", color = AccentColor, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Назад", color = AccentColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                text = "Астрономическая фотография дня",
                style = MaterialTheme.typography.titleLarge,
                color = MainTextColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (loading) {
                CircularProgressIndicator(color = AccentColor)
            }

            if (error.isNotEmpty()) {
                Text(
                    text = error,
                    color = ErrorColor
                )
            }

            if (image != null) {
                Image(
                    bitmap = image!!.asImageBitmap(),
                    contentDescription = "Фотография NASA",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = AccentColor
                )
            }

            if (date.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryTextColor
                )
            }


            if (explanation.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { ctx ->
                        TextView(ctx).apply {
                            textSize = 16f
                            setTextColor(MainTextColor.toArgb())
                            setLinkTextColor(AccentColor.toArgb())
                            movementMethod = LinkMovementMethod.getInstance()
                            setLineSpacing(8f, 1.1f)
                        }
                    },
                    update = { textView ->
                        textView.text = HtmlCompat.fromHtml(
                            explanation,
                            HtmlCompat.FROM_HTML_MODE_COMPACT
                        )
                    }
                )
            }


            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { loadNasaPhoto() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
            ) {
                Text("Обновить фотографию", color = BackgroundColor, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NasaScreenPrew() {
    MaterialTheme {
        NasaScreen()
    }
}