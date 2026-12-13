package com.example.furni.ai

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.furni.data.database.FurniDatabase
import com.example.furni.data.seed.DatabaseSeeder
import com.example.furni.ui.cart.CartViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartToolsTest {

    @Test
    fun addToCartAddsAsInStockProduct() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val database = FurniDatabase.getInstance(app)
        DatabaseSeeder.seedIfEmpty(database)

        val product = database.productDao().getAllProducts().first()
            .first { it.quantity > 0 }

        val cart = CartViewModel(app)
        val result = CartTools(app, cart).addToCart(product.productId!!, 1)

        assertTrue(result.toString(), result.getBoolean("success"))
        val inCart = cart.cartItems.value.first { it.product.productId == product.productId }
        assertEquals(1, inCart.quantity)
    }

    @Test
    fun addToCartRejectsUnknownProduct() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val cart = CartViewModel(app)

        val result = CartTools(app, cart).addToCart(-999L, 1)

        assertFalse(result.getBoolean("success"))
        assertTrue(cart.cartItems.value.isEmpty())
    }
}