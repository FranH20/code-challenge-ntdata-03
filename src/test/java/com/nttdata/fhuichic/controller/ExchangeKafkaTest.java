package com.nttdata.fhuichic.controller;

import com.nttdata.fhuichic.model.Exchange;
import com.nttdata.fhuichic.sse.SseBroadcaster;
import com.nttdata.fhuichic.utils.TestUtils;
import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.MutinyEmitter;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ExchangeKafkaTest {

    @InjectMocks
    ExchangeKafka exchangeKafka;

    @Mock
    MutinyEmitter<Exchange> emitter;

    @Mock
    SseBroadcaster broadcaster;

    @Test
    @DisplayName("Dado un exchange, cuando se envía, debe ejecutarse correctamente")
    void send() {
        Exchange exchange = TestUtils.generateObject("data/service/exchange-01.json", Exchange.class);
        Mockito.when(emitter.send(Mockito.any(Exchange.class))).thenReturn(Uni.createFrom().voidItem());
        assertNotNull(exchange);
        exchangeKafka.send(exchange).await().indefinitely();
        Mockito.verify(emitter, Mockito.times(1)).send(Mockito.any(Exchange.class));
    }

    @Test
    @DisplayName("Dado un evento Kafka, cuando se recibe, debe ejecutarse correctamente")
    void exchangeIn() {
        String exchange = """
                {
                  "id": "2d980a37-ecaa-48ed-bea4-8218b779f0d3",
                  "buy": 50.00,
                  "sell": 150.00,
                  "dateTime": "2023-10-27T10:00:00"
                }
        """;

        Mockito.when(broadcaster.sendEvent(Mockito.anyString()))
                .thenReturn(Uni.createFrom().voidItem());

        exchangeKafka.exchangeIn(exchange).await().indefinitely();

        Mockito.verify(broadcaster, Mockito.times(1)).sendEvent(Mockito.anyString());

    }

    @Test
    @DisplayName("Dado un evento Kafka, cuando se recibe, debe ejecutarse correctamente")
    void exchangeFailureIn() {
        String exchange = """
                {
                  "id": "2d980a37-ecaa-48ed-bea4-8218b779f0d3",
                  "buy": 50.00,
                  "sell": 150.00,
                  "dateTime": "2023-10-27T10:00:00"
                }
        """;

        Mockito.when(broadcaster.sendEvent(Mockito.anyString()))
                .thenReturn(Uni.createFrom().failure(new RuntimeException("SSE error")));

        assertDoesNotThrow(() ->
                exchangeKafka.exchangeIn(exchange).await().indefinitely()
                );


        Mockito.verify(broadcaster, Mockito.times(1)).sendEvent(Mockito.anyString());

    }
}