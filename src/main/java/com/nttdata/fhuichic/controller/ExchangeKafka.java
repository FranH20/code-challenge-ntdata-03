package com.nttdata.fhuichic.controller;

import com.nttdata.fhuichic.model.Exchange;
import com.nttdata.fhuichic.sse.SseBroadcaster;
import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.MutinyEmitter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@Slf4j
@ApplicationScoped
public class ExchangeKafka {

    @Channel("exchange-out")
    MutinyEmitter<Exchange> emitter;

    @Inject
    SseBroadcaster broadcaster;

    public Uni<Void> send(Exchange exchange) {
        log.info("Sending exchange to Kafka exchange topic: {}", exchange.getId());
        return emitter.send(exchange);
    }

    @Incoming("exchange-in")
    public Uni<Void> exchangeIn(String jsonExchange) {
        log.info("Recibe Kafka event: {}", jsonExchange);
        return Uni.createFrom().item(jsonExchange)
                .onItem().call(receivedExchange -> broadcaster.sendEvent(jsonExchange))
                .onItem().ignore().andContinueWithNull()
                .onFailure().invoke(throwable -> log.error("Kafka error processing: {}", throwable.getMessage()))
                .onFailure().recoverWithNull();
    }

}
