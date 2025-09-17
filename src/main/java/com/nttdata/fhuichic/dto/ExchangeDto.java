package com.nttdata.fhuichic.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record ExchangeDto(
        @Positive
        @NotNull
        Double buy,
        @Positive
        @NotNull
        Double sell,
        @Pattern(regexp = "\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}", message = "Formato de fecha incorrecto")
        @NotNull
        String dateTime
) { }
