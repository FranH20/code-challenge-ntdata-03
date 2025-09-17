package com.nttdata.fhuichic.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@ApplicationScoped
public class DateMapper {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Named("toLocalDateTime")
    public LocalDateTime toLocalDateTime(String date) {
        if (date == null) return null;
        return LocalDateTime.parse(date, FORMATTER);
    }
}