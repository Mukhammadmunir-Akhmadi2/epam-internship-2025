package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Workout;

import java.util.List;

public interface WorkoutRepository {
    List<Workout> getWorkoutsByCoachId(String coachId);
    void saveWorkout(Workout workout);
    List<Workout> getAllWorkouts();
    List<Workout> getWorkoutsByUserId(String userId);
    void updateWorkout(Workout workout);
    Workout getWorkoutById(String workoutId);
}
