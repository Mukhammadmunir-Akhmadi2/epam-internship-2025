package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.repository.impl.WorkoutRepositoryImpl;
import com.epam.edp.demo.service.WorkoutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkoutServiceImpl implements WorkoutService {

    @Autowired
    private final WorkoutRepositoryImpl workoutRepository;

    public WorkoutServiceImpl(WorkoutRepositoryImpl workoutRepository) {
        this.workoutRepository = workoutRepository;
    }


    public List<Workout> getWorkoutsByCoachId(String coachId) {
        return this.workoutRepository.getWorkoutsByCoachId(coachId);
    }

    public void saveWorkout(Workout workout) {
     this.workoutRepository.saveWorkout(workout);
    }

    public List<Workout> getAllWorkouts() {
        return this.workoutRepository.getAllWorkouts();
    }

    public List<Workout> getWorkoutsByUserId(String userId) {
       return this.workoutRepository.getWorkoutsByUserId(userId);
    }

    public void updateWorkout(Workout workout) {
        this.workoutRepository.updateWorkout(workout);
    }

    public Workout getWorkoutById(String workoutId) {
       return this.workoutRepository.getWorkoutById(workoutId);
    }
}