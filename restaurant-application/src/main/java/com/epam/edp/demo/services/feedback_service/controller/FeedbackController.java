package com.epam.edp.demo.services.feedback_service.controller;

import com.epam.edp.demo.dto.Feedback;
import com.epam.edp.demo.services.feedback_service.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {
    @Autowired
    private FeedbackService feedbackService;

    // POST /feedbacks
    @PostMapping
    public ResponseEntity<Object> createFeedback(@RequestBody Feedback request) {
        return feedbackService.createFeedBack(request);
    }

    // GET /feedbacks/{reservationId}
    @GetMapping("/{reservationId}")
    public ResponseEntity<Object> getFeedbackByReservationId(@PathVariable String reservationId) {
        return feedbackService.getFeedbackByReservationId(reservationId);
    }
}