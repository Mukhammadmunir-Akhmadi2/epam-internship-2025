package com.epam.edp.demo.service;
import com.epam.edp.demo.model.Feedback;

import java.util.List;

public interface FeedbackService {
    List<Feedback> getFeedbacksByCoachId(String coachId);
    void saveFeedback(Feedback feedback);
    List<Feedback> getAllFeedbacks();
}
