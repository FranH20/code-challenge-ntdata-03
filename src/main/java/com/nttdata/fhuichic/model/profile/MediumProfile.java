package com.nttdata.fhuichic.model.profile;

import com.nttdata.fhuichic.model.Exchange;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.OptionalDouble;

public class MediumProfile implements ProfileExchange{
    @Override
    public Exchange apply(List<Exchange> exchanges) {
        OptionalDouble buyAverageOpt = exchanges.stream()
                .mapToDouble(e -> e.getBuy().doubleValue())
                .average();

        OptionalDouble sellAverageOpt = exchanges.stream()
                .mapToDouble(e -> e.getSell().doubleValue())
                .average();

        double buyAverage = buyAverageOpt.orElse(0.0);
        double sellAverage = sellAverageOpt.orElse(0.0);

        Exchange newExchange = new Exchange();
        newExchange.setId("No aplica");
        newExchange.setBuy(BigDecimal.valueOf(buyAverage));
        newExchange.setSell(BigDecimal.valueOf(sellAverage));
        newExchange.setDateTime(LocalDateTime.now());
        return newExchange;
    }
}
