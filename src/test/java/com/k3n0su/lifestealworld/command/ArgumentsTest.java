package com.k3n0su.lifestealworld.command;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ArgumentsTest {

    @Test
    void parsesAmountsInsideRange() {
        assertEquals(OptionalInt.of(3), Arguments.parseAmount("3", 1, 10));
        assertEquals(OptionalInt.of(0), Arguments.parseAmount("0", 0, 10));
        assertEquals(OptionalInt.of(10), Arguments.parseAmount(" 10 ", 1, 10));
    }

    @Test
    void rejectsInvalidAmounts() {
        assertEquals(OptionalInt.empty(), Arguments.parseAmount("0", 1, 10));
        assertEquals(OptionalInt.empty(), Arguments.parseAmount("-1", 1, 10));
        assertEquals(OptionalInt.empty(), Arguments.parseAmount("11", 1, 10));
        assertEquals(OptionalInt.empty(), Arguments.parseAmount("abc", 1, 10));
        assertEquals(OptionalInt.empty(), Arguments.parseAmount("2.5", 1, 10));
        assertEquals(OptionalInt.empty(), Arguments.parseAmount("99999999999999", 1, 10));
        assertEquals(OptionalInt.empty(), Arguments.parseAmount("", 1, 10));
        assertEquals(OptionalInt.empty(), Arguments.parseAmount(null, 1, 10));
    }

    @Test
    void matchingFiltersByPrefixIgnoringCase() {
        List<String> options = List.of("sethearts", "addhearts", "Info");
        assertEquals(List.of("sethearts"), Arguments.matching("SE", options));
        assertEquals(List.of("Info"), Arguments.matching("in", options));
        assertEquals(options, Arguments.matching("", options));
    }
}
