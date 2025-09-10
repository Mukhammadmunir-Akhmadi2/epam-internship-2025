package com.epam.edp.demo;

import com.epam.edp.demo.dto.BookWorkoutRequestBody;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.exceptions.WorkoutNotFoundException;
import com.epam.edp.demo.model.TimeSlot;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.service.impl.UserServiceImpl;
import com.epam.edp.demo.service.impl.WorkoutBookingServiceImpl;
import com.epam.edp.demo.service.impl.WorkoutServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkoutBookingServiceImplTest {

    @InjectMocks
    private WorkoutBookingServiceImpl workoutBookingService;

    @Mock
    private WorkoutServiceImpl workoutService;

    @Mock
    private UserServiceImpl userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testBookWorkout_success() {
        UserProfile user = new UserProfile();
        user.setUserId("user1");
        user.setBookedWorkouts(new ArrayList<>());

        Workout workout = new Workout();
        workout.setWorkoutId("workout1");
        workout.setDateTime("2025-04-11T10:00");
        TimeSlot timeSlot = new TimeSlot();
        timeSlot.setTime("10:00");
        timeSlot.setAvailableSpace(2);

        workout.setTimeSlots(List.of(timeSlot));
        workout.setUsersId(new ArrayList<>());

        BookWorkoutRequestBody requestBody = new BookWorkoutRequestBody();
        requestBody.setClientId("user1");
        requestBody.setCoachId("coach1");
        requestBody.setDate("2025-04-11");
        requestBody.setTimeSlot("10:00");

        when(userService.getUserById("user1")).thenReturn(Optional.of(user));
        when(workoutService.getWorkoutsByCoachId("coach1")).thenReturn(List.of(workout));

        String response = workoutBookingService.bookWorkout(requestBody);

        assertEquals("Workout booked successfully", response);

        assertNotNull(user.getBookedWorkouts());
        assertEquals(1, user.getBookedWorkouts().size()); // The bookedWorkout should have been added
        assertEquals(WorkoutState.SCHEDULED, user.getBookedWorkouts().get(0).getWorkoutState());
        assertEquals("10:00", user.getBookedWorkouts().get(0).getTimeSlot());

        assertTrue(workout.getUsersId().contains("user1"));

        workout.getUsersId().add("user2");
        workout.getUsersId().add("user3");
        workout.getUsersId().add("user4");

        workout.setUserId("user1");

        assertEquals("user4", workout.getUsersId().get(3));

        verify(workoutService).updateWorkout(workout);
        verify(userService).updateUser(user);
    }


    @Test
    void testBookWorkout_userNotFound() {
        BookWorkoutRequestBody requestBody = new BookWorkoutRequestBody();
        requestBody.setClientId("user1");
        requestBody.setCoachId("coach1");
        requestBody.setDate("2025-04-11");
        requestBody.setTimeSlot("10:00");

        when(userService.getUserById("user1")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> workoutBookingService.bookWorkout(requestBody));
    }

    @Test
    void testBookWorkout_workoutNotFound() {
        UserProfile user = new UserProfile();
        user.setUserId("user1");

        BookWorkoutRequestBody requestBody = new BookWorkoutRequestBody();
        requestBody.setClientId("user1");
        requestBody.setCoachId("coach1");
        requestBody.setDate("2025-04-11");
        requestBody.setTimeSlot("10:00");

        when(userService.getUserById("user1")).thenReturn(Optional.of(user));
        when(workoutService.getWorkoutsByCoachId("coach1")).thenReturn(List.of()); // No matching workout

        assertThrows(WorkoutNotFoundException.class, () -> workoutBookingService.bookWorkout(requestBody));
    }

    @Test
    void testBookWorkout_timeSlotNotAvailable() {
        UserProfile user = new UserProfile();
        user.setUserId("user1");

        Workout workout = new Workout();
        workout.setWorkoutId("workout1");
        workout.setDateTime("2025-04-11T10:00");
        TimeSlot timeSlot = new TimeSlot();
        timeSlot.setTime("10:00");
        timeSlot.setAvailableSpace(0);

        workout.setTimeSlots(List.of(timeSlot));

        BookWorkoutRequestBody requestBody = new BookWorkoutRequestBody();
        requestBody.setClientId("user1");
        requestBody.setCoachId("coach1");
        requestBody.setDate("2025-04-11");
        requestBody.setTimeSlot("10:00");

        when(userService.getUserById("user1")).thenReturn(Optional.of(user));
        when(workoutService.getWorkoutsByCoachId("coach1")).thenReturn(List.of(workout));

        assertThrows(NullPointerException.class, () -> workoutBookingService.bookWorkout(requestBody));
    }
}