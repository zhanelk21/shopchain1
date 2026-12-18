package com.shopchain.application.service;

import com.shopchain.domain.exception.ValidationException;
import java.math.BigDecimal;

/** Енгізілген деректерді тексеретін көмекші класс. */
final class Validator {
    private Validator() { }

    static void requireText(String value, String field) throws ValidationException {
        if (value == null || value.isBlank()) throw new ValidationException("«" + field + "» өрісі бос болмауы керек");
    }
    static void requirePositive(BigDecimal value, String field) throws ValidationException {
        if (value == null || value.signum() <= 0) throw new ValidationException("«" + field + "» нөлден үлкен болуы керек");
    }
    static void requireNotNegative(BigDecimal value, String field) throws ValidationException {
        if (value == null || value.signum() < 0) throw new ValidationException("«" + field + "» теріс болмауы керек");
    }
}
