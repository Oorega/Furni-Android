package com.example.furni.ui.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.furni.data.entity.Product
import com.example.furni.ui.products.ProductImage

@Composable
fun ChatProductCard(
    product: Product,
    quantityInCart: Int,
    onAddToCart: () -> Unit,
    onOpen: () -> Unit
) {
    val inStock = product.quantity > 0
    val canAdd = inStock && quantityInCart < product.quantity

    Card(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProductImage(
                imageUrl = product.imageUrl,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                targetWidthPx = 300
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.SemiBold)
                Text(
                    "$" + "%.2f".format(product.price),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    if (inStock) "In stock (${product.quantity} left" else "Out of stock",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (inStock) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.error
                )
                if (quantityInCart > 0) {
                    Text(
                        "In your cart: $quantityInCart",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(4.dp))
                Button(onClick = onAddToCart, enabled = canAdd) {
                    Text("Add to cart")
                }
            }
        }
    }
}