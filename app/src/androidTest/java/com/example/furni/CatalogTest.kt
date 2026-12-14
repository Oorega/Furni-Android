
package com.example.furni

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.furni.data.database.FurniDatabase
import com.example.furni.data.entity.Category
import com.example.furni.data.entity.Product
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogTest {

    private lateinit var db: FurniDatabase

    private val categoryDao
        get() = db.categoryDao()

    private val productDao
        get() = db.productDao()

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        db = Room.inMemoryDatabaseBuilder(
            context,
            FurniDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        db.close()
    }

    private suspend fun insertSampleData(): Pair<Long, Long> {
        val bedroomId = categoryDao.insertCategory(
            Category(
                name = "Bedroom",
                description = "Bedroom furniture"
            )
        )

        val diningId = categoryDao.insertCategory(
            Category(
                name = "Dining Room",
                description = "Dining furniture"
            )
        )

        productDao.insertProduct(
            Product(
                categoryId = bedroomId,
                name = "Wooden Bed",
                description = "Comfortable wooden bed",
                price = 500.0,
                quantity = 5
            )
        )

        productDao.insertProduct(
            Product(
                categoryId = bedroomId,
                name = "Nightstand",
                description = "Small bedside table",
                price = 100.0,
                quantity = 0
            )
        )

        productDao.insertProduct(
            Product(
                categoryId = diningId,
                name = "Dining Table",
                description = "Large wooden dining table",
                price = 300.0,
                quantity = 3
            )
        )

        return Pair(bedroomId, diningId)
    }

    @Test
    fun getAllCategories_returnsCategoriesSortedByName() = runBlocking {
        insertSampleData()

        val categories = categoryDao.getAllCategories().first()

        assertEquals(2, categories.size)
        assertEquals("Bedroom", categories[0].name)
        assertEquals("Dining Room", categories[1].name)
    }

    @Test
    fun getProductsByCategory_returnsOnlySelectedCategoryProducts() = runBlocking {
        val (bedroomId, _) = insertSampleData()

        val products = productDao.getProductsByCategory(bedroomId).first()

        assertEquals(2, products.size)
        assertTrue(products.all { it.categoryId == bedroomId })
    }

    @Test
    fun searchProducts_returnsMatchingNameOrDescription() = runBlocking {
        insertSampleData()

        val results = productDao.searchProducts("wooden").first()

        assertEquals(2, results.size)
        assertTrue(
            results.all {
                it.name.contains("wooden", ignoreCase = true) ||
                        it.description.contains("wooden", ignoreCase = true)
            }
        )
    }

    @Test
    fun getProductById_returnsCorrectProductDetails() = runBlocking {
        val (bedroomId, _) = insertSampleData()

        val productId = productDao.insertProduct(
            Product(
                categoryId = bedroomId,
                name = "Wardrobe",
                description = "Three door wardrobe",
                price = 750.0,
                quantity = 4
            )
        )

        val product = productDao.getProductById(productId)

        assertNotNull(product)
        assertEquals("Wardrobe", product?.name)
        assertEquals("Three door wardrobe", product?.description)
        assertEquals(750.0, product?.price ?: 0.0, 0.001)
        assertEquals(4, product?.quantity)
    }

    @Test
    fun getProductsInStock_excludesOutOfStockProducts() = runBlocking {
        insertSampleData()

        val products = productDao.getProductsInStock().first()

        assertEquals(2, products.size)
        assertTrue(products.all { it.quantity > 0 })
    }

    @Test
    fun getOutOfStockProducts_returnsOnlyUnavailableProducts() = runBlocking {
        insertSampleData()

        val products = productDao.getOutOfStockProducts().first()

        assertEquals(1, products.size)
        assertEquals("Nightstand", products[0].name)
        assertEquals(0, products[0].quantity)
    }

    @Test
    fun searchAndFilterProducts_appliesKeywordBudgetAndAvailability() = runBlocking {
        insertSampleData()

        val results = productDao.searchAndFilterProducts(
            keyword = "wooden",
            maxBudget = 600.0,
            availableOnly = true
        )

        assertEquals(2, results.size)

        assertTrue(results.any { it.name == "Wooden Bed" })
        assertTrue(results.any { it.name == "Dining Table" })

        assertTrue(results.all { it.quantity > 0 })
        assertTrue(results.all { it.price <= 600.0 })
    }

    @Test
    fun searchProducts_returnsEmptyListWhenNoMatchExists() = runBlocking {
        insertSampleData()

        val results = productDao.searchProducts("NonExistingProduct").first()

        assertTrue(results.isEmpty())
    }

    @Test
    fun getProductsByCategory_returnsEmptyListForEmptyCategory() = runBlocking {
        val emptyCategoryId = categoryDao.insertCategory(
            Category(
                name = "Kids Room",
                description = "Furniture for kids"
            )
        )

        val results = productDao.getProductsByCategory(emptyCategoryId).first()

        assertTrue(results.isEmpty())
    }
}
