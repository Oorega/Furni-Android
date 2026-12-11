
package com.example.furni.ai

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import android.util.Log
import com.example.furni.data.database.FurniDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import com.example.furni.data.seed.DatabaseSeeder

@RunWith(AndroidJUnit4::class)
class GeminiServiceTest {

    @Test
    fun testGeminiConnection() = runBlocking {

        val context = ApplicationProvider
            .getApplicationContext<Context>()

        val service = GeminiService(context)

        val response = service.getResponse(
            "Hello! Introduce yourself briefly."
        )

        println("Gemini response: $response")

        assertFalse(
            "Gemini returned an error: $response",
            response.startsWith("Error:") ||
                    response.startsWith("API error") ||
                    response.startsWith("Network error") ||
                    response.startsWith("Empty response") ||
                    response.startsWith("No response") ||
                    response.startsWith("Gemini returned no")
        )
    }

    @Test
    fun testFurnitureConversation() = runBlocking {
        val context = ApplicationProvider
            .getApplicationContext<Context>()

        val database = FurniDatabase.getInstance(context)
        DatabaseSeeder.seedIfEmpty(database)

        val service = GeminiService(context)

        val response1 = service.getResponse(
            "Hello! What can you help me with?"
        )
        Log.d("GeminiTest", "Response 1: $response1")

        val response2 = service.getResponse(
            "Find me furniture suitable for kids, under 300, and only show products that are in stock."
        )
        Log.d("GeminiTest", "Response 2: $response2")

        val response3 = service.getResponse(
            "What products are out of stock?"
        )
        Log.d("GeminiTest", "Response 3: $response3")

        assertTrue(response1.isNotBlank())
        assertTrue(response2.isNotBlank())
        assertTrue(response3.isNotBlank())
    }
}
