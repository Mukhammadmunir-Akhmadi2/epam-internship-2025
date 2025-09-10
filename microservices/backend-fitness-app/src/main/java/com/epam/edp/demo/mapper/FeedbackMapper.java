package com.epam.edp.demo.mapper;


import com.epam.edp.demo.dto.CoachFeedbackRespondBody;
import com.epam.edp.demo.dto.GetUserFeedbacksResponseBody;
import com.epam.edp.demo.dto.PostFeedbackRequestBody;
import com.epam.edp.demo.enums.FeedbackType;
import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.model.Feedback;
import com.epam.edp.demo.model.UserProfile;

import java.time.LocalDate;
import java.util.UUID;

public class FeedbackMapper {
    public FeedbackMapper() {
    }

    public static CoachFeedbackRespondBody feedbackToCoachFeedback(Feedback feedback, UserProfile userProfile) {
        CoachFeedbackRespondBody respondBody = new CoachFeedbackRespondBody();
        respondBody.setClientImageUrl(userProfile.getImageUrl());
        respondBody.setClientName(userProfile.getFirstName());
        respondBody.setDate(DateMapper.toLocalDate(feedback.getCreatedDate()));
        respondBody.setId(feedback.getUserId());
        respondBody.setMessage(feedback.getComment());
        respondBody.setRating(feedback.getRating());
        return respondBody;
    }

    public static Feedback PostFeedbackRequestToFeedback(PostFeedbackRequestBody postFeedbackRequestBody, UserProfile currentUser) {
        Feedback feedback = new Feedback();
        feedback.setFeedbackId(UUID.randomUUID().toString());
        feedback.setWorkoutId(postFeedbackRequestBody.getWorkoutId());
        feedback.setUserId(postFeedbackRequestBody.getClientId());
        feedback.setCoachId(postFeedbackRequestBody.getCoachId());
        feedback.setComment(postFeedbackRequestBody.getComment());
        feedback.setCreatedDate(LocalDate.now().toString());

        feedback.setRating(currentUser.getRole().equals(Role.USER) ? postFeedbackRequestBody.getRating() : null);

        feedback.setFeedbackType(determineFeedbackType(currentUser));
        return feedback;
    }

    private static FeedbackType determineFeedbackType(UserProfile currentUser) {
        return currentUser.getRole().equals(Role.COACH) ? FeedbackType.COACH_FEEDBACK : FeedbackType.USER_FEEDBACK;
    }

    public static GetUserFeedbacksResponseBody FeedbackToGetUserFeedbackResponse(Feedback feedback, UserProfile currentUser) {
        GetUserFeedbacksResponseBody userFeedbacksResponseBody = new GetUserFeedbacksResponseBody();
        userFeedbacksResponseBody.setClientName(currentUser.getFirstName());
        userFeedbacksResponseBody.setClientImageUrl(currentUser.getImageUrl());
        userFeedbacksResponseBody.setComment(feedback.getComment());
        userFeedbacksResponseBody.setDate(feedback.getCreatedDate());

        if (feedback.getFeedbackType() == FeedbackType.USER_FEEDBACK) {
            userFeedbacksResponseBody.setRating(feedback.getRating());
            userFeedbacksResponseBody.setUserId(feedback.getUserId());
        } else {
            userFeedbacksResponseBody.setUserId(feedback.getCoachId());
        }

        return userFeedbacksResponseBody;
    }
}
