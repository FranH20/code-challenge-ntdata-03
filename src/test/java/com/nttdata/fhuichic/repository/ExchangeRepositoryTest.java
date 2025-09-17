package com.nttdata.fhuichic.repository;

import com.nttdata.fhuichic.model.Exchange;
import com.nttdata.fhuichic.utils.TestUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class ExchangeRepositoryTest {

    @InjectMocks
    ExchangeRepository exchangeRepository;

    @Test
    @DisplayName("Cuando se guarda un exchange, entonces se retorna el exchange guardado con id no nulo")
    void save() {
        Exchange exchange = TestUtils.generateObject("data/service/exchange-01.json", Exchange.class);
        Exchange exchangeSaved = exchangeRepository.save(exchange).await().indefinitely();

        assertNotNull(exchangeSaved);
        assertNotNull(exchangeSaved.getId());
        assertNotNull(exchangeSaved.getBuy());
        assertNotNull(exchangeSaved.getSell());
        assertNotNull(exchangeSaved.getDateTime());

    }

    @Test
    @DisplayName("Cuando se obtiene un exchange por id, entonces se retorna el exchange correspondiente")
    void getExchange() {
        exchangeRepository.getExchange("ex1")
                .subscribe().with(exchange -> {
                    assertNotNull(exchange);
                    assertEquals("ex1", exchange.getId());
                    assertEquals(100.50, exchange.getBuy().compareTo(new java.math.BigDecimal("100.50")));
                    assertEquals(105.75, exchange.getSell().compareTo(new java.math.BigDecimal("105.75")));
                    assertEquals(java.time.LocalDateTime.of(2025, 9, 1, 14, 30), exchange.getDateTime());
                });
    }

    @Test
    @DisplayName("Cuando se obtienen todos los exchanges, entonces se retorna la lista de exchanges")
    void getAllExchanges() {
        exchangeRepository.getAllExchanges()
                .collect().asList()
                .subscribe().with(exchanges -> {
                    assertNotNull(exchanges);
                    assertEquals(2, exchanges.size());
                });
    }
}