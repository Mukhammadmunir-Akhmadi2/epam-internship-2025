package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.BookedWorkoutResponseBody;
import com.epam.edp.demo.dto.WorkoutDetailsResponseBody;

import java.util.List;

public interface WorkoutQueryService {
    List<WorkoutDetailsResponseBody> getAvailableWorkouts(String activityType, String date, String time, String coachId);
    List<BookedWorkoutResponseBody> getBookedWorkouts(String userId);
}