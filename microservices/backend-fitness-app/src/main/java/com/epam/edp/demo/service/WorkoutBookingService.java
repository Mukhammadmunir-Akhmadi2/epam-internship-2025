package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.BookWorkoutRequestBody;

public interface WorkoutBookingService {
    String bookWorkout(BookWorkoutRequestBody requestBody);
}
