package com.epam.edp.demo;

import com.epam.edp.demo.dto.BookedWorkoutResponseBody;
import com.epam.edp.demo.dto.WorkoutDetailsResponseBody;
import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.exceptions.WorkoutNotFoundException;
import com.epam.edp.demo.model.BookedWorkout;
import com.epam.edp.demo.model.TimeSlot;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.service.WorkoutStateUpdaterService;
import com.epam.edp.demo.service.impl.UserServiceImpl;
import com.epam.edp.demo.service.impl.WorkoutQueryServiceImpl;
import com.epam.edp.demo.service.impl.WorkoutServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkoutQueryServiceImplTest {

    @InjectMocks
    private WorkoutQueryServiceImpl workoutQueryService;

    @Mock
    private WorkoutServiceImpl workoutService;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private WorkoutStateUpdaterService workoutStateUpdaterService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void testGetAvailableWorkouts_success() {
        Workout workout = new Workout();
        workout.setCoachId("coach1");
        workout.setState(WorkoutState.SCHEDULED);
        workout.setDateTime(LocalDateTime.now().plusDays(1).toString());
        workout.setTimeSlots(List.of(new TimeSlot("2025-04-11",5)));

        UserProfile coach = new UserProfile();
        coach.setUserId("coach1");
        coach.setRole(Role.COACH);

        when(workoutService.getAllWorkouts()).thenReturn(List.of(workout));
        when(userService.getUserById("coach1")).thenReturn(Optional.of(coach));

        List<WorkoutDetailsResponseBody> result = workoutQueryService.getAvailableWorkouts(null, null, null, null);

        assertFalse(result.isEmpty());
        verify(workoutStateUpdaterService).updateWorkoutStates();
    }

    @Test
    void testGetAvailableWorkouts_noMatch_throwsException() {
        when(workoutService.getAllWorkouts()).thenReturn(List.of());
        assertThrows(WorkoutNotFoundException.class,
                () -> workoutQueryService.getAvailableWorkouts(null, null, null, null));
    }

    @Test
    void testGetAvailableWorkouts_filtersInvalidDate() {
        Workout workout = new Workout();
        workout.setDateTime("invalid-date");
        when(workoutService.getAllWorkouts()).thenReturn(List.of(workout));
        assertThrows(WorkoutNotFoundException.class,
                () -> workoutQueryService.getAvailableWorkouts(null, null, null, null));
    }

    @Test
    void testGetBookedWorkouts_asCoach() {
        UserProfile coach = new UserProfile();
        coach.setUserId("coach1");
        coach.setRole(Role.COACH);

        Workout workout = new Workout();
        workout.setCoachId("coach1");

        when(userService.getUserById("coach1")).thenReturn(Optional.of(coach));
        when(workoutService.getWorkoutsByCoachId("coach1")).thenReturn(List.of(workout));

        List<BookedWorkoutResponseBody> result = workoutQueryService.getBookedWorkouts("coach1");
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetBookedWorkouts_asUser() {
        UserProfile user = new UserProfile();
        user.setUserId("user1");
        user.setRole(Role.USER);

        BookedWorkout workout = new BookedWorkout();
        workout.setBookedWorkoutId("coach1");
        workout.setWorkoutState(WorkoutState.SCHEDULED);
        workout.setTimeSlot("2025-04-11");

        user.setBookedWorkouts(List.of(workout));

        when(userService.getUserById("user1")).thenReturn(Optional.of(user));

        List<BookedWorkoutResponseBody> result = workoutQueryService.getBookedWorkouts("user1");

        assertNotNull(result);
        }

    @Test
    void testGetBookedWorkouts_userNotFound() {
        when(userService.getUserById("someId")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class,
                () -> workoutQueryService.getBookedWorkouts("someId"));
    }

    @Test
    void testGetBookedWorkouts_nullUserId_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> workoutQueryService.getBookedWorkouts(null));
    }
}