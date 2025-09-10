package com.epam.edp.demo.repository.impl;


import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.repository.WorkoutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;

import java.util.List;

@Repository
public class WorkoutRepositoryImpl implements WorkoutRepository {

    private final DynamoDbTable<Workout> workoutTable;

    @Autowired
    public WorkoutRepositoryImpl(DynamoDbTable<Workout> workoutTable) {
        this.workoutTable = workoutTable;
    }

    public List<Workout> getWorkoutsByCoachId(String coachId) {
        return this.workoutTable.scan().items()
                .stream()
                .filter((workout) -> workout.getCoachId().equals(coachId))
                .toList();
    }

    public void saveWorkout(Workout workout) {
        this.workoutTable.putItem(workout);
    }

    public List<Workout> getAllWorkouts() {
        return this.workoutTable.scan().items().stream().toList();
    }

    public List<Workout> getWorkoutsByUserId(String userId) {
        return this.workoutTable.scan().items()
                .stream()
                .filter((workout) -> workout.getUsersId() != null
                        && workout.getUsersId().contains(userId))
                .toList();
    }

    public void updateWorkout(Workout workout) {
        this.workoutTable.updateItem(workout);
    }

    public Workout getWorkoutById(String workoutId) {
        Key key = Key.builder().partitionValue(workoutId).build();
        return this.workoutTable.getItem(key);
    }
}