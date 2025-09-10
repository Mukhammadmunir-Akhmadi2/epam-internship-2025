package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.SqsReportBody;
import com.epam.edp.demo.model.Feedback;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.service.impl.UserServiceImpl;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.time.LocalDateTime;

@Service
public class SqsAsyncQueueSender {

    private final SqsClient sqs;
    private final UserServiceImpl userService;
    private final Gson gson = new Gson();


    @Value("${aws.sqs.queue-name}")
    private String queueName;

    @Autowired
    public SqsAsyncQueueSender(SqsClient sqs, UserServiceImpl userService) {
        this.sqs = sqs;
        this.userService = userService;
    }


    public void report(Feedback feedback, Workout workout) {
        UserProfile coach = userService.getUserById(workout.getCoachId()).get();

        SqsReportBody reportBody = SqsReportBody.builder()
                .coach(coach.getFirstName() + " " + coach.getLastName())
                .email(coach.getEmail())
                .workoutId(workout.getWorkoutId())
                .workoutType(workout.getActivity())
                .workoutDate(LocalDateTime.parse(workout.getDateTime()).toLocalDate().toString())
                .workoutCount(workout.getTimeSlots().size())
                .workoutCapacity(workout.getCapacity() * workout.getTimeSlots().size())
                .attendanceCount(workout.getUsersId() != null ? workout.getUsersId().size() : 0)
                .location(workout.getLocation())
                .feedbackRating(feedback == null ? null : feedback.getRating()).build();

        SendMessageRequest send_msg_request = SendMessageRequest.builder()
                .queueUrl(sqs.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl())
                .messageBody(gson.toJson(reportBody))
                .delaySeconds(5)
                .build();
        sqs.sendMessage(send_msg_request);
    }
}
