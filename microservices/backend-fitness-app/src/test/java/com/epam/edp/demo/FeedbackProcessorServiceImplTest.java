package com.epam.edp.demo;

import com.epam.edp.demo.dto.GetUserFeedbacksResponseBody;
import com.epam.edp.demo.dto.PostFeedbackRequestBody;
import com.epam.edp.demo.enums.FeedbackType;
import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.mapper.FeedbackMapper;
import com.epam.edp.demo.model.BookedWorkout;
import com.epam.edp.demo.model.Feedback;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.security.AuthenticatedUserProvider;
import com.epam.edp.demo.service.FeedbackProcessorService;
import com.epam.edp.demo.service.SqsAsyncQueueSender;
import com.epam.edp.demo.service.impl.FeedbackProcessorServiceImpl;
import com.epam.edp.demo.service.impl.FeedbackServiceImpl;
import com.epam.edp.demo.service.impl.UserServiceImpl;
import com.epam.edp.demo.service.impl.WorkoutServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FeedbackProcessorServiceImplTest {

    @Mock
    private UserServiceImpl userService;
    @Mock
    private FeedbackServiceImpl feedbackService;
    @Mock
    private WorkoutServiceImpl workoutService;
    @Mock
    private SqsAsyncQueueSender sqsAsyncQueueSender;
    @Mock
    private AuthenticatedUserProvider authProvider;

    @InjectMocks
    private FeedbackProcessorServiceImpl feedbackProcessorService;

    private UserProfile testUser;
    private Workout testWorkout;
    private Feedback testFeedback;
    private PostFeedbackRequestBody feedbackRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup test user and workout
        testUser = new UserProfile();
        testUser.setUserId("user1");
        testUser.setRole(Role.USER);

        testWorkout = new Workout();
        testWorkout.setWorkoutId("workout1");
        testWorkout.setState(WorkoutState.WAITING_FOR_FEEDBACK);

        testFeedback = new Feedback();
        testFeedback.setRating(5);
        testFeedback.setFeedbackType(FeedbackType.USER_FEEDBACK);

        feedbackRequest = new PostFeedbackRequestBody();
        feedbackRequest.setWorkoutId("workout1");
        feedbackRequest.setCoachId("coach1");
        feedbackRequest.setRating(5);
        feedbackRequest.setComment("Great workout!");
    }


    @Test
    void testPostFeedbackAsCoach() {
        when(authProvider.getAuthenticatedUser()).thenReturn(testUser);
        when(workoutService.getWorkoutById("workout1")).thenReturn(testWorkout);

        testUser.setRole(Role.COACH);

        String response = feedbackProcessorService.postFeedback(feedbackRequest);

        assertEquals("feedback posted successfully", response);

        verify(feedbackService, times(1)).saveFeedback(any(Feedback.class));
        verify(workoutService, times(1)).updateWorkout(any(Workout.class));
    }

    @Test
    void testPostFeedbackInvalidState() {
        when(authProvider.getAuthenticatedUser()).thenReturn(testUser);
        when(workoutService.getWorkoutById("workout1")).thenReturn(testWorkout);

        testWorkout.setState(WorkoutState.IN_PROGRESS);

        testUser.setRole(Role.COACH);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            feedbackProcessorService.postFeedback(feedbackRequest);
        });

        assertEquals("Feedback can only be posted if workout is in WAITING_FOR_FEEDBACK state.", exception.getMessage());
    }

    @Test
    void testPostFeedbackAsUser() {
        when(authProvider.getAuthenticatedUser()).thenReturn(testUser);
        when(workoutService.getWorkoutById("workout1")).thenReturn(testWorkout);

        testUser.setRole(Role.USER);
        testUser.setBookedWorkouts(Arrays.asList(new BookedWorkout("workout1", "10:00", WorkoutState.WAITING_FOR_FEEDBACK)));

        UserProfile mockCoach = new UserProfile();
        mockCoach.setUserId("coachId");
        mockCoach.setRating(4.5);
        when(userService.getUserById(anyString())).thenReturn(Optional.of(mockCoach));

        String response = feedbackProcessorService.postFeedback(feedbackRequest);

        assertEquals("feedback posted successfully", response);

        verify(feedbackService, times(1)).saveFeedback(any(Feedback.class));
    }


    @Test
    void testGetUserFeedbacks() {
        String userId = "user1";
        UserProfile mockUser = new UserProfile();
        mockUser.setUserId(userId);
        mockUser.setRole(Role.USER);

        when(userService.getUserById(userId)).thenReturn(Optional.of(mockUser));

        Feedback mockFeedback = new Feedback();
        mockFeedback.setFeedbackType(FeedbackType.COACH_FEEDBACK);
        mockFeedback.setRating(4);

        List<Feedback> feedbacks = Arrays.asList(mockFeedback);

        when(feedbackService.getAllFeedbacks()).thenReturn(feedbacks);

        List<GetUserFeedbacksResponseBody> result = feedbackProcessorService.getUserFeedbacks(userId);

        assertFalse(result.isEmpty(), "Expected feedback to be returned");
        assertEquals(1, result.size(), "Expected only one feedback");
    }

    @Test
    void testGetUserFeedbacksUserNotFound() {
        when(userService.getUserById("user1")).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
            feedbackProcessorService.getUserFeedbacks("user1");
        });

        assertEquals("user not found", exception.getMessage());
    }
}
