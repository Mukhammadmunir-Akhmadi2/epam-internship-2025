package com.epam.edp.demo.dto;

import com.epam.edp.demo.enums.ActivityType;
import com.epam.edp.demo.enums.WorkoutState;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookWorkoutResponse {
    private ActivityType activity;
    private String clientId;
    private String coachId;
    private String dateTime;
    private String description;
    private String feedbackId;
    private String id;
    private String name;
    private WorkoutState state;
}
