package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.*;
import com.epam.edp.demo.enums.FeedbackType;
import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.enums.WorkoutState;
import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.mapper.FeedbackMapper;
import com.epam.edp.demo.mapper.UserMapper;
import com.epam.edp.demo.model.TimeSlot;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.model.Workout;
import com.epam.edp.demo.service.CoachQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CoachQueryServiceImpl implements CoachQueryService {
    private final UserServiceImpl userService;
    private final WorkoutServiceImpl workoutService;
    private final FeedbackServiceImpl feedbackService;

    @Autowired
    public CoachQueryServiceImpl(UserServiceImpl userService, WorkoutServiceImpl workoutService, FeedbackServiceImpl feedbackService) {
        this.userService = userService;
        this.workoutService = workoutService;
        this.feedbackService = feedbackService;
    }

    public List<CoachesRespondBody> getAllCoaches() {
        List<CoachesRespondBody> content = this.userService.getAllCoaches()
                .stream()
                .map(UserMapper::userProfileToCoachesRespond)
                .toList();
        if (content.isEmpty()) {
            throw new UserNotFoundException("no content");
        }
        return content;
    }

    public CoachesDetailedRespondBody getCoachById(String coachId) {
        UserProfile coach = this.userService.getUserById(coachId)
                .orElseThrow(() -> new UserNotFoundException("coach not found"));

        if (!coach.getRole().equals(Role.COACH)) {
            throw new UserNotFoundException("coach not found");
        }

        List<String> coachWorkoutDates = this.workoutService.getWorkoutsByCoachId(coach.getUserId())
                .stream().map(Workout::getDateTime)
                .filter(Objects::nonNull)
                .toList();

        return UserMapper.userProfileToCoachesDetailedRespond(coach, coachWorkoutDates);
    }

    public List<WorkoutTimeSlotsBody> getAvailableSlots(String coachId, String date) {

        return this.workoutService.getWorkoutsByCoachId(coachId)
                .stream()
                .filter((workout) -> workout.getDateTime().startsWith(date)
                        && workout.getState().equals(WorkoutState.SCHEDULED))
                .map((workout) -> {
                    WorkoutTimeSlotsBody workoutTimeSlotsBody = new WorkoutTimeSlotsBody();
                    workoutTimeSlotsBody.setTimeSlots(workout.getTimeSlots().stream().map(TimeSlot::getTime).toList());
                    workoutTimeSlotsBody.setDuration(workout.getDuration());
                    workoutTimeSlotsBody.setType(workout.getActivity());
                    return workoutTimeSlotsBody;
                })
                .toList();
    }

    public FeedbackPageResponseBody getCoachFeedbacks(String coachId, Integer inPage, Integer inSize, String inSort) {

            int page = this.parseQueryParam(inPage, 1);
            int size = this.parseQueryParam(inSize,  3);
            String sort = inSort != null ? inSort : "date,asc";

            Optional<UserProfile> coach = this.userService.getUserById(coachId);

            if (coach.isPresent() && coach.get().getRole().equals(Role.COACH)) {
                List<CoachFeedbackRespondBody> coachFeedbacks = this.fetchAndSortFeedbacks(coachId, sort);
                return this.paginateFeedbacks(coachFeedbacks, page, size);
            } else {
                throw new UserNotFoundException("Coach not found");
            }

    }

    private List<CoachFeedbackRespondBody> fetchAndSortFeedbacks(String coachId, String sort) {
        return this.feedbackService.getFeedbacksByCoachId(coachId)
                .stream()
                .filter((feedback) -> feedback.getFeedbackType() == FeedbackType.USER_FEEDBACK)
                .map((feedback) ->
                        FeedbackMapper.feedbackToCoachFeedback(feedback, this.userService.getUserById(feedback.getUserId()).get())
                )
                .sorted(this.getComparator(sort)).toList();
    }

    private FeedbackPageResponseBody paginateFeedbacks(List<CoachFeedbackRespondBody> feedbacks, int page, int size) {
        int totalFeedbacks = feedbacks.size();
        int totalPages = (int)Math.ceil((double)totalFeedbacks / (double)size);
        int start = Math.max(0, (page - 1) * size);
        int end = Math.min(start + size, totalFeedbacks);

        return new FeedbackPageResponseBody(feedbacks.subList(start, end), page, totalFeedbacks, totalPages);
    }

    private int parseQueryParam(Integer date, int defaultValue) {
        return date != null ? date : defaultValue;
    }

    private Comparator<CoachFeedbackRespondBody> getComparator(String sort) {
        return switch (sort) {
            case "date,asc" -> Comparator.comparing(CoachFeedbackRespondBody::getDate);
            case "date,desc" -> Comparator.comparing(CoachFeedbackRespondBody::getDate).reversed();
            case "rating,asc" -> Comparator.comparingDouble(CoachFeedbackRespondBody::getRating);
            case "rating,desc" ->  Comparator.comparingDouble(CoachFeedbackRespondBody::getRating).reversed();
            default -> throw new IllegalStateException("Unexpected sort value: " + sort);
        };
    }
}
