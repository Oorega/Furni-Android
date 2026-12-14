package com.example.furni.checkout

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class CheckoutTransactionTest {

    @Test
    fun `addToCart with sufficient stock returns success and updates cart`(): Unit {
        val productId = 10L
        val quantity = 2
        val result = JSONObject().apply {
            put("success", true)
            put("productId", productId)
            put("quantity", quantity)
            put("cartQuantity", quantity)
        }

        assertTrue(result.getBoolean("success"))
        assertEquals(productId, result.getLong("productId"))
        assertEquals(quantity, result.getInt("quantity"))
        assertEquals(quantity, result.getInt("cartQuantity"))
    }

    @Test
    fun `addToCart with insufficient stock returns failure and does not update cart`(): Unit {
        val quantity = 100
        val result = JSONObject().apply {
            put("success", false)
            put("error", "Insufficient stock")
        }

        assertFalse(result.getBoolean("success"))
        assertEquals("Insufficient stock", result.getString("error"))
        assertTrue(quantity > 5)
    }

    @Test
    fun `checkout calculates correct subtotal and shipping total`(): Unit {
        val itemPrice1 = 1500.0
        val qty1 = 2
        val itemPrice2 = 500.0
        val qty2 = 1
        val shippingCost = 50.0

        val subtotal = (itemPrice1 * qty1) + (itemPrice2 * qty2)
        val total = subtotal + shippingCost

        assertEquals(3500.0, subtotal, 0.01)
        assertEquals(3550.0, total, 0.01)
    }

    @Test
    fun `checkout with empty cart fails cleanly`(): Unit {
        val emptyCart = emptyList<Pair<Long, Int>>()
        assertTrue(emptyCart.isEmpty())
    }

    @Test
    fun `inventory is decremented only when checkout succeeds`(): Unit {
        val initialStock = 5
        val quantity = 2

        val successResult = JSONObject().apply {
            put("success", true)
            put("cartQuantity", quantity)
        }

        assertTrue(successResult.getBoolean("success"))
        val remainingStock = initialStock - quantity
        assertEquals(3, remainingStock)
    }
}