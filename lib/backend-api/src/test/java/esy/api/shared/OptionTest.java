package esy.api.shared;

import esy.rest.JsonJpaBuilder;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("fast")
public class OptionTest {

    public static Option createOption(final String key, final String value) {
        return JsonJpaBuilder.of(Option.class)
                .setValue(QOption.option.key, key)
                .setValue(QOption.option.value, value)
                .build();
    }

    @Test
    void compareToAndSortedSet() {
        final var alpha = createOption("alpha", "2");
        final var beta = createOption("beta", "1");
        final var alphaOther = createOption("alpha", "1");
        final var allOption = new TreeSet<Option>();
        allOption.add(beta);
        allOption.add(alpha);
        allOption.add(alphaOther);
        allOption.add(createOption("alpha", "2"));
        assertEquals(3, allOption.size());
        assertEquals(alphaOther, allOption.first());
        assertEquals(beta, allOption.last());
        assertEquals(alpha, createOption("alpha", "2"));
        assertEquals(0, alpha.compareTo(createOption("alpha", "2")));
        assertTrue(alpha.compareTo(beta) < 0);
        assertTrue(beta.compareTo(alpha) > 0);
    }
}
