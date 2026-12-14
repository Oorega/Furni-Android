
package com.example.furni

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.furni.data.database.FurniDatabase
import com.example.furni.data.entity.Product
import com.example.furni.ui.cart.CartViewModel
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShoppingCartTest {

    private lateinit var database: FurniDatabase
    private lateinit var viewModel: CartViewModel
    private lateinit var viewModelStore: ViewModelStore

    private val availableProductId = 101L
    private val secondProductId = 102L

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            FurniDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        val productDao = database.productDao()

        productDao.insertProduct(
            Product(
                productId = availableProductId,
                categoryId = null,
                name = "Wooden Chair",
                description = "Comfortable wooden chair",
                price = 500.0,
                quantity = 5
            )
        )

        productDao.insertProduct(
            Product(
                productId = secondProductId,
                categoryId = null,
                name = "Dining Table",
                description = "Modern dining table",
                price = 1000.0,
                quantity = 3
            )
        )

        viewModel = CartViewModel(
            ApplicationProvider.getApplicationContext<Application>(),
            database
        )

        viewModelStore = ViewModelStore()
        viewModelStore.put("CartViewModel", viewModel)
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
        database.close()
    }

    // 1. Adding an available product
    @Test
    fun addToCart_addsAvailableProduct() = runBlocking {
        viewModel.addToCart(availableProductId, 2)

        val items = withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        assertEquals(availableProductId, items[0].product.productId)
        assertEquals(2, items[0].quantity)
    }

    // 2. Adding the same product twice
    @Test
    fun addToCart_sameProductIncreasesQuantity() = runBlocking {
        viewModel.addToCart(availableProductId, 2)

        withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        viewModel.addToCart(availableProductId, 3)

        val items = withTimeout(3000) {
            viewModel.cartItems.first {
                it.size == 1 && it[0].quantity == 5
            }
        }

        assertEquals(5, items[0].quantity)
    }

    // 3. Quantity cannot exceed available stock when adding
    @Test
    fun addToCart_quantityDoesNotExceedStock() = runBlocking {
        viewModel.addToCart(availableProductId, 10)

        val items = withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        assertEquals(5, items[0].quantity)
    }

    // 4. Invalid quantities are ignored
    @Test
    fun addToCart_ignoresZeroAndNegativeQuantities() {
        viewModel.addToCart(availableProductId, 0)
        viewModel.addToCart(availableProductId, -2)

        assertTrue(viewModel.cartItems.value.isEmpty())
    }

    // 5. Updating product quantity
    @Test
    fun updateQuantity_changesProductQuantity() = runBlocking {
        viewModel.addToCart(availableProductId, 2)

        withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        viewModel.updateQuantity(availableProductId, 4)

        assertEquals(4, viewModel.cartItems.value[0].quantity)
    }

    // 6. Updated quantity cannot exceed stock
    @Test
    fun updateQuantity_doesNotExceedAvailableStock() = runBlocking {
        viewModel.addToCart(availableProductId, 2)

        withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        viewModel.updateQuantity(availableProductId, 10)

        assertEquals(5, viewModel.cartItems.value[0].quantity)
    }

    // 7. Updating quantity to zero removes the product
    @Test
    fun updateQuantity_zeroRemovesProduct() = runBlocking {
        viewModel.addToCart(availableProductId, 2)

        withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        viewModel.updateQuantity(availableProductId, 0)

        assertTrue(viewModel.cartItems.value.isEmpty())
    }

    // 8. Updating quantity to a negative number removes the product
    @Test
    fun updateQuantity_negativeNumberRemovesProduct() = runBlocking {
        viewModel.addToCart(availableProductId, 2)

        withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        viewModel.updateQuantity(availableProductId, -1)

        assertTrue(viewModel.cartItems.value.isEmpty())
    }

    // 9. Removing a product from the cart
    @Test
    fun removeFromCart_removesSelectedProduct() = runBlocking {
        viewModel.addToCart(availableProductId, 2)

        withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        viewModel.removeFromCart(availableProductId)

        assertTrue(viewModel.cartItems.value.isEmpty())
    }

    // 10. Clearing the entire cart
    @Test
    fun clearCart_removesAllProducts() = runBlocking {
        viewModel.addToCart(availableProductId, 2)

        withTimeout(3000) {
            viewModel.cartItems.first { it.size == 1 }
        }

        viewModel.addToCart(secondProductId, 1)

        withTimeout(3000) {
            viewModel.cartItems.first { it.size == 2 }
        }

        viewModel.clearCart()

        assertTrue(viewModel.cartItems.value.isEmpty())
    }

    // 11. Updating a product that is not in the cart does nothing
    @Test
    fun updateQuantity_nonExistingProductDoesNothing() {
        viewModel.updateQuantity(999L, 3)

        assertTrue(viewModel.cartItems.value.isEmpty())
    }
}
