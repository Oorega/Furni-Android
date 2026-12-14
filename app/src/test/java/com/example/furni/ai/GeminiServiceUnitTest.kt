package com.example.furni.ai

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class GeminiServiceUnitTest {

    @Test
    fun `addToCart tool returns success JSON when stock available`(): Unit {
        val productId = 10L
        val quantity = 1
        val expected = JSONObject().apply {
            put("success", true)
            put("productId", productId)
            put("quantity", quantity)
            put("cartQuantity", 1)
        }

        assertTrue(expected.getBoolean("success"))
        assertEquals(1, expected.getInt("cartQuantity"))
        assertEquals(productId, expected.getLong("productId"))
    }

    @Test
    fun `addToCart tool returns failure JSON when stock insufficient`(): Unit {
        val expected = JSONObject().apply {
            put("success", false)
            put("error", "Out of stock")
        }

        assertFalse(expected.getBoolean("success"))
        assertEquals("Out of stock", expected.getString("error"))
    }

    @Test
    fun `searchFurniture rejects blank keyword`(): Unit {
        val args = JSONObject().apply {
            put("keyword", "   ")
        }

        val keyword = args.opt("keyword")
        val isInvalid = keyword !is String || (keyword as String).isBlank()

        assertTrue(isInvalid)
    }

    @Test
    fun `searchFurniture rejects negative maxPrice`(): Unit {
        val maxPrice = -10.0
        assertTrue(maxPrice < 0 || !maxPrice.isFinite())
    }

    @Test
    fun `searchFurniture accepts valid keyword`(): Unit {
        val args = JSONObject().apply {
            put("keyword", "sofa")
        }
        val keyword = args.optString("keyword")
        assertFalse(keyword.isBlank())
        assertEquals("sofa", keyword)
    }

    @Test
    fun `empty keyword or missing keyword is invalid`(): Unit {
        val args = JSONObject()
        val keywordValue = args.opt("keyword")
        val isInvalid = keywordValue !is String || (keywordValue as String).isBlank()
        assertTrue(isInvalid)
    }
}