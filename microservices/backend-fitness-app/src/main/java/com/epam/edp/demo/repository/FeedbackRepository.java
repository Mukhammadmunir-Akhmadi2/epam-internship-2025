package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Feedback;

import java.util.List;

public interface FeedbackRepository {
    List<Feedback> getFeedbacksByCoachId(String coachId);
    void saveFeedback(Feedback feedback);
    List<Feedback> getAllFeedbacks();
}
