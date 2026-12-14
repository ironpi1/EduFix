package com.example.eduffixx.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

object CloudinaryUploader {

    private const val CLOUD_NAME = "e2rdnmbv"
    private const val UPLOAD_PRESET = "edufix_preset"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()


    suspend fun subirImagen(context: Context, imageUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val bytesComprimidos = comprimirImagen(context, imageUri) ?: return@withContext null

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", UPLOAD_PRESET)
                .addFormDataPart(
                    "file",
                    "ticket_${System.currentTimeMillis()}.jpg",
                    bytesComprimidos.toRequestBody("image/jpeg".toMediaTypeOrNull())
                )
                .build()

            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val responseBody = response.body?.string() ?: return@withContext null
                val json = JSONObject(responseBody)
                json.getString("secure_url")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun comprimirImagen(context: Context, uri: Uri): ByteArray? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()

        if (originalBitmap == null) return null

        val maxDimension = 1024
        val ratio = minOf(
            maxDimension.toFloat() / originalBitmap.width,
            maxDimension.toFloat() / originalBitmap.height,
            1.0f
        )
        val width = (originalBitmap.width * ratio).toInt()
        val height = (originalBitmap.height * ratio).toInt()
        val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true)

        val outputStream = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 75, outputStream)
        return outputStream.toByteArray()
    }

    suspend fun asegurarUrlPublica(context: Context, uriString: String?): String? {
        if (uriString.isNullOrBlank()) return null
        // Si ya es una URL de internet (ej. ya se subió), no la vuelve a subir
        if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
            return uriString
        }
        return subirImagen(context, Uri.parse(uriString))
    }
}