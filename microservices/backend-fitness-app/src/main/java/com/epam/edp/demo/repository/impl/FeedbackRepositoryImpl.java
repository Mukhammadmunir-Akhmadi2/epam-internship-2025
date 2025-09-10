package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.model.Feedback;
import com.epam.edp.demo.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import java.util.List;

@Repository
public class FeedbackRepositoryImpl implements FeedbackRepository {
    private final DynamoDbTable<Feedback> feedbackTable;
    @Autowired
    public FeedbackRepositoryImpl(DynamoDbTable<Feedback> feedbackTable) {
        this.feedbackTable = feedbackTable;
    }

    public List<Feedback> getFeedbacksByCoachId(String coachId) {
        return this.feedbackTable.scan().items()
                .stream()
                .filter((feedback) -> feedback.getCoachId().equals(coachId))
                .toList();
    }

    public void saveFeedback(Feedback feedback) {
        this.feedbackTable.putItem(feedback);
    }

    public List<Feedback> getAllFeedbacks() {
        return this.feedbackTable.scan().items().stream().toList();
    }

}