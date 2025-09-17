package com.nttdata.fhuichic.service;

import com.nttdata.fhuichic.model.RulesProfile;
import com.nttdata.fhuichic.model.Exchange;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;

public interface ExchangeService {

    Uni<Exchange> save(Exchange exchange);

    Multi<Exchange> findAll();

    Uni<Exchange> getExchangeByProfileByDate(RulesProfile profile, String date);
}
