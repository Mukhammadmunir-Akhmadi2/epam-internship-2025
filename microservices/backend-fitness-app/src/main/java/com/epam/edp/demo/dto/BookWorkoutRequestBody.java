package com.epam.edp.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookWorkoutRequestBody {
    @NotNull(message = "Client id cannot be empty")
    private String clientId;
    @NotNull(message = "Coach id cannot be empty")
    private String coachId;
    @NotNull(message = "Date cannot be empty")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date format must be YYYY-MM-DD")
    private String date;
    @NotNull(message = "Time slot cannot be empty")
    private String timeSlot;
}