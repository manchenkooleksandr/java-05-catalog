package ua.kpi.comsys.polyglot.java;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer;
import ua.kpi.comsys.polyglot.kotlin.StoreExtensionsKt;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class CatalogInteropTest {
    @Test
    void javaClientUsesExtensionAndDefaultFacade() {
        var repository = new JavaProductRepository();
        assertEquals("<< STORE: KPI-COMSYS-MAIN >>", StoreExtensionsKt.storeHeader(repository));
        try (var service = new ProductCatalogOptimizer(repository)) {
            var result = service.calculateBatchValueAsync(List.of(101L, 102L, 999L)).join();
            assertEquals(new PricingSummary(3, new BigDecimal("239.40"), List.of("ALL")), result);
        }
    }

    @Test
    void staticOverloadsAllowExplicitAndDefaultFallback() {
        var repo = new JavaProductRepository();
        var result = ProductCatalogOptimizer.calculateBatchValueAsync(repo, List.of(999L, 999L),
                new BigDecimal("2.50")).join();
        assertEquals(2, result.processedCount());
        assertEquals(new BigDecimal("5.00"), result.totalCatalogValue());
        var empty = ProductCatalogOptimizer.calculateBatchValueAsync(repo, List.of()).join();
        assertEquals(0, empty.processedCount());
        assertEquals(BigDecimal.ZERO, empty.totalCatalogValue());
    }

    @Test
    void callsOverlapOnVirtualThreads() {
        var gate = new CountDownLatch(3);
        var repo = new JavaProductRepository() {
            @Override public BigDecimal findBasePrice(long id) {
                assertTrue(Thread.currentThread().isVirtual());
                gate.countDown();
                try {
                    assertTrue(gate.await(3, TimeUnit.SECONDS), "Expected concurrent lookups");
                } catch (InterruptedException ex) {
                    throw new AssertionError(ex);
                }
                return BigDecimal.valueOf(id);
            }
        };
        try (var service = new ProductCatalogOptimizer(repo)) {
            var result = service.calculateBatchValueAsync(List.of(1L, 2L, 3L)).join();
            assertEquals(BigDecimal.valueOf(6), result.totalCatalogValue());
        }
    }

    @Test
    void reportsRepositoryFailureInFuture() {
        var repo = new JavaProductRepository() {
            @Override public BigDecimal findBasePrice(long id) {
                throw new IllegalStateException("Price lookup failed");
            }
        };
        try (var service = new ProductCatalogOptimizer(repo)) {
            var future = service.calculateBatchValueAsync(List.of(1L));
            assertInstanceOf(IllegalStateException.class, assertThrows(CompletionException.class,
                    future::join).getCause());
        }
    }

    @Test
    void recordsSnapshotCollectionsAndValidateFields() {
        var ids = new ArrayList<>(List.of(101L));
        var query = new ProductBatchQuery(ids, "books");
        ids.clear();
        assertEquals(List.of(101L), query.productIds());
        assertThrows(UnsupportedOperationException.class, () -> query.productIds().clear());
        var categories = new ArrayList<>(List.of("books"));
        var summary = new PricingSummary(1, BigDecimal.ONE, categories);
        categories.clear();
        assertEquals(List.of("books"), summary.categories());
        assertThrows(NullPointerException.class, () -> new ProductBatchQuery(null, "all"));
        assertThrows(NullPointerException.class, () -> new ProductBatchQuery(List.of(), null));
        assertThrows(IllegalArgumentException.class, () -> new PricingSummary(-1, BigDecimal.ZERO, List.of()));
    }

    @Test
    void rejectsNegativeFallbackBeforeReturningFuture() {
        try (var service = new ProductCatalogOptimizer(new JavaProductRepository())) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.calculateBatchValueAsync(List.of(), BigDecimal.ONE.negate()));
        }
    }
}
