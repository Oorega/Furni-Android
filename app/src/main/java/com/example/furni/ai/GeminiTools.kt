
package com.example.furni.ai

import android.content.Context
import com.example.furni.data.database.FurniDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class GeminiTools(context: Context) {

    private val productDao =
        FurniDatabase.getInstance(context).productDao()

    suspend fun searchFurniture(
        keyword: String,
        maxPrice: Double?,
        availableOnly: Boolean
    ): JSONObject = withContext(Dispatchers.IO) {

        if (keyword.isBlank()) {
            return@withContext JSONObject().apply {
                put("error", "A search keyword is required.")
            }
        }

        val products = productDao.searchAndFilterProducts(
            keyword = keyword,
            maxBudget = maxPrice,
            availableOnly = availableOnly
        )

        val results = JSONArray()

        for (product in products) {
            results.put(JSONObject().apply {
                put("productId", product.productId ?: JSONObject.NULL)
                put("name", product.name)
                put("description", product.description)
                put("price", product.price)
                put("quantity", product.quantity)
            })
        }

        JSONObject().apply {
            put("count", products.size)
            put("products", results)
        }
    }
}
