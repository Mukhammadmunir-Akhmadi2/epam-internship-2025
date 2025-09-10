package com.epam.edp.demo.controller;

import com.epam.edp.demo.exceptions.UserNotFoundException;
import com.epam.edp.demo.exceptions.WorkoutNotFoundException;
import com.epam.edp.demo.service.impl.CoachQueryServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/coaches")
public class CoachController {

    @Autowired
    private CoachQueryServiceImpl coachService;

    @GetMapping
    public ResponseEntity<?> getAllCoaches() {
        try {
            return ResponseEntity.ok(coachService.getAllCoaches());
        }catch (WorkoutNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("message" , e.getMessage()));
        }
    }

    @GetMapping("/{coachId}")
    public ResponseEntity<?> getCoachById(@PathVariable String coachId) {
        return ResponseEntity.ok(coachService.getCoachById(coachId));
    }

    @GetMapping("/{coachId}/available-slots/{date}")
    public ResponseEntity<?> getAvailableSlots(@PathVariable String coachId, @PathVariable String date) {
        try {
            return ResponseEntity.ok(coachService.getAvailableSlots(coachId, date));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("message" , e.getMessage()));
        }
    }

    @GetMapping("/{coachId}/feedbacks")
    public ResponseEntity<?> getCoachFeedbacks(@PathVariable String coachId,
                                               @RequestParam(required = false) Integer page,
                                               @RequestParam(required = false) Integer size,
                                               @RequestParam(required = false) String sort) {
        try {
            return ResponseEntity.status(200).body(coachService.getCoachFeedbacks(coachId, page, size, sort));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("message" , e.getMessage()));
        }
    }
}