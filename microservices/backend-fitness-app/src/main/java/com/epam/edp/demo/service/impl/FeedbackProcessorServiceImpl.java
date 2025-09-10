package com.epam.edp.demo.service.impl;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackProcessorServiceImpl implements FeedbackProcessorService {
    private final UserServiceImpl userService;
    private final FeedbackServiceImpl feedbackService;
    private final WorkoutServiceImpl workoutService;
    private final SqsAsyncQueueSender sqsAsyncQueueSender;
    private final AuthenticatedUserProvider authProvider;


    @Autowired
    public FeedbackProcessorServiceImpl(UserServiceImpl userService, FeedbackServiceImpl feedbackService, WorkoutServiceImpl workoutService, SqsAsyncQueueSender sqsAsyncQueueSender, AuthenticatedUserProvider authProvider) {
        this.userService = userService;
        this.feedbackService = feedbackService;
        this.workoutService = workoutService;
        this.sqsAsyncQueueSender = sqsAsyncQueueSender;
        this.authProvider = authProvider;
    }

    @Override
    public String postFeedback(PostFeedbackRequestBody feedbackRequest) {

        UserProfile currentUser = authProvider.getAuthenticatedUser();

        Workout workout = this.workoutService.getWorkoutById(feedbackRequest.getWorkoutId());
        Feedback newFeedback = FeedbackMapper.PostFeedbackRequestToFeedback(feedbackRequest, currentUser);
        if (currentUser.getRole() == Role.COACH) {
            if (workout.getState() != WorkoutState.WAITING_FOR_FEEDBACK) {
                throw new IllegalStateException("Feedback can only be posted if workout is in WAITING_FOR_FEEDBACK state.");
            }
            workout.setState(WorkoutState.FINISHED);
            this.workoutService.updateWorkout(workout);
            this.feedbackService.saveFeedback(newFeedback);
        } else {
            for(BookedWorkout bookedWorkout : currentUser.getBookedWorkouts()) {
                if (workout.getWorkoutId().equals(bookedWorkout.getBookedWorkoutId())) {
                    if (bookedWorkout.getWorkoutState() != WorkoutState.WAITING_FOR_FEEDBACK) {
                        throw new IllegalStateException("Feedback can only be posted if workout is in WAITING_FOR_FEEDBACK state.");
                    }
                    bookedWorkout.setWorkoutState(WorkoutState.FINISHED);
                }
            }
            this.userService.updateUser(currentUser);
            this.feedbackService.saveFeedback(newFeedback);
            this.updateCoachRating(feedbackRequest.getCoachId());
            sqsAsyncQueueSender.report(newFeedback, workout);
        }
        return "feedback posted successfully";
    }

    private void updateCoachRating(String coachId) {
        UserProfile coach = this.userService.getUserById(coachId).get();
        List<Feedback> feedbacks = this.feedbackService.getFeedbacksByCoachId(coach.getUserId())
                .stream()
                .filter((feedback) -> feedback.getFeedbackType().equals(FeedbackType.USER_FEEDBACK))
                .toList();

        double averageRating = feedbacks
                .stream()
                .mapToDouble(Feedback::getRating)
                .average()
                .orElse(0.0F);

        String formattedRating = String.format("%.1f", averageRating);
        double finalRating = Double.parseDouble(formattedRating);
        coach.setRating(finalRating);

        this.userService.updateUser(coach);
    }

    @Override
    public List<GetUserFeedbacksResponseBody> getUserFeedbacks(String userId) {
        UserProfile currentUser =  this.userService.getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException("user not found"));

        FeedbackType feedbackType = currentUser.getRole() == Role.COACH
                ? FeedbackType.USER_FEEDBACK
                : FeedbackType.COACH_FEEDBACK;

        return this.feedbackService.getAllFeedbacks()
                .stream()
                .filter((feedback) -> feedback.getFeedbackType().equals(feedbackType))
                .map((feedback) -> FeedbackMapper.FeedbackToGetUserFeedbackResponse(feedback, currentUser))
                .toList();
    }
}
