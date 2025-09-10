package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.PostFeedbackRequestBody;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.service.FeedbackProcessorService;
import com.epam.edp.demo.utils.ValidationUtils;
import com.google.gson.JsonParseException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.epam.edp.demo.utils.ValidationUtils.validate;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    private final FeedbackProcessorService feedbackService;
    @Autowired
    public FeedbackController(FeedbackProcessorService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ResponseEntity<?> postFeedback(@Valid @RequestBody PostFeedbackRequestBody requestBody, BindingResult result) {
        ResponseEntity<?> errors = validate(result);
        if (errors != null) {
            return ResponseEntity.status(400).body(errors);
        }
        try {
            return ResponseEntity.ok(feedbackService.postFeedback(requestBody));
        } catch (JsonParseException | IllegalStateException e) {
            return ResponseEntity.status(400).body(Map.of("message" , e.getMessage()));
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserFeedbacks(@PathVariable String userId) {
        return ResponseEntity.ok(feedbackService.getUserFeedbacks(userId));
    }
}