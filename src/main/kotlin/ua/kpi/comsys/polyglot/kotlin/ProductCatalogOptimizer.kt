package ua.kpi.comsys.polyglot.kotlin

import java.math.BigDecimal
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import kotlinx.coroutines.*
import kotlinx.coroutines.future.future
import ua.kpi.comsys.polyglot.java.JavaProductRepository
import ua.kpi.comsys.polyglot.java.PricingSummary
import ua.kpi.comsys.polyglot.java.ProductBatchQuery

class ProductCatalogOptimizer(private val repository: JavaProductRepository) : AutoCloseable {
    private val dispatcher = Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    suspend fun calculateBatchValue(query: ProductBatchQuery, defaultPrice: BigDecimal): PricingSummary =
        coroutineScope {
            require(defaultPrice.signum() >= 0) { "Fallback price must be non-negative" }
            val prices = query.productIds().map { id ->
                async(dispatcher) {
                    runInterruptible { repository.findBasePrice(id) } ?: defaultPrice
                }
            }.awaitAll()
            val total = prices.fold(BigDecimal.ZERO, BigDecimal::add)
            PricingSummary(prices.size, total, listOf(query.categoryFilter()))
        }

    @JvmOverloads
    @Throws(IllegalArgumentException::class)
    fun calculateBatchValueAsync(
        productIds: List<Long>,
        defaultPrice: BigDecimal = BigDecimal.TEN
    ): CompletableFuture<PricingSummary> {
        require(defaultPrice.signum() >= 0) { "Fallback price must be non-negative" }
        val query = ProductBatchQuery(productIds, "ALL")
        return scope.future { calculateBatchValue(query, defaultPrice) }
    }

    override fun close() {
        scope.cancel()
        dispatcher.close()
    }

    companion object {
        @JvmStatic
        @JvmOverloads
        @Throws(IllegalArgumentException::class)
        fun calculateBatchValueAsync(
            repository: JavaProductRepository,
            productIds: List<Long>,
            defaultPrice: BigDecimal = BigDecimal.TEN
        ): CompletableFuture<PricingSummary> {
            val service = ProductCatalogOptimizer(repository)
            try {
                val result = service.calculateBatchValueAsync(productIds, defaultPrice)
                // Close off the dispatcher's workers so the executor can finish joining them.
                result.whenCompleteAsync { _, _ -> service.close() }
                return result
            } catch (ex: RuntimeException) {
                service.close()
                throw ex
            }
        }
    }
}
