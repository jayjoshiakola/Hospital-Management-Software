package com.sample.demo.util;

/**
 * Small helper utilities for handling human names consistently.
 */
public final class NameUtils {

    private NameUtils() {}

    /**
     * Capitalize each word in the input while preserving separators like hyphens and apostrophes.
     * Examples: "anne-marie" -> "Anne-Marie", "o'brien" -> "O'Brien"
     */
    public static String capitalizeWords(String str) {
        if (str == null || str.isBlank()) return str;
        return java.util.Arrays.stream(str.trim().split("\\s+"))
            .map(NameUtils::capitalizeCompound)
            .collect(java.util.stream.Collectors.joining(" "));
    }

    private static String capitalizeCompound(String token) {
        if (token == null || token.isEmpty()) return token;
        StringBuilder sb = new StringBuilder(token.length());
        boolean capitalizeNext = true;
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (capitalizeNext && Character.isLetter(c)) {
                sb.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                sb.append(Character.toLowerCase(c));
            }
            if (c == '-' || c == '\'' || c == '.') {
                capitalizeNext = true;
            }
        }
        return sb.toString();
    }
}
