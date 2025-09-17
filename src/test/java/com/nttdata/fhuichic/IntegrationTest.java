package com.nttdata.fhuichic;

import com.nttdata.fhuichic.dto.ExchangeDto;
import com.nttdata.fhuichic.sse.SseBroadcaster;
import com.nttdata.fhuichic.utils.TestUtils;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.concurrent.CompletableFuture;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;

@QuarkusTest
@QuarkusTestResource(KafkaTestResource.class)
@Testcontainers
public class IntegrationTest {

//    @ConfigProperty(name = "kafka.bootstrap.servers")
//    String kafkaBootstrapServers;

//    private RequestSpecification requestSpec;
//
//    private Consumer<String, String> kafkaConsumer;
//
//    @BeforeEach
//    void setUp() {
//        requestSpec = given()
//                .contentType(ContentType.JSON)
//                .accept(ContentType.JSON);
//
//        setupKafkaConsumer();
//    }
//
//    private void setupKafkaConsumer() {
//        Properties props = new Properties();
//        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
//        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-consumer-group");
//        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
//        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
//        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
//        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);
//
//        kafkaConsumer = new KafkaConsumer<>(props);
//        kafkaConsumer.subscribe(Collections.singletonList("exchange-events"));
//    }

    @Inject
    SseBroadcaster broadcaster;

    @Test
    @DisplayName("Dado un ExchangeDto válido, cuando se llama al endpoint /exchange/, entonces se guarda correctamente y se recibe un 204")
    void testSaveExchange_Success() {
        ExchangeDto exchangeDto = TestUtils.generateObject("data/integration/exchange-01.json", ExchangeDto.class);

        given()
                .contentType(ContentType.JSON)
                .body(exchangeDto)
                .when()
                .post("/exchange/")
                .then()
                .statusCode(204);
    }

    @Test
    @DisplayName("Dado un ExchangeDto inválido, cuando se llama al endpoint /exchange/, entonces no se guarda y se recibe un 400")
    void testSaveExchange_NullData() {
        ExchangeDto exchangeDto = TestUtils.generateObject("data/integration/exchange-error.json", ExchangeDto.class);

        given()
                .contentType(ContentType.JSON)
                .body(exchangeDto)
                .when()
                .post("/exchange/")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Dado una fecha inválida, cuando se llama al endpoint /exchange/, entonces no se guarda y se recibe un 400")
    void testSaveExchange_InvalidDateData() {
        ExchangeDto exchangeDto = TestUtils.generateObject("data/integration/exchange-error.json", ExchangeDto.class);

        given()
                .contentType(ContentType.JSON)
                .body(exchangeDto)
                .when()
                .post("/exchange/")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Cuando se llama al endpoint /exchange/all, entonces se obtiene una lista de exchanges y se recibe un 200")
    void testGetExchange_Success() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/exchange/all")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThan(0));
    }

    @Test
    @DisplayName("Cuando se llama al endpoint /exchange/realtime, entonces se establece una conexión SSE y se recibe un 200")
    void testGetExchangeRealTime_SseEndpoint() throws Exception {
        System.out.println("🧪 TEST SSE - FLUJO CORRECTO");

        ExchangeDto exchangeDto = TestUtils.generateObject("data/integration/exchange-01.json", ExchangeDto.class);

        CompletableFuture.supplyAsync(() -> {
            try {
                return given()
                        .when()
                        .get("/exchange/realtime")
                        .then()
                        .statusCode(200)
                        .contentType("text/event-stream")
                        .extract()
                        .asString();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        Thread.sleep(1000);

        given()
                .contentType(ContentType.JSON)
                .body(exchangeDto)
                .when()
                .post("/exchange/")
                .then()
                .statusCode(204);

    }

    @Test
    @DisplayName("Cuando se llame al endpoint /exchange/{profile}, entonces se obtiene el exchange correspondiente y se recibe un 200")
    void testGetExchangeByProfile_Success() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/exchange/MEDIUM?date=01-09-2025")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON);
    }

}