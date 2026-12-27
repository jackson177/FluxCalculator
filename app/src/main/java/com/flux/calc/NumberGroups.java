package com.flux.calc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Display only. Keep raw arithmetic, clipboard values and history data unchanged. */
public final class NumberGroups {
    private static final Pattern NUMBER = Pattern.compile(
        "(?:[0-9]++(?:\\.[0-9]*+)?|\\.[0-9]++)(?:E[+-]?[0-9]++)?");

    // Mark the digit immediately before each separator, never a fraction or exponent.
    static boolean[] positions(CharSequence input) {
        boolean[] marks = new boolean[input.length()];
        Matcher numbers = NUMBER.matcher(input);
        while (numbers.find()) {
            int start = numbers.start(), end = start;
            while (end < numbers.end() && input.charAt(end) >= '0' && input.charAt(end) <= '9') end++;
            for (int i = end - 4; i >= start; i -= 3) marks[i] = true;
        }
        return marks;
    }

    public static String display(String raw) {
        boolean[] marks = positions(raw);
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            out.append(raw.charAt(i));
            if (marks[i]) out.append(',');
        }
        return out.toString();
    }
}
