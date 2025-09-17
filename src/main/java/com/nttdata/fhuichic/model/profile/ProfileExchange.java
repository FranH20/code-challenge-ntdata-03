package com.nttdata.fhuichic.model.profile;

import com.nttdata.fhuichic.model.Exchange;

import java.util.List;

public interface ProfileExchange {
    Exchange apply(List<Exchange> exchange);
}
