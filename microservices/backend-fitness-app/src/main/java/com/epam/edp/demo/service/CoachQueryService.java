package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.CoachesDetailedRespondBody;
import com.epam.edp.demo.dto.CoachesRespondBody;
import com.epam.edp.demo.dto.FeedbackPageResponseBody;
import com.epam.edp.demo.dto.WorkoutTimeSlotsBody;

import java.util.List;

public interface CoachQueryService {
    List<CoachesRespondBody> getAllCoaches();
    CoachesDetailedRespondBody getCoachById(String coachId);
    List<WorkoutTimeSlotsBody> getAvailableSlots(String coachId, String date);
    FeedbackPageResponseBody getCoachFeedbacks(String coachId, Integer page, Integer size, String sort);
}