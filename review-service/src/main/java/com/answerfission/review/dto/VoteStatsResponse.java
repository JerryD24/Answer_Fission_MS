package com.answerfission.review.dto;

import com.answerfission.review.model.TargetType;

public record VoteStatsResponse(
        TargetType targetType,
        Long targetId,
        long upvotes,
        long downvotes,
        Integer myVote
) {}
