package com.ua.foxminded.universityscheduleproject.util;

import com.ua.foxminded.universityscheduleproject.exceptions.EmptyInfoFieldException;
import com.ua.foxminded.universityscheduleproject.exceptions.IdFieldIsBlankException;
import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;

public class ServiceValidator {

    private ServiceValidator() {
    }

    public static void requireValidString(String value, String message) {
        if (value == null || value.isBlank()) throw new EmptyInfoFieldException(message);
    }

    public static void requirePositiveId(Long value, String message) {
        if (value == null || value <= 0) throw new IdFieldIsBlankException(message);
    }
}
