package com.epam.edp.demo;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.epam.edp.demo.dto.*;
import com.epam.edp.demo.enums.FeedbackType;
import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.model.*;
import com.epam.edp.demo.service.impl.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;

class CoachQueryServiceImplTest {

    @Mock
    private UserServiceImpl userService;

    @Mock
    private WorkoutServiceImpl workoutService;

    @Mock
    private FeedbackServiceImpl feedbackService;

    @InjectMocks
    private CoachQueryServiceImpl coachQueryService;

    private UserProfile coach;
    private Workout workout;
    private Feedback feedback;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        coach = new UserProfile();
        coach.setUserId("coach1");
        coach.setRole(Role.COACH);
        coach.setEmail("coach@example.com");

        workout = new Workout();
        workout.setWorkoutId("workout1");
        workout.setDateTime("2025-04-11T10:00:00");
        workout.setCoachId("coach1");

        feedback = new Feedback();
        feedback.setUserId("user1");
        feedback.setCoachId("coach1");
        feedback.setFeedbackType(FeedbackType.USER_FEEDBACK);
        feedback.setRating(5);
        feedback.setCreatedDate("2025-04-11T10:00:00");

        when(userService.getUserById("coach1")).thenReturn(Optional.of(coach));
        when(workoutService.getWorkoutsByCoachId("coach1")).thenReturn(List.of(workout));
        when(feedbackService.getFeedbacksByCoachId("coach1")).thenReturn(List.of(feedback));
    }

    @Test
    void testGetAllCoaches_NoCoachesFound() {
        when(userService.getAllCoaches()).thenReturn(Collections.emptyList());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
            coachQueryService.getAllCoaches();
        });

        assertEquals("no content", exception.getMessage());
    }

    @Test
    void testGetCoachById_Success() {
        // Existing mocks should work fine for this test
        CoachesDetailedRespondBody response = coachQueryService.getCoachById("coach1");

        assertNotNull(response);
        assertEquals("coach1", response.getCoachId());
        assertEquals(1, response.getWorkoutDates().size());
        assertTrue(response.getWorkoutDates().contains("2025-04-11T10:00:00"));
    }

    @Test
    void testGetCoachById_CoachNotFound() {
        when(userService.getUserById("coach2")).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
            coachQueryService.getCoachById("coach2");
        });

        assertEquals("coach not found", exception.getMessage());
    }


    @Test
    void testGetAvailableSlots_NoSlotsFound() {
        when(workoutService.getWorkoutsByCoachId("coach1")).thenReturn(Collections.emptyList());

        List<WorkoutTimeSlotsBody> response = coachQueryService.getAvailableSlots("coach1", "2025-04-11");

        assertTrue(response.isEmpty());
    }

    @Test
    void testGetCoachFeedbacks_Success() {
        when(userService.getUserById("user1")).thenReturn(Optional.of(coach));

        FeedbackPageResponseBody response = coachQueryService.getCoachFeedbacks("coach1", 1, 3, "rating,desc");

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals(5, response.getContent().get(0).getRating());
    }

    @Test
    void testGetCoachFeedbacks_NoFeedbacks() {
        when(feedbackService.getFeedbacksByCoachId("coach1")).thenReturn(Collections.emptyList());

        FeedbackPageResponseBody response = coachQueryService.getCoachFeedbacks("coach1", 1, 3, "rating,desc");

        assertNotNull(response);
        assertTrue(response.getContent().isEmpty());
    }

    @Test
    void testGetCoachFeedbacks_InvalidCoach() {
        when(userService.getUserById("coach2")).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
            coachQueryService.getCoachFeedbacks("coach2", 1, 3, "rating,desc");
        });

        assertEquals("Coach not found", exception.getMessage());
    }

    @Test
    void testGetCoachFeedbacks_InvalidSortParam() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            coachQueryService.getCoachFeedbacks("coach1", 1, 3, "invalid,asc");
        });

        assertEquals("Unexpected sort value: invalid,asc", exception.getMessage());
    }

}