package esy.rest;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("fast")
class JsonJpaMapperTest {

    @Test
    void parseJsonContentAppliesAllPatchersToEachValue() {
        final var allInvocation = new ArrayList<String>();
        final var allValue = new JsonJpaMapper().parseJsonContent(
                """
                {"content":[1,2]}""",
                Integer.class,
                value -> allInvocation.add("A:" + value),
                value -> allInvocation.add("B:" + value));

        assertEquals(List.of(1, 2), allValue);
        assertEquals(List.of("A:1", "B:1", "A:2", "B:2"), allInvocation);
    }
}
