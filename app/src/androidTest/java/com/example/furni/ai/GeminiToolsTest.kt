
package com.example.furni.ai

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ApplicationProvider
import com.example.furni.data.database.FurniDatabase
import com.example.furni.data.seed.DatabaseSeeder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GeminiToolsTest {

    private suspend fun seedDatabase(context: Context) {
        val database = FurniDatabase.getInstance(context)
        DatabaseSeeder.seedIfEmpty(database)
    }


    @Test
    fun searchByProductNameReturnsMatchingProduct() = runBlocking {

        val context = ApplicationProvider
            .getApplicationContext<Context>()

        seedDatabase(context)
        val database = FurniDatabase.getInstance(context)
        val products = database.productDao().getAllProducts().first()

        assertFalse("The product database is empty.", products.isEmpty())

        val expectedProduct = products.first()

        // Use the first word of an existing product name.
        val keyword = expectedProduct.name
            .trim()
            .split(Regex("\\s+"))
            .first()

        val tools = GeminiTools(context)

        val result = tools.searchFurniture(
            keyword = keyword,
            maxPrice = null,
            availableOnly = false
        )

        val returnedProducts = result.getJSONArray("products")

        assertTrue(returnedProducts.length() > 0)

        // Verify that our expected product was returned.
        val found = (0 until returnedProducts.length()).any { i ->
            returnedProducts.getJSONObject(i)
                .optLong("productId") == expectedProduct.productId
        }

        assertTrue("Expected product was not found.", found)
    }

    @Test
    fun searchByCategoryNameReturnsMatchingProduct() = runBlocking {

        val context = ApplicationProvider
            .getApplicationContext<Context>()

        seedDatabase(context)
        val database = FurniDatabase.getInstance(context)
        val products = database.productDao().getAllProducts().first()

        val expectedProduct = products.firstOrNull {
            it.categoryId != null
        }

        assumeTrue("No categorized products available.", expectedProduct != null)

        val product = expectedProduct!!

        val category = database.categoryDao()
            .getCategoryById(product.categoryId!!)
            ?: error("Product category was not found.")

        val tools = GeminiTools(context)

        val result = tools.searchFurniture(
            keyword = category.name,
            maxPrice = null,
            availableOnly = false
        )

        val returnedProducts = result.getJSONArray("products")

        val found = (0 until returnedProducts.length()).any { i ->
            returnedProducts.getJSONObject(i)
                .optLong("productId") == product.productId
        }

        assertTrue("Category search did not return the expected product.", found)
    }

    @Test
    fun searchFiltersByBudgetAndAvailability() = runBlocking {

        val context = ApplicationProvider
            .getApplicationContext<Context>()

        seedDatabase(context)
        val database = FurniDatabase.getInstance(context)
        val products = database.productDao().getAllProducts().first()

        val expectedProduct = products.firstOrNull {
            it.quantity > 0
        }

        assumeTrue("No in-stock products available.", expectedProduct != null)

        val product = expectedProduct!!

        val keyword = product.name
            .trim()
            .split(Regex("\\s+"))
            .first()

        val tools = GeminiTools(context)

        val result = tools.searchFurniture(
            keyword = keyword,
            maxPrice = product.price,
            availableOnly = true
        )

        val returnedProducts = result.getJSONArray("products")

        var expectedProductFound = false

        for (i in 0 until returnedProducts.length()) {

            val returned = returnedProducts.getJSONObject(i)

            assertTrue(returned.getDouble("price") <= product.price)
            assertTrue(returned.getInt("quantity") > 0)

            if (returned.optLong("productId") == product.productId) {
                expectedProductFound = true
            }
        }

        assertTrue(
            "Expected in-stock product within budget was not returned.",
            expectedProductFound
        )
    }
}
