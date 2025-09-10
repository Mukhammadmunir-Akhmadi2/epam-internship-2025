package com.epam.edp.demo.service;

import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.model.BookedWorkout;
import com.epam.edp.demo.model.TimeSlot;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.service.impl.UserServiceImpl;
import com.epam.edp.demo.service.impl.WorkoutServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WorkoutStateUpdaterService {
    private final WorkoutServiceImpl workoutService;
    private final UserServiceImpl userService;
    private final SqsAsyncQueueSender sqsAsyncQueueSender;

    @Autowired
    public WorkoutStateUpdaterService(UserServiceImpl userService, WorkoutServiceImpl workoutService, SqsAsyncQueueSender sqsAsyncQueueSender) {
        this.userService = userService;
        this.workoutService = workoutService;
        this.sqsAsyncQueueSender = sqsAsyncQueueSender;
    }

    public void updateWorkoutStates() {
        List<Workout> workouts = workoutService.getAllWorkouts()
                .stream()
                .filter(workout -> workout.getState() != WorkoutState.CANCELLED
                        && workout.getState() != WorkoutState.FINISHED)
                .toList();

        LocalDateTime now = LocalDateTime.now();

        for (Workout workout : workouts) {
            LocalDateTime workoutStart = LocalDateTime.parse(workout.getDateTime());
            LocalDateTime latestTimeSlot = getLatestTimeSlot(workoutStart, workout.getTimeSlots());

            WorkoutState newState = determineState(workoutStart, latestTimeSlot, now);
            if (!newState.equals(workout.getState())) {
                if (newState.equals(WorkoutState.WAITING_FOR_FEEDBACK)) {
                    sqsAsyncQueueSender.report(null, workout);
                }
                workout.setState(newState);
                workoutService.updateWorkout(workout);
                if (workout.getUsersId() != null) {
                    for (String userId : workout.getUsersId()) {
                        UserProfile user = userService.getUserById(userId).get();
                        for (BookedWorkout bookedWorkout : user.getBookedWorkouts()) {
                            if (bookedWorkout.getBookedWorkoutId().equals(workout.getWorkoutId())) {
                                bookedWorkout.setWorkoutState(newState);
                            }
                        }
                        userService.updateUser(user);
                    }
                }
            }
        }
    }

    private LocalDateTime getLatestTimeSlot(LocalDateTime workoutStart, List<TimeSlot> timeSlots) {
        LocalDateTime latestTime = workoutStart;
        for (TimeSlot slot : timeSlots) {
            LocalDateTime slotEndTime = parseTimeSlot(workoutStart, slot.getTime());
            if (slotEndTime.isAfter(latestTime)) {
                latestTime = slotEndTime;
            }
        }
        return latestTime;
    }

    private LocalDateTime parseTimeSlot(LocalDateTime workoutStart, String timeRange) {
        String[] times = timeRange.split("-");
        String endTime = times[1].trim();

        int hour = Integer.parseInt(endTime.split(":")[0]);
        boolean isPM = endTime.contains("PM");

        if (isPM && hour != 12) hour += 12;
        if (!isPM && hour == 12) hour = 0;

        return workoutStart.withHour(hour).withMinute(0).withSecond(0);
    }

    private WorkoutState determineState(LocalDateTime workoutStart, LocalDateTime latestTimeSlot, LocalDateTime now) {
        if (now.isAfter(workoutStart) && now.isBefore(latestTimeSlot)) {
            return WorkoutState.IN_PROGRESS;
        } else if (now.isAfter(latestTimeSlot)) {
            return WorkoutState.WAITING_FOR_FEEDBACK;
        }
        return WorkoutState.SCHEDULED;
    }
}
