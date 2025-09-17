package com.nttdata.fhuichic.repository;

import com.nttdata.fhuichic.model.Exchange;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class ExchangeRepository {

    private final Map<String, Exchange> exchanges = new ConcurrentHashMap<String, Exchange>();

    public Uni<Exchange> save(Exchange exchange) {
        return Uni.createFrom().item(() -> {
            String uuid = UUID.randomUUID().toString();
            exchange.setId(uuid);
            exchanges.put(uuid, exchange);
            return exchange;
        });
    }

    public Uni<Exchange> getExchange(String uuid) {
        return Uni.createFrom().item(exchanges.get(uuid));
    }

    public Multi<Exchange> getAllExchanges() {
        return Multi.createFrom().iterable(exchanges.values());
    }

    public ExchangeRepository() {
        Exchange exchange1 = new Exchange();
        exchange1.setId("ex1");
        exchange1.setBuy(new BigDecimal("100.50"));
        exchange1.setSell(new BigDecimal("105.75"));
        exchange1.setDateTime(LocalDateTime.of(2025, 9, 1, 14, 30));

        Exchange exchange2 = new Exchange();
        exchange2.setId("ex2");
        exchange2.setBuy(new BigDecimal("200.00"));
        exchange2.setSell(new BigDecimal("210.00"));
        exchange2.setDateTime(LocalDateTime.of(2025, 9, 1, 10, 15));

        exchanges.put(exchange1.getId(), exchange1);
        exchanges.put(exchange2.getId(), exchange2);
    }

}
