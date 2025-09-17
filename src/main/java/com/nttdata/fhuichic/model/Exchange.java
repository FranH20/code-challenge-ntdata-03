package com.nttdata.fhuichic.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class Exchange {

    private String id;
    private BigDecimal buy;
    private BigDecimal sell;
    private LocalDateTime dateTime;

}
