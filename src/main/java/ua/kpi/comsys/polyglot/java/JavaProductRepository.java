package ua.kpi.comsys.polyglot.java;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.jspecify.annotations.Nullable;

public class JavaProductRepository {
    private final Map<Long, BigDecimal> prices = Map.of(
            101L, new BigDecimal("149.90"),
            102L, new BigDecimal("79.50"),
            103L, new BigDecimal("220.00"));

    public @Nullable BigDecimal findBasePrice(long productId) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(150, 251));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Price lookup interrupted", ex);
        }
        return prices.get(productId);
    }

    public String getStoreLocation() {
        return "KPI-COMSYS-MAIN";
    }
}
