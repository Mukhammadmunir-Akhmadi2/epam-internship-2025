package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.BookedWorkoutResponseBody;
import com.epam.edp.demo.dto.WorkoutDetailsResponseBody;
import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.exceptions.WorkoutNotFoundException;
import com.epam.edp.demo.mapper.WorkoutMapper;
import com.epam.edp.demo.model.TimeSlot;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.service.WorkoutQueryService;
import com.epam.edp.demo.service.WorkoutStateUpdaterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class WorkoutQueryServiceImpl implements WorkoutQueryService {

    private final WorkoutServiceImpl workoutService;
    private final UserServiceImpl userService;
    private final WorkoutStateUpdaterService workoutStateUpdaterService;

    @Autowired
    public WorkoutQueryServiceImpl(WorkoutServiceImpl workoutService, UserServiceImpl userService, WorkoutStateUpdaterService workoutStateUpdaterService) {
        this.workoutService = workoutService;
        this.userService = userService;
        this.workoutStateUpdaterService = workoutStateUpdaterService;
    }

    @Override
    public List<WorkoutDetailsResponseBody> getAvailableWorkouts(String activityType, String date, String time, String coachId) {
        LocalDateTime currentTime = LocalDateTime.now();
        workoutStateUpdaterService.updateWorkoutStates();

        List<WorkoutDetailsResponseBody> content = this.workoutService.getAllWorkouts()
                .stream()
                .filter((workout) -> {
                    try {
                        LocalDateTime workoutDateTime = LocalDateTime.parse(workout.getDateTime());
                        return currentTime.isBefore(workoutDateTime) && workout.getState().equals(WorkoutState.SCHEDULED);
                    } catch (DateTimeParseException e) {
                        return false;
                    }
                }).filter((workout) -> this.filterByQueryParams(workout, activityType, date, time, coachId))
                .map((workout) -> {
                    workout.setTimeSlots(this.filterAvailableTimeSlots(workout));
                    return this.mapToWorkoutResponse(workout);
                })
                .filter(Objects::nonNull)
                .toList();
        if (content.isEmpty()) {
            throw new WorkoutNotFoundException("no workout found");
        }
        return content;
    }

    private boolean filterByQueryParams(Workout workout, String activityType, String date, String time, String coachId) {
        return (activityType == null || workout.getActivity().name().equalsIgnoreCase(activityType))
                && (date == null || workout.getDateTime().startsWith(date))
                && (time == null || workout.getDateTime().contains("T" + time))
                && (coachId == null || workout.getCoachId().equals(coachId));
    }

    private List<TimeSlot> filterAvailableTimeSlots(Workout workout) {
        return workout.getTimeSlots().stream()
                .filter((timeSlot) -> timeSlot.getAvailableSpace() > 0)
                .toList();
    }

    private WorkoutDetailsResponseBody mapToWorkoutResponse(Workout workout) {
        Optional<UserProfile> coach = this.userService.getUserById(workout.getCoachId());
        return coach.isPresent() && coach.get().getRole() == Role.COACH ? WorkoutMapper.workoutToWorkoutDetailsRespond(workout, coach.get()) : null;
    }

    @Override
    public List<BookedWorkoutResponseBody> getBookedWorkouts(String userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Missing required parameter: userId");
        }
        workoutStateUpdaterService.updateWorkoutStates();
        UserProfile currentUser = this.userService.getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        List<BookedWorkoutResponseBody> content = null;
        if (currentUser.getRole().equals(Role.COACH)) {
            content = this.workoutService.getWorkoutsByCoachId(currentUser.getUserId())
                    .stream().map((workout) ->
                            WorkoutMapper.workoutToBookedWorkoutResponse(workout, currentUser))
                    .toList();
        } else {
            content = this.workoutService.getWorkoutsByUserId(userId)
                    .stream().map((workout) ->
                            WorkoutMapper.workoutToBookedWorkoutResponse(workout, currentUser))
                    .toList();
        }
        return content;
    }
}