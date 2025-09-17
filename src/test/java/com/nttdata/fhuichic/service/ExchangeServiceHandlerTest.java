package com.nttdata.fhuichic.service;

import com.nttdata.fhuichic.controller.ExchangeKafka;
import com.nttdata.fhuichic.model.Exchange;
import com.nttdata.fhuichic.model.RulesProfile;
import com.nttdata.fhuichic.model.profile.*;
import com.nttdata.fhuichic.repository.ExchangeRepository;
import com.nttdata.fhuichic.utils.TestUtils;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ExchangeServiceHandlerTest {

    @InjectMocks
    ExchangeServiceHandler exchangeServiceHandler;

    @Mock
    ExchangeRepository exchangeRepository;
    @Mock
    ExchangeKafka exchangeKafka;
    @Mock
    ProfileCreator profileCreator;

    static Stream<Arguments> testGetExchangeParameters() {
        return Stream.of(
                Arguments.of("data/service/exchange-01.json"),
                Arguments.of("data/service/exchange-02.json")
        );
    }

    @DisplayName("Dado diferentes json, cuando se guarda, debe ejecutarse correctamente")
    @ParameterizedTest(name = "{index}-{0}")
    @MethodSource("testGetExchangeParameters")
    void save(String path) {
        Exchange mockExchange = TestUtils.generateObject(path, Exchange.class);

        Mockito.when(exchangeRepository.save(Mockito.any(Exchange.class)))
                .thenReturn(Uni.createFrom().item(mockExchange));
        Mockito.when(exchangeKafka.send(Mockito.any(Exchange.class)))
                .thenReturn(Uni.createFrom().voidItem());

        Exchange result  = exchangeServiceHandler.save(mockExchange)
                .await().indefinitely();

        Assertions.assertNotNull(mockExchange);
        assertEquals(mockExchange.getId(), result.getId());
        assertEquals(mockExchange.getBuy(), result.getBuy());
        assertEquals(mockExchange.getSell(), result.getSell());
        assertEquals(mockExchange.getDateTime().toString(), result.getDateTime().toString());

        Mockito.verify(exchangeRepository, Mockito.times(1)).save(mockExchange);
        Mockito.verify(exchangeKafka, Mockito.times(1)).send(mockExchange);

    }

    @Test
    @DisplayName("Dado un Exchange, cuando se guarda, debe ocurrir un error en la base de datos")
    void testSaveDatabaseFailure() {
        Exchange mockExchange = TestUtils.generateObject("data/service/exchange-failed.json", Exchange.class);

        Mockito.when(exchangeRepository.save(Mockito.any(Exchange.class)))
                .thenReturn(Uni.createFrom().failure(new RuntimeException("Database error")));

        Uni<Exchange> uniExchange = exchangeServiceHandler.save(mockExchange);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> uniExchange.await().indefinitely()
        );

        assertEquals("Database error", thrown.getMessage());
        Mockito.verify(exchangeRepository, Mockito.times(1)).save(mockExchange);
        Mockito.verify(exchangeKafka, Mockito.never()).send(Mockito.any(Exchange.class));
    }

    @Test
    @DisplayName("Dado un Exchange, cuando se registra en kafka, ocurre un error de kafka")
    void testSaveKafkaFailure() {
        Exchange mockExchange = TestUtils.generateObject("data/service/exchange-failed.json", Exchange.class);

        Mockito.when(exchangeRepository.save(Mockito.any(Exchange.class)))
                .thenReturn(Uni.createFrom().item(mockExchange));
        Mockito.when(exchangeKafka.send(Mockito.any(Exchange.class)))
                .thenReturn(Uni.createFrom().failure(new RuntimeException("Kafka error")));

        assertDoesNotThrow(() -> {
            exchangeServiceHandler.save(mockExchange)
                    .await()
                    .indefinitely();
        });

        Mockito.verify(exchangeRepository, Mockito.times(1)).save(mockExchange);
        Mockito.verify(exchangeKafka, Mockito.times(1)).send(Mockito.any(Exchange.class));
    }

    @Test
    @DisplayName("Dado una lista de inputs, cuando se lista, debe retornar la lista correctamente")
    void findAll() {
        Exchange mockExchange01 = TestUtils.generateObject("data/service/exchange-01.json", Exchange.class);
        Exchange mockExchange02 = TestUtils.generateObject("data/service/exchange-01.json", Exchange.class);

        Mockito.when(exchangeRepository.getAllExchanges()).thenReturn(
                Multi.createFrom().iterable(Arrays.asList(mockExchange01, mockExchange02))
        );
        List<Exchange> exchangesResult = exchangeServiceHandler.findAll()
                .collect().asList()
                .await().indefinitely();

        assertEquals(2, exchangesResult.size());
        assertNotNull(mockExchange01);
        assertEquals(exchangesResult.get(0).getId(), mockExchange01.getId());
        assertNotNull(mockExchange02);
        assertEquals(exchangesResult.get(1).getId(), mockExchange02.getId());

        Mockito.verify(exchangeRepository, Mockito.times(1)).getAllExchanges();
    }

    @Test
    @DisplayName("Dado un LOW, cuando se lista por fecha, debe retornar el buy más bajo")
    void getExchangeByLowProfileByDate() {
        RulesProfile profile = RulesProfile.LOW;
        String date = "06-09-2025";
        List<Exchange> exchanges = TestUtils.generateObjectList("data/service/exchanges-result.json", Exchange.class);

        Mockito.when(exchangeRepository.getAllExchanges())
                .thenReturn(Multi.createFrom().iterable(exchanges));

        Mockito.when(profileCreator.getProfileExchange(profile))
                .thenReturn(new LowProfile());

        Exchange exchange = exchangeServiceHandler.getExchangeByProfileByDate(profile, date)
                .await().indefinitely();

        assertNotNull(exchange);
        assertNotNull(exchange.getId());
        assertNotNull(exchange.getSell());
        assertNotNull(exchange.getBuy());
        assertNotNull(exchange.getDateTime());
        assertEquals(new BigDecimal("20.00"), exchange.getBuy());
    }

    @Test
    @DisplayName("Dado un MEDIUM, cuando se lista por fecha, debe retornar el buy promedio")
    void getExchangeByMediumProfileByDate() {
        RulesProfile profile = RulesProfile.MEDIUM;
        String date = "06-09-2025";
        List<Exchange> exchanges = TestUtils.generateObjectList("data/service/exchanges-result.json", Exchange.class);

        Mockito.when(exchangeRepository.getAllExchanges())
                .thenReturn(Multi.createFrom().iterable(exchanges));

        Mockito.when(profileCreator.getProfileExchange(profile))
                .thenReturn(new MediumProfile());

        Exchange exchange = exchangeServiceHandler.getExchangeByProfileByDate(profile, date)
                .await().indefinitely();

        assertNotNull(exchange);
        assertNotNull(exchange.getId());
        assertNotNull(exchange.getSell());
        assertNotNull(exchange.getBuy());
        assertNotNull(exchange.getDateTime());
        assertEquals(new BigDecimal("83.33333333333333"), exchange.getBuy());
    }

    @Test
    @DisplayName("Dado un HIGH, cuando se lista por fecha, debe retornar el buy promedio")
    void getExchangeByHighProfileByDate() {
        RulesProfile profile = RulesProfile.HIGH;
        String date = "06-09-2025";
        List<Exchange> exchanges = TestUtils.generateObjectList("data/service/exchanges-result.json", Exchange.class);

        Mockito.when(exchangeRepository.getAllExchanges())
                .thenReturn(Multi.createFrom().iterable(exchanges));

        Mockito.when(profileCreator.getProfileExchange(profile))
                .thenReturn(new HighProfile());

        Exchange exchange = exchangeServiceHandler.getExchangeByProfileByDate(profile, date)
                .await().indefinitely();

        assertNotNull(exchange);
        assertNotNull(exchange.getId());
        assertNotNull(exchange.getSell());
        assertNotNull(exchange.getBuy());
        assertNotNull(exchange.getDateTime());
        assertEquals(new BigDecimal("180.00"), exchange.getBuy());

    }
}