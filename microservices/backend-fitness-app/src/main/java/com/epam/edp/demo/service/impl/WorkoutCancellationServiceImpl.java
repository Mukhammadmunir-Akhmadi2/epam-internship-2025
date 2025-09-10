package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.WorkoutNotFoundException;
import com.epam.edp.demo.model.BookedWorkout;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.security.AuthenticatedUserProvider;
import com.epam.edp.demo.service.WorkoutCancellationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WorkoutCancellationServiceImpl implements WorkoutCancellationService {

    private final WorkoutServiceImpl workoutService;
    private final UserServiceImpl userService;
    private final AuthenticatedUserProvider authProvider;

    @Autowired
    public WorkoutCancellationServiceImpl(WorkoutServiceImpl workoutService, UserServiceImpl userService, AuthenticatedUserProvider authProvider1) {
        this.workoutService = workoutService;
        this.userService = userService;
        this.authProvider = authProvider1;
    }

    @Override
    public String cancelWorkout(String workoutId) {
        String responseMessage = null;

        UserProfile currentUser = authProvider.getAuthenticatedUser();

        Workout workout = Optional.ofNullable(this.workoutService.getWorkoutById(workoutId))
                .orElseThrow(() -> new WorkoutNotFoundException("Workout not found"));
        if (currentUser.getRole().equals(Role.COACH)) {
            this.cancelWorkoutForAllUsers(workout);
            responseMessage = "Workout cancelled for all users by coach";
        } else {
            this.cancelWorkoutForUser(workout, currentUser);
            responseMessage = "Workout cancelled successfully";
        }
        return responseMessage;
    }

    private void cancelWorkoutForAllUsers(Workout workout) {
        workout.setState(WorkoutState.CANCELLED);

        for (String userBookedId : workout.getUsersId()) {
            UserProfile user = this.userService.getUserById(userBookedId).get();

            for (BookedWorkout bookedWorkout : user.getBookedWorkouts()) {
                if (bookedWorkout.getBookedWorkoutId().equals(workout.getWorkoutId())) {
                    bookedWorkout.setWorkoutState(WorkoutState.CANCELLED);
                }
            }

            this.userService.updateUser(user);
        }

        this.workoutService.updateWorkout(workout);
    }

    private void cancelWorkoutForUser(Workout workout, UserProfile currentUser) {
        if (!workout.getUsersId().contains(currentUser.getUserId())) {
            throw new IllegalArgumentException("User has not booked this workout");
        } else {
            currentUser.getBookedWorkouts()
                    .stream()
                    .filter((bookedWorkout) ->
                            bookedWorkout.getBookedWorkoutId().equals(workout.getWorkoutId()))
                    .forEach((bookedWorkout) -> bookedWorkout.setWorkoutState(WorkoutState.CANCELLED)
                    );

            this.userService.updateUser(currentUser);
        }
    }
}