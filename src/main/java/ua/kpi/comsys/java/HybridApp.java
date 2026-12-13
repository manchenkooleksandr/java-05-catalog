package ua.kpi.comsys.java;

import java.util.List;
import ua.kpi.comsys.polyglot.java.JavaProductRepository;
import ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer;
import ua.kpi.comsys.polyglot.kotlin.StoreExtensionsKt;

public class HybridApp {
    public static void main(String[] args) {
        var repository = new JavaProductRepository();
        System.out.println(StoreExtensionsKt.storeHeader(repository));
        try (var service = new ProductCatalogOptimizer(repository)) {
            var summary = service.calculateBatchValueAsync(List.of(101L, 102L, 999L)).join();
            System.out.println(summary);
        }
    }
}
