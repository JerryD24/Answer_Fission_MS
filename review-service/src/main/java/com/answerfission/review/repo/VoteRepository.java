package com.answerfission.review.repo;

import com.answerfission.review.model.TargetType;
import com.answerfission.review.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findByUserIdAndTargetTypeAndTargetId(Long userId, TargetType targetType, Long targetId);

    @Query("select count(v) from Vote v where v.targetType = :t and v.targetId = :tid and v.value = 1")
    long countUpvotes(@Param("t") TargetType t, @Param("tid") Long targetId);

    @Query("select count(v) from Vote v where v.targetType = :t and v.targetId = :tid and v.value = -1")
    long countDownvotes(@Param("t") TargetType t, @Param("tid") Long targetId);
}
