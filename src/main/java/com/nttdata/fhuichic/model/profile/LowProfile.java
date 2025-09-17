package com.nttdata.fhuichic.model.profile;

import com.nttdata.fhuichic.model.Exchange;

import java.util.Comparator;
import java.util.List;

public class LowProfile implements ProfileExchange {
    @Override
    public Exchange apply(List<Exchange> exchanges) {
        return exchanges.stream().min(Comparator.comparing(Exchange::getBuy)).orElse(null);
    }
}
