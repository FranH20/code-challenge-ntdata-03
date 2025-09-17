package com.nttdata.fhuichic.service;

import com.nttdata.fhuichic.controller.ExchangeKafka;
import com.nttdata.fhuichic.model.Exchange;
import com.nttdata.fhuichic.model.RulesProfile;
import com.nttdata.fhuichic.model.profile.ProfileCreator;
import com.nttdata.fhuichic.model.profile.ProfileExchange;
import com.nttdata.fhuichic.repository.ExchangeRepository;
import com.nttdata.fhuichic.util.Utils;
import io.quarkus.logging.Log;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.util.Optional;

@ApplicationScoped
public class ExchangeServiceHandler implements ExchangeService {

    @Inject
    ExchangeRepository exchangeRepository;
    @Inject
    ExchangeKafka exchangeKafka;
    @Inject
    ProfileCreator profileCreator;

    @Override
    public Uni<Exchange> save(Exchange exchange) {
        return exchangeRepository.save(exchange)
                .onItem().call(this::sendToKafka)
                .onFailure().invoke(throwable ->
                        Log.errorf("Failed to save exchange to repository: %s", throwable.getMessage()));

    }

    @Override
    public Multi<Exchange> findAll() {
        return exchangeRepository.getAllExchanges();
    }

    @Override
    public Uni<Exchange> getExchangeByProfileByDate(RulesProfile profile, String dateStr) {
        Optional<LocalDate> optionalDate = Utils.parseDate(dateStr);

        Multi<Exchange> exchangeMulti = exchangeRepository.getAllExchanges();

        if (optionalDate.isPresent()) {
            LocalDate date = optionalDate.get();
            exchangeMulti = exchangeMulti.filter(exchange ->
                    exchange.getDateTime() != null && exchange.getDateTime().toLocalDate().isEqual(date)
            );
        }

        ProfileExchange profileInterface = profileCreator.getProfileExchange(profile);
        return exchangeMulti
                .collect().asList()
                .flatMap(exchanges -> Uni.createFrom().item(profileInterface.apply(exchanges)));
    }

        private Uni<Void> sendToKafka(Exchange savedExchange) {
        return exchangeKafka.send(savedExchange)
                .onItem().invoke(success -> Log.infof("Successfully sent to Kafka: %s", savedExchange.getId()))
                .onFailure().invoke(throwable ->
                        Log.errorf("Failed to send to Kafka: %s. Error: %s", savedExchange.getId(), throwable.getMessage()))
                .onFailure().recoverWithUni(throwable -> Uni.createFrom().emitter(emitter -> {
                    Log.warnf("Kafka send failed for Exchange %s, recovering gracefully.", savedExchange.getId());
                    emitter.complete(null);
                }));
    }
}
