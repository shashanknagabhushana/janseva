package com.janseva.util;

public final class Masking {

    private Masking() {
    }

    public static String aadhaar(String value) {
        if (value == null || value.length() < 4) {
            return "********";
        }
        String last4 = value.substring(value.length() - 4);
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < value.length() - 4; i++) {
            masked.append('X');
        }
        return masked.append(last4).toString();
    }

    public static String email(String value) {
        if (value == null || value.indexOf('@') <= 1) {
            return value;
        }
        int at = value.indexOf('@');
        return value.charAt(0) + "***" + value.substring(at);
    }
}
