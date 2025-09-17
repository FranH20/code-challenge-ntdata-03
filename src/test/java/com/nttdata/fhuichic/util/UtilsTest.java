package com.nttdata.fhuichic.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {

    @Test
    @DisplayName("Dado una fecha válida, cuando se parsea, debe retornar un Optional con la fecha correcta")
    void testParseDate_ValidDate_ReturnsCorrectOptional() {
        String validDateStr = "25-12-2023";
        Optional<LocalDate> result = Utils.parseDate(validDateStr);
        assertTrue(result.isPresent());
        assertEquals(LocalDate.of(2023, 12, 25), result.get());
    }

    @Test
    @DisplayName("Dado un string nulo o vacío, cuando se parsea, debe retornar un Optional vacío")
    void testParseDate_NullOrEmptyString_ReturnsEmptyOptional() {
        assertEquals(Optional.empty(), Utils.parseDate(null));
        assertEquals(Optional.empty(), Utils.parseDate(""));
        assertEquals(Optional.empty(), Utils.parseDate("   "));
    }

    @Test
    @DisplayName("Dado un formato de fecha inválido, cuando se parsea, debe lanzar IllegalArgumentException")
    void testParseDate_InvalidFormat_ThrowsIllegalArgumentException() {
        String invalidDateStr = "2023/12/25";
        assertThrows(IllegalArgumentException.class, () -> Utils.parseDate(invalidDateStr));
    }

    @Test
    @DisplayName("Dado una fecha válida, cuando se valida, debe retornar true")
    void testIsValidDate_ValidDate_ReturnsTrue() {
        assertTrue(Utils.isValidDate("01-01-2024"));
    }

    @Test
    @DisplayName("Dado un formato de fecha inválido, cuando se valida, debe retornar false")
    void testIsValidDate_InvalidFormat_ReturnsFalse() {
        assertFalse(Utils.isValidDate("2024/01/01"));
    }

    @Test
    @DisplayName("Dado un día inválido, cuando se valida la fecha, debe retornar false")
    void testIsValidDate_InvalidDay_ReturnsFalse() {
        assertFalse(Utils.isValidDate("32-01-2024"));
    }

    @Test
    @DisplayName("Dado un string nulo o vacío, cuando se valida la fecha, debe retornar false")
    void testIsValidDate_NullOrEmptyString_ReturnsFalse() {
        assertFalse(Utils.isValidDate(null));
        assertFalse(Utils.isValidDate(""));
    }

    @Test
    @DisplayName("Dado fechas no coincidentes, cuando se comparan, debe retornar false")
    void testIsEqualsDate_NonMatchingDates_ReturnsFalse() {
        assertFalse(Utils.isEqualsDate("25-12-2023", "26-12-2023T10:00:00"));
    }

    @Test
    @DisplayName("Dado un formato inválido en la primera fecha, cuando se comparan, debe retornar false")
    void testIsEqualsDate_InvalidDate1Format_ReturnsFalse() {
        assertFalse(Utils.isEqualsDate("2023/12/25", "2023-12-25T10:00:00"));
    }

    @Test
    @DisplayName("Dado un formato inválido en la segunda fecha, cuando se comparan, debe retornar false")
    void testIsEqualsDate_InvalidDate2Format_ReturnsFalse() {
        assertFalse(Utils.isEqualsDate("25-12-2023", "2023/12/25T10:00:00"));
    }

    @Test
    @DisplayName("Dado que la segunda fecha no contiene 'T', cuando se comparan, debe retornar false")
    void testIsEqualsDate_Date2WithoutT_ReturnsFalse() {
        assertFalse(Utils.isEqualsDate("25-12-2023", "2023-12-25"));
    }

    @Test
    @DisplayName("Dado una entrada nula, cuando se comparan fechas, debe retornar false")
    void testIsEqualsDate_NullInput_ReturnsFalse() {
        assertFalse(Utils.isEqualsDate("25-12-2023", null));
        assertFalse(Utils.isEqualsDate(null, "2023-12-25T10:00:00"));
    }
}