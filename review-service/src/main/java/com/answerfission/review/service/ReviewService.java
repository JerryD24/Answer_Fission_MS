package com.answerfission.review.service;

import com.answerfission.review.dto.ReportRequest;
import com.answerfission.review.dto.VoteRequest;
import com.answerfission.review.dto.VoteStatsResponse;
import com.answerfission.review.model.ContentReport;
import com.answerfission.review.model.TargetType;
import com.answerfission.review.model.Vote;
import com.answerfission.review.repo.ContentReportRepository;
import com.answerfission.review.repo.VoteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewService {
    private final VoteRepository voteRepository;
    private final ContentReportRepository reportRepository;

    public ReviewService(VoteRepository voteRepository, ContentReportRepository reportRepository) {
        this.voteRepository = voteRepository;
        this.reportRepository = reportRepository;
    }

    public VoteStatsResponse getStats(TargetType type, Long targetId, Long currentUserId) {
        long up = voteRepository.countUpvotes(type, targetId);
        long down = voteRepository.countDownvotes(type, targetId);
        Integer mine = null;
        if (currentUserId != null) {
            mine = voteRepository.findByUserIdAndTargetTypeAndTargetId(currentUserId, type, targetId)
                    .map(Vote::getValue)
                    .orElse(null);
        }
        return new VoteStatsResponse(type, targetId, up, down, mine);
    }

    @Transactional
    public VoteStatsResponse vote(Long userId, VoteRequest req) {
        if (req.value() != 1 && req.value() != -1 && req.value() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "value must be -1, 0, or 1");
        }
        var existing = voteRepository.findByUserIdAndTargetTypeAndTargetId(
                userId, req.targetType(), req.targetId());
        if (req.value() == 0) {
            existing.ifPresent(voteRepository::delete);
        } else {
            Vote v = existing.orElseGet(Vote::new);
            v.setUserId(userId);
            v.setTargetType(req.targetType());
            v.setTargetId(req.targetId());
            v.setValue(req.value());
            voteRepository.save(v);
        }
        return getStats(req.targetType(), req.targetId(), userId);
    }

    @Transactional
    public void report(Long reporterId, ReportRequest req) {
        ContentReport r = new ContentReport();
        r.setReporterId(reporterId);
        r.setTargetType(req.targetType());
        r.setTargetId(req.targetId());
        r.setReason(req.reason() != null ? req.reason().trim() : null);
        reportRepository.save(r);
    }
}
