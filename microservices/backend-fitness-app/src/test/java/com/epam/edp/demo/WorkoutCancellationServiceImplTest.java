package com.epam.edp.demo;


import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.WorkoutNotFoundException;
import com.epam.edp.demo.model.BookedWorkout;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.security.AuthenticatedUserProvider;
import com.epam.edp.demo.service.impl.UserServiceImpl;
import com.epam.edp.demo.service.impl.WorkoutCancellationServiceImpl;
import com.epam.edp.demo.service.impl.WorkoutServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkoutCancellationServiceImplTest {

    @InjectMocks
    private WorkoutCancellationServiceImpl workoutCancellationService;

    @Mock
    private WorkoutServiceImpl workoutService;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private AuthenticatedUserProvider authProvider;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCancelWorkout_asCoach_success() {
        // Mocking user as coach
        UserProfile coach = new UserProfile();
        coach.setUserId("coach1");
        coach.setRole(Role.COACH);

        // Mocking workout data
        Workout workout = new Workout();
        workout.setWorkoutId("workout1");
        workout.setState(WorkoutState.SCHEDULED);
        workout.setUsersId(List.of("user1", "user2"));

        // Mocking BookedWorkout for users
        BookedWorkout bookedWorkout = new BookedWorkout();
        bookedWorkout.setBookedWorkoutId("workout1");
        bookedWorkout.setWorkoutState(WorkoutState.SCHEDULED);

        UserProfile user1 = new UserProfile();
        user1.setUserId("user1");
        user1.setBookedWorkouts(List.of(bookedWorkout));

        UserProfile user2 = new UserProfile();
        user2.setUserId("user2");
        user2.setBookedWorkouts(List.of(bookedWorkout));

        // Mock service responses
        when(authProvider.getAuthenticatedUser()).thenReturn(coach);
        when(workoutService.getWorkoutById("workout1")).thenReturn(workout);
        when(userService.getUserById("user1")).thenReturn(Optional.of(user1));
        when(userService.getUserById("user2")).thenReturn(Optional.of(user2));

        // Call the method under test
        String response = workoutCancellationService.cancelWorkout("workout1");

        // Assertions
        assertEquals("Workout cancelled for all users by coach", response);
        assertEquals(WorkoutState.CANCELLED, workout.getState());
        assertEquals(WorkoutState.CANCELLED, user1.getBookedWorkouts().get(0).getWorkoutState());
        assertEquals(WorkoutState.CANCELLED, user2.getBookedWorkouts().get(0).getWorkoutState());
        verify(workoutService).updateWorkout(workout);
        verify(userService).updateUser(user1);
        verify(userService).updateUser(user2);
    }

    @Test
    void testCancelWorkout_asUser_success() {
        UserProfile user = new UserProfile();
        user.setUserId("user1");
        user.setRole(Role.USER);

        Workout workout = new Workout();
        workout.setWorkoutId("workout1");
        workout.setState(WorkoutState.SCHEDULED);
        workout.setUsersId(List.of("user1"));

        BookedWorkout bookedWorkout = new BookedWorkout();
        bookedWorkout.setBookedWorkoutId("workout1");
        bookedWorkout.setWorkoutState(WorkoutState.SCHEDULED);

        user.setBookedWorkouts(List.of(bookedWorkout));

        when(authProvider.getAuthenticatedUser()).thenReturn(user);
        when(workoutService.getWorkoutById("workout1")).thenReturn(workout);
        when(userService.getUserById("user1")).thenReturn(Optional.of(user));

        String response = workoutCancellationService.cancelWorkout("workout1");

        assertEquals("Workout cancelled successfully", response);
        assertEquals(WorkoutState.CANCELLED, user.getBookedWorkouts().get(0).getWorkoutState());
        verify(userService).updateUser(user);
    }

    @Test
    void testCancelWorkout_workoutNotFound() {
        UserProfile coach = new UserProfile();
        coach.setUserId("coach1");
        coach.setRole(Role.COACH);

        when(authProvider.getAuthenticatedUser()).thenReturn(coach);
        when(workoutService.getWorkoutById("workout1")).thenReturn(null);

        assertThrows(WorkoutNotFoundException.class, () -> workoutCancellationService.cancelWorkout("workout1"));
    }

    @Test
    void testCancelWorkout_userHasNotBookedWorkout() {
        UserProfile user = new UserProfile();
        user.setUserId("user1");
        user.setRole(Role.USER);

        Workout workout = new Workout();
        workout.setWorkoutId("workout1");
        workout.setState(WorkoutState.SCHEDULED);
        workout.setUsersId(List.of("user2"));

        when(authProvider.getAuthenticatedUser()).thenReturn(user);
        when(workoutService.getWorkoutById("workout1")).thenReturn(workout);
        when(userService.getUserById("user1")).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class, () -> workoutCancellationService.cancelWorkout("workout1"));
    }
}