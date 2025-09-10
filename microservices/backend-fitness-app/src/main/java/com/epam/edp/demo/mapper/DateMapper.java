package com.epam.edp.demo.mapper;

import java.time.LocalDate;

public class DateMapper {

    public static LocalDate toLocalDate(String date) {
        String dateOnly;
        if (date.contains("T")) {
            dateOnly = date.split("T")[0];  // Extracts '2025-04-11' part
        } else {
            dateOnly = date;  // If no "T", assume it's already a valid date
        }
        return LocalDate.parse(dateOnly);
    }
}
