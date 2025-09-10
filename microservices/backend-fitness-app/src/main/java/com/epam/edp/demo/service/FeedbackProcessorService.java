package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.GetUserFeedbacksResponseBody;
import com.epam.edp.demo.dto.PostFeedbackRequestBody;
import java.util.List;

public interface FeedbackProcessorService {
    String postFeedback(PostFeedbackRequestBody feedbackRequest);
    List<GetUserFeedbacksResponseBody> getUserFeedbacks(String userId);
}
