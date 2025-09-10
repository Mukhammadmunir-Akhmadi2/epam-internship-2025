package com.epam.edp.demo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostFeedbackRequestBody {
    @NotNull(message = "Client id cannot be empty")
    private String clientId;
    @NotNull(message = "Coach id cannot be empty")
    private String coachId;
    @NotNull(message = "Comment cannot be empty")
    private String comment;
    private Integer rating;
    @NotNull(message = "Workout id cannot be empty")
    private String workoutId;
}
