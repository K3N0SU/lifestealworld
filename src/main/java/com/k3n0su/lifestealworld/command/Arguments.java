package com.k3n0su.lifestealworld.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;

public final class Arguments {

    public static final int MAX_AMOUNT = 10_000;

    private Arguments() {
    }

    public static OptionalInt parseAmount(String input, int min, int max) {
        if (input == null || input.isBlank() || input.length() > 11) {
            return OptionalInt.empty();
        }
        try {
            int value = Integer.parseInt(input.trim());
            if (value < min || value > max) {
                return OptionalInt.empty();
            }
            return OptionalInt.of(value);
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    public static List<String> matching(String prefix, Collection<String> options) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(option);
            }
        }
        return result;
    }
}
