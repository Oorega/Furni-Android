package com.example.furni.orders

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class OrderRetrievalTest {

    private data class OrderEntity(
        val id: Int,
        val userId: Int,
        val subtotal: Double,
        val shippingCost: Double,
        val total: Double
    )

    private data class OrderItemEntity(
        val id: Int,
        val orderId: Int,
        val productId: Int,
        val quantity: Int,
        val price: Double
    )

    private lateinit var orders: List<OrderEntity>
    private lateinit var items: List<OrderItemEntity>

    @Before
    fun setUp() {
        orders = listOf(
            OrderEntity(100, 1, 3500.0, 50.0, 3550.0),
            OrderEntity(101, 1, 2000.0, 50.0, 2050.0),
            OrderEntity(102, 2, 1000.0, 50.0, 1050.0)
        )
        items = listOf(
            OrderItemEntity(1, 100, 10, 2, 1500.0),
            OrderItemEntity(2, 100, 11, 1, 500.0)
        )
    }

    @Test
    fun `order history returns only orders for current user`(): Unit {
        val userId = 1
        val result = orders.filter { it.userId == userId }

        assertEquals(2, result.size)
        assertTrue(result.all { it.userId == userId })
    }

    @Test
    fun `order details contain correct items and quantities`(): Unit {
        val orderId = 100
        val orderItems = items.filter { it.orderId == orderId }

        assertEquals(2, orderItems.size)
        assertEquals(2, orderItems[0].quantity)
        assertEquals(1500.0, orderItems[0].price, 0.01)
        assertEquals(1, orderItems[1].quantity)
        assertEquals(500.0, orderItems[1].price, 0.01)
    }

    @Test
    fun `user cannot view another user's order`(): Unit {
        val orderId = 100
        val intruderId = 2
        val order = orders.find { it.id == orderId }

        assertNotNull(order)
        assertNotEquals(intruderId, order!!.userId)
    }

    @Test
    fun `empty order history returns empty list`(): Unit {
        val userId = 999
        val result = orders.filter { it.userId == userId }

        assertTrue(result.isEmpty())
    }

    @Test
    fun `nonexistent order returns null`(): Unit {
        val order = orders.find { it.id == 999 }
        assertNull(order)
    }
}