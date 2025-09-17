package com.nttdata.fhuichic.mapper;

import com.nttdata.fhuichic.dto.ExchangeDto;
import com.nttdata.fhuichic.model.Exchange;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "jakarta", uses = DateMapper.class)
public interface ExchangeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "buy", source = "buy")
    @Mapping(target = "sell", source = "sell")
    @Mapping(target = "dateTime", source = "dateTime", qualifiedByName = "toLocalDateTime")
    Exchange dtoToExchange(ExchangeDto exchangeDto);

}
