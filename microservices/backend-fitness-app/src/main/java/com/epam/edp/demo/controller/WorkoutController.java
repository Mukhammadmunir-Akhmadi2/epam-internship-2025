package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.BookWorkoutRequestBody;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.exceptions.WorkoutNotFoundException;
import com.epam.edp.demo.service.WorkoutBookingService;
import com.epam.edp.demo.service.WorkoutCancellationService;
import com.epam.edp.demo.service.WorkoutQueryService;
import com.google.gson.JsonSyntaxException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.epam.edp.demo.utils.ValidationUtils.validate;

@RestController
@RequestMapping("/workouts")
public class WorkoutController {

    private final WorkoutQueryService workoutQueryService;
    private final WorkoutBookingService workoutBookingService;
    private final WorkoutCancellationService workoutCancellationService;

    @Autowired
    public WorkoutController(WorkoutQueryService workoutQueryService, WorkoutBookingService workoutBookingService, WorkoutCancellationService workoutCancellationService) {
        this.workoutQueryService = workoutQueryService;
        this.workoutBookingService = workoutBookingService;
        this.workoutCancellationService = workoutCancellationService;
    }


    @GetMapping("/available")
    public ResponseEntity<?> getAvailableWorkouts(@RequestParam(required = false) String activity,
                                                              @RequestParam(required = false) String date,
                                                              @RequestParam(required = false) String time,
                                                              @RequestParam(required = false) String coachId) {
        return ResponseEntity.ok(workoutQueryService.getAvailableWorkouts(activity, date, time, coachId));
    }

    @PostMapping
    public ResponseEntity<?> bookWorkout(@Valid @RequestBody BookWorkoutRequestBody requestBody, BindingResult result) {
        ResponseEntity<?> errors = validate(result);
        if (errors != null) {
            return ResponseEntity.status(400).body(errors);
        }
        try {
            return ResponseEntity.ok(workoutBookingService.bookWorkout(requestBody));
        } catch (NullPointerException | JsonSyntaxException e) {
            return ResponseEntity.status(400).body(Map.of("message" , e.getMessage()));
        }
    }

    @GetMapping("/booked")
    public ResponseEntity<?> getBookedWorkouts(@RequestParam String userId) {
        try {
            return ResponseEntity.ok(workoutQueryService.getBookedWorkouts(userId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("message" , e.getMessage()));
        }
    }

    @DeleteMapping("/{workoutId}")
    public ResponseEntity<?> cancelWorkout(@PathVariable String workoutId) {
        try {
            String result = workoutCancellationService.cancelWorkout(workoutId);
            return ResponseEntity.status(200).body(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("message" , e.getMessage()));
        }
    }
}