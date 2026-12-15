package esy.api.shared;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("fast")
class AddressTest {

    @ParameterizedTest
    @ValueSource(chars = {'|', ',', '-'})
    void of(final char delimiter) {
        final var address = Address.of(String.join(String.valueOf(delimiter)," Hauptstrasse 1 ", " 5020 ", " Salzburg ", " AT "), delimiter);
        assertEquals("Hauptstrasse 1", address.getStreet());
        assertEquals("5020", address.getZip());
        assertEquals("Salzburg", address.getCity());
        assertEquals("AT", address.getCountry());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "a|b|c",
            "a|b|c|d|e",
            "|5020|Salzburg|AT",
            "Hauptstrasse 1||Salzburg|AT",
            "Hauptstrasse 1|5020||AT",
            "Hauptstrasse 1|5020|Salzburg|",
            " |5020|Salzburg|AT"
    })
    void ofConstraints(final String value) {
        assertThrows(IllegalArgumentException.class, () -> Address.of(value, '|'));
    }
}
