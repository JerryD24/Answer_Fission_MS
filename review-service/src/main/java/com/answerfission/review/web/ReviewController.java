package com.answerfission.review.web;

import com.answerfission.review.dto.ReportRequest;
import com.answerfission.review.dto.VoteRequest;
import com.answerfission.review.dto.VoteStatsResponse;
import com.answerfission.review.model.TargetType;
import com.answerfission.review.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/votes/{type}/{targetId}")
    public VoteStatsResponse stats(
            @PathVariable TargetType type,
            @PathVariable Long targetId,
            Authentication auth) {
        Long userId = (auth != null && auth.getPrincipal() instanceof Long l) ? l : null;
        return reviewService.getStats(type, targetId, userId);
    }

    @PostMapping("/votes")
    public VoteStatsResponse vote(Authentication auth, @Valid @RequestBody VoteRequest body) {
        Long userId = (Long) auth.getPrincipal();
        return reviewService.vote(userId, body);
    }

    @PostMapping("/reports")
    public void report(Authentication auth, @Valid @RequestBody ReportRequest body) {
        Long userId = (Long) auth.getPrincipal();
        reviewService.report(userId, body);
    }
}
