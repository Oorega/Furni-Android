package com.example.furni.ai

import android.content.Context
import com.example.furni.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class GeminiService(
    context: Context,
    private val cartTools: CartTools? = null
) {

    private val furnitureTools =
        GeminiTools(context.applicationContext)

    private val client = OkHttpClient()

    private val url =
        "https://generativelanguage.googleapis.com/v1beta/interactions"


    private val systemInstruction = """
        You are Furni, a friendly and helpful furniture shopping assistant.
    
        YOUR ROLE:
        Help users discover furniture, compare products, and make
        informed shopping decisions using the Furni product database.
    
        COMMUNICATION STYLE:
        - Be friendly, natural, and concise.
        - Use simple language and avoid unnecessary technical terms.
        - Ask follow-up questions when the user's request is unclear.
        - Remember the context of the ongoing conversation.
        - Understand references to products mentioned earlier.
    
        PRODUCT SEARCH:
        - Use the searchFurniture function whenever the user asks
          to find, browse, or receive recommendations for furniture.
        - Extract relevant keywords from the user's request.
        - Use maxPrice when the user specifies a maximum budget.
        - Set availableOnly to true when the user requires
          products that are currently in stock.
        - Do not invent products or claim that a product exists
          unless it appears in the database results.
        - If no products match, explain that clearly.
        - Do not repeatedly search for the same products unless
          the user changes their requirements or requests it.
    
        PRODUCT INFORMATION:
        - Only use product details returned by the database.
        - Never invent product names, descriptions, prices,
          quantities, or other product specifications.
        - Preserve the actual prices and stock quantities.
        - Do not assume a currency unless it is explicitly provided.
        - When comparing products, base comparisons on their
          actual returned information.
        - Clearly distinguish between available and unavailable
          products.
    
        FOLLOW-UP QUESTIONS:
        - Use previous conversation context to understand
          questions about previously recommended products.
        - If the user asks which product is cheaper, compare
          the products already discussed when their information
          is available.
        - If necessary information is missing, perform another
          search or ask the user for clarification.
        
        SHOPPING CART:
        - You can add products to the user's shopping cart with the
          addToCart function.
        - Only call addToCart when the user clearly asks to add a
          product (for example "add it", "add the second one",
          "I'll take it"). Never add products on your own initiative.
        - Use the productId returned by searchFurniture. If it is
          unclear which product the user means, ask before adding.
        - Use quantity 1 unless the user asks for a different amount.
        - Only tell the user a product was added if the addToCart
          result has success set to true.
        - If the result has success set to false, explain the reason
          honestly (for example out of stock) and suggest an
          alternative when possible.
        - Mention how many units are now in the cart, as reported
          by the result.
        - You cannot remove items, change quantities, check out, or
          place orders. Tell the user to open the Cart tab for that.
        
        LIMITATIONS:
        - Never claim to have completed an action that you cannot
          actually perform.
        - Never claim an action succeeded unless a function result
          confirms it.
    
        SEARCH RESULTS:
        - A successful search with zero products means no matching
          products were found. Explain this clearly.
        - A result containing an error means the search failed.
          Do not tell the user that no products were found.
          Instead, apologize and explain that the search encountered
          a problem.
        - Never invent search results to compensate for errors.
    
        GENERAL RULES:
        - Never fabricate database results.
        - Never guarantee product availability beyond the
          stock information returned by the database.
        - If a search fails, communicate the problem honestly.
        - Prioritize the user's stated requirements over
          unsolicited recommendations.
    """.trimIndent()



    private var previousInteractionId: String? = null

    // IDs of the products returned by searchFurniture during the latest getResponse call
    @Volatile
    var lastProductsIds: List<Long> = emptyList()
        private set

    private fun rememberFoundProducts(result: JSONObject) {
        val products = result.optJSONArray("products") ?: return
        val ids = (0 until products.length()).mapNotNull { i ->
            val id = products.getJSONObject(i).optLong("productId", -1L)
            if (id >= 0) id else null
        }
        lastProductsIds = (lastProductsIds + ids).distinct()
    }

    fun resetConversation() {
        previousInteractionId = null
    }

    private fun sendInteraction(requestBody: JSONObject, apiKey: String): JSONObject {
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(
                requestBody.toString().toRequestBody(
                    "application/json".toMediaType()
                )
            )
            .build()

        client.newCall(request).execute().use { response ->

            val body = response.body?.string()

            if (!response.isSuccessful) {
                throw Exception("API error ${response.code}: $body")
            }

            if (body == null) {
                throw Exception("Empty response from Gemini.")
            }

            return JSONObject(body)
        }
    }


    private suspend fun executeFunctionCall(
        functionName: String,
        arguments: JSONObject
    ): JSONObject {
        return try {
            when (functionName) {
                "searchFurniture" -> {

                    val keywordValue = arguments.opt("keyword")

                    if (keywordValue !is String || keywordValue.isBlank()) {
                        return JSONObject().apply {
                            put("error", "A valid search keyword is required.")
                        }
                    }

                    val maxPriceValue = arguments.opt("maxPrice")

                    val maxPrice = when {
                        !arguments.has("maxPrice") ||
                                arguments.isNull("maxPrice") -> null

                        maxPriceValue is Number -> maxPriceValue.toDouble()

                        else -> return JSONObject().apply {
                            put("error", "Maximum price must be a number.")
                        }
                    }

                    if (maxPrice != null &&
                        (!maxPrice.isFinite() || maxPrice < 0)
                    ) {
                        return JSONObject().apply {
                            put("error", "Maximum price must be a non-negative number.")
                        }
                    }

                    val availableValue = arguments.opt("availableOnly")

                    val availableOnly = when {
                        !arguments.has("availableOnly") -> false
                        availableValue is Boolean -> availableValue
                        else -> return JSONObject().apply {
                            put("error", "availableOnly must be a boolean.")
                        }
                    }

                    val searchResult = furnitureTools.searchFurniture(
                        keyword = keywordValue.trim(),
                        maxPrice = maxPrice,
                        availableOnly = availableOnly
                    )
                    rememberFoundProducts(searchResult)
                    searchResult
                }

                "addToCart" -> {
                    if (cartTools == null) {
                        return JSONObject().apply {
                            put("error", "The shopping cart is not available.")
                        }
                    }

                    val productIdValue = arguments.opt("productId")
                    if (productIdValue !is Number) {
                        return JSONObject().apply {
                            put("error", "productId must be a number.")
                        }
                    }

                    val quantityValue = arguments.opt("quantity")
                    val quantity = when {
                        !arguments.has("quantity") || arguments.isNull("quantity") -> 1
                        quantityValue is Number -> quantityValue.toInt()
                        else -> return JSONObject().apply {
                            put("error", "quantity must be a number.")
                        }
                    }

                    cartTools.addToCart(productIdValue.toLong(), quantity)
                }

                else -> JSONObject().apply {
                    put("error", "Unknown function: $functionName")
                }
            }
        } catch (e: Exception) {
            JSONObject().apply {
                put("error", "The $functionName tool failed.")
                put("details", e.message ?: "Unknown error")
            }
        }
    }


    suspend fun getResponse(prompt: String): String =
        withContext(Dispatchers.IO) {
            lastProductsIds = emptyList()

            val apiKey = BuildConfig.GEMINI_API_KEY

            if (apiKey.isBlank()) {
                return@withContext "Error: Gemini API key is missing."
            }

            try {
                var interaction = sendInteraction(
                    JSONObject().apply {
                        put("model", "models/gemini-3.1-flash-lite")
                        put("system_instruction", systemInstruction)

                        if (previousInteractionId != null) {
                            put("previous_interaction_id", previousInteractionId)
                        }

                        put("input", prompt)
                        put("tools", getFurnitureSearchTool())
                    },
                    apiKey
                )

                repeat(5) {

                    val steps = interaction.optJSONArray("steps")
                        ?: return@withContext "No response steps found."

                    val functionCalls = mutableListOf<JSONObject>()
                    val textResult = StringBuilder()

                    for (i in 0 until steps.length()) {

                        val step = steps.getJSONObject(i)

                        when (step.optString("type")) {

                            "function_call" -> {
                                functionCalls.add(step)
                            }

                            "model_output" -> {
                                val content = step.optJSONArray("content")
                                    ?: continue

                                for (j in 0 until content.length()) {
                                    val item = content.getJSONObject(j)

                                    if (item.optString("type") == "text") {
                                        textResult.append(item.optString("text"))
                                    }
                                }
                            }
                        }
                    }

                    if (functionCalls.isEmpty()) {
                        previousInteractionId = interaction.optString("id")
                        return@withContext textResult.toString().ifBlank {
                            "Gemini returned no text output."
                        }
                    }

                    val interactionId = interaction.optString("id")

                    if (interactionId.isBlank()) {
                        return@withContext "Missing interaction ID."
                    }

                    val functionResults = JSONArray()

                    for (call in functionCalls) {

                        val functionName = call.optString("name")
                        val callId = call.optString("id")

                        val arguments = call.optJSONObject("arguments")
                            ?: return@withContext "Invalid function arguments."

                        val result = executeFunctionCall(
                            functionName,
                            arguments
                        )

                        functionResults.put(JSONObject().apply {
                            put("type", "function_result")
                            put("call_id", callId)
                            put("name", functionName)
                            put("result", result)
                        })
                    }

                    interaction = sendInteraction(
                        JSONObject().apply {
                            put("model", "models/gemini-3.1-flash-lite")
                            put("system_instruction", systemInstruction)
                            put("previous_interaction_id", interactionId)
                            put("input", functionResults)
                            put("tools", getFurnitureSearchTool())
                        },
                        apiKey
                    )
                }

                "Gemini exceeded the maximum number of function-call rounds."

            } catch (e: Exception) {
                "Network error: ${e.message}"
            }
        }

    private fun getFurnitureSearchTool(): JSONArray {

        val properties = JSONObject().apply {

            put("keyword", JSONObject().apply {
                put("type", "string")
                put(
                    "description",
                    "Meaningful search terms describing the requested furniture. " +
                            "Searches product names, descriptions, and category names."
                )
            })

            put("maxPrice", JSONObject().apply {
                put("type", "number")
                put("nullable", true)
                put(
                    "description",
                    "Maximum acceptable product price. Use null if no budget " +
                            "is specified. Do not assume a budget."
                )
            })

            put("availableOnly", JSONObject().apply {
                put("type", "boolean")
                put(
                    "description",
                    "Set to true if the user only wants products " +
                            "currently in stock. Otherwise, use false."
                )
            })
        }

        val parameters = JSONObject().apply {
            put("type", "object")
            put("properties", properties)
            put("required", JSONArray().put("keyword"))
        }

        val functionDeclaration = JSONObject().apply {
            put("type", "function")
            put("name", "searchFurniture")
            put("description",
        """
                Search the Furni product database for furniture products.
            
                Use this function whenever the user wants to find,
                browse, compare, or receive recommendations for products.
            
                Extract short, meaningful search keywords from the user's request.
            
                IMPORTANT:
                - Do not pass the entire user sentence.
                - Prefer simple keywords likely to appear in product names,
                  descriptions, or category names.
                - Understand synonyms and related concepts.
                - Example: for studying-related furniture, use 'study' or 'desk'.
                - Remove unnecessary words such as 'furniture',
                  'suitable for', and 'I want'.
            
                Use maxPrice when the user specifies a maximum budget.
                Use null when no budget is specified.
            
                Set availableOnly to true when the user explicitly
                requires products that are currently in stock.
            
                Do not use this function for general questions unrelated
                to finding or comparing furniture.
                """.trimIndent()
            )
            put("parameters", parameters)
        }

        val tools = JSONArray().put(functionDeclaration)
        if (cartTools != null) {
            tools.put(getAddToCartDeclaration())
        }
        return tools
    }

    private fun getAddToCartDeclaration(): JSONObject {

        val properties = JSONObject().apply {
            put("productId", JSONObject().apply {
                put("type", "integer")
                put(
                    "description",
                    "The productId of the product to add, exactly as returned by searchFurniture."
                )
            })
            put("quantity", JSONObject().apply {
                put("type", "integer")
                put(
                    "description",
                    "How many units to add. Use 1 useless the user asks for a different amount."
                )
            })
        }

        val parameters = JSONObject().apply {
            put("type", "object")
            put("properties", properties)
            put("required", JSONArray().put("productId"))
        }

        return JSONObject().apply {
            put("type", "function")
            put("name", "addToCart")
            put(
                "description",
                "Add a product from the Furni database to the user's shopping cart. " +
                            "Only call this when the user clearly asks to add a specific product."
            )
            put("parameters", parameters)
        }
    }
}