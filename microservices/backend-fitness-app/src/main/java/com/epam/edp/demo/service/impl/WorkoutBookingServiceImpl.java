package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.BookWorkoutRequestBody;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.exceptions.WorkoutNotFoundException;
import com.epam.edp.demo.model.BookedWorkout;
import com.epam.edp.demo.model.TimeSlot;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.service.WorkoutBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WorkoutBookingServiceImpl implements WorkoutBookingService {

    private final WorkoutServiceImpl workoutService;
    private final UserServiceImpl userService;

    @Autowired
    public WorkoutBookingServiceImpl(WorkoutServiceImpl workoutService, UserServiceImpl userService) {
        this.workoutService = workoutService;
        this.userService = userService;
    }

    @Override
    public String bookWorkout(BookWorkoutRequestBody requestBody) {
        UserProfile client = this.userService.getUserById(requestBody.getClientId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        Workout workout = this.findMatchingWorkout(requestBody)
                .orElseThrow(() -> new WorkoutNotFoundException("No workout found for the given coachId and date"));
        TimeSlot timeSlot = this.findAvailableTimeSlot(workout, requestBody.getTimeSlot())
                .orElseThrow(() -> new NullPointerException("Time slot not available"));
        this.bookWorkout(client, workout, timeSlot);
        return "Workout booked successfully";
    }

    private Optional<Workout> findMatchingWorkout(BookWorkoutRequestBody request) {
        return this.workoutService.getWorkoutsByCoachId(request.getCoachId())
                .stream()
                .filter((workout) -> workout.getDateTime().startsWith(request.getDate()))
                .findFirst();
    }

    private Optional<TimeSlot> findAvailableTimeSlot(Workout workout, String requestedTime) {
        return workout.getTimeSlots()
                .stream()
                .filter((slot) -> slot.getTime().startsWith(requestedTime) && slot.getAvailableSpace() > 0)
                .findFirst();
    }

    private void bookWorkout(UserProfile client, Workout workout, TimeSlot timeSlot) {
        BookedWorkout bookedWorkout = new BookedWorkout();
        bookedWorkout.setBookedWorkoutId(workout.getWorkoutId());
        bookedWorkout.setTimeSlot(timeSlot.getTime());
        bookedWorkout.setWorkoutState(WorkoutState.SCHEDULED);

        client.setBookedWorkout(bookedWorkout);
        workout.setUserId(client.getUserId());

        timeSlot.setAvailableSpace(timeSlot.getAvailableSpace() - 1);

        this.workoutService.updateWorkout(workout);
        this.userService.updateUser(client);
    }
}