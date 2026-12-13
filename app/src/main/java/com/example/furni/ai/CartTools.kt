package com.example.furni.ai

import android.content.Context
import com.example.furni.data.database.FurniDatabase
import com.example.furni.ui.cart.CartViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import kotlin.time.Duration.Companion.milliseconds

class CartTools(
    context: Context,
    private val cartViewModel: CartViewModel
) {
    private val productDao =
        FurniDatabase.getInstance(context).productDao()

    suspend fun addToCart(productId: Long, quantity: Int): JSONObject =
        withContext(Dispatchers.IO) {
            if (quantity <= 0) {
                return@withContext failure("Quantity must be at least 1.")
            }

            val product = productDao.getProductById(productId)
                ?: return@withContext failure("No product with id $productId exists.")

            if (product.quantity <= 0) {
                return@withContext failure("${product.name} is out of stock.")
            }

            val inCartBefore = cartViewModel.cartItems.value
                .firstOrNull { it.product.productId == productId }
                ?.quantity ?: 0

            if (inCartBefore >= product.quantity) {
                return@withContext failure(
                    "The cart already holds all ${product.quantity} available units of ${product.name}."
                )
            }

            val expected = minOf(inCartBefore + quantity, product.quantity)
            cartViewModel.addToCart(productId, quantity)

            val confrimed = withTimeoutOrNull(3000.milliseconds) {
                cartViewModel.cartItems.first { items ->
                    items.any {
                        it.product.productId == productId && it.quantity >= expected
                    }
                }
            }

            if (confrimed == null) {
                return@withContext failure("The product could not be added to the cart.")
            }

            JSONObject().apply {
                put("success", true)
                put("productName", product.name)
                put("quantityAdded", expected - inCartBefore)
                put("quantityInCart", expected)
                if (expected - inCartBefore < quantity) {
                    put("note", "Only ${expected - inCartBefore} could be added because of the available stock.")
                }
            }
    }

    private fun failure(message: String): JSONObject =
        JSONObject().apply {
            put("success", false)
            put("message", message)
        }
}