package ua.kpi.comsys.polyglot.kotlin

import java.math.BigDecimal
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import ua.kpi.comsys.polyglot.java.JavaProductRepository
import ua.kpi.comsys.polyglot.java.ProductBatchQuery

class BatchValueTest {
    @Test
    fun preservesRequestedCategoryAndDuplicateItems() = runBlocking {
        ProductCatalogOptimizer(JavaProductRepository()).use { optimizer ->
            val query = ProductBatchQuery(listOf(101L, 101L, 404L), "books")
            val result = optimizer.calculateBatchValue(query, BigDecimal.ZERO)
            assertEquals(3, result.processedCount())
            assertEquals(BigDecimal("299.80"), result.totalCatalogValue())
            assertEquals(listOf("books"), result.categories())
        }
    }
}
