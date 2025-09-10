package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.model.Feedback;
import com.epam.edp.demo.repository.impl.FeedbackRepositoryImpl;
import com.epam.edp.demo.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepositoryImpl feedbackRepository;

    public List<Feedback> getFeedbacksByCoachId(String coachId) {
        return feedbackRepository.getFeedbacksByCoachId(coachId);
    }

    public void saveFeedback(Feedback feedback) {
        this.feedbackRepository.saveFeedback(feedback);
    }

    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.getAllFeedbacks();
    }
}