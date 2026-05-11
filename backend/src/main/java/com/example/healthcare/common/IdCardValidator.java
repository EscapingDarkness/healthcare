package com.example.healthcare.common;

import java.time.DateTimeException;
import java.time.LocalDate;

public final class IdCardValidator {

    private static final int[] WEIGHTS = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    private static final char[] CHECK_CODES = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};

    private IdCardValidator() {
    }

    public static boolean isValid(String idCard) {
        if (idCard == null || !idCard.matches("^\\d{17}[\\dXx]$")) {
            return false;
        }
        if (!isBirthDateValid(idCard.substring(6, 14))) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (idCard.charAt(i) - '0') * WEIGHTS[i];
        }
        char expected = CHECK_CODES[sum % 11];
        return Character.toUpperCase(idCard.charAt(17)) == expected;
    }

    private static boolean isBirthDateValid(String birthDate) {
        try {
            int year = Integer.parseInt(birthDate.substring(0, 4));
            int month = Integer.parseInt(birthDate.substring(4, 6));
            int day = Integer.parseInt(birthDate.substring(6, 8));
            LocalDate date = LocalDate.of(year, month, day);
            return !date.isAfter(LocalDate.now()) && date.isAfter(LocalDate.of(1900, 1, 1));
        } catch (DateTimeException | NumberFormatException ex) {
            return false;
        }
    }
}
