
package it.unifi.ast.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.YearMonth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class YearMonthConverterTest {

    private YearMonthConverter converter;

    @BeforeEach
    void setUp() {
        converter = new YearMonthConverter();
    }

    @Test
    void shouldConvertYearMonthToDatabaseString() {
        YearMonth month = YearMonth.of(2026, 12);

        String result = converter.convertToDatabaseColumn(month);

        assertEquals("2026-12", result);
    }

    @Test
    void shouldReturnNullWhenConvertingNullYearMonth() {
        String result = converter.convertToDatabaseColumn(null);

        assertNull(result);
    }

    @Test
    void shouldConvertDatabaseStringToYearMonth() {
        YearMonth result =
                converter.convertToEntityAttribute("2026-12");

        assertEquals(YearMonth.of(2026, 12), result);
    }

    @Test
    void shouldReturnNullWhenConvertingNullDatabaseValue() {
        YearMonth result =
                converter.convertToEntityAttribute(null);

        assertNull(result);
    }
}
