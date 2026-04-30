package com.answerfission.question.service;

import com.answerfission.question.dto.QuestionRequest;
import com.answerfission.question.dto.QuestionResponse;
import com.answerfission.question.model.Question;
import com.answerfission.question.repo.QuestionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Page<QuestionResponse> list(Pageable pageable) {
        return questionRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    public QuestionResponse get(Long id) {
        return questionRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public QuestionResponse create(Long authorId, QuestionRequest req) {
        Question q = new Question();
        q.setTitle(req.title().trim());
        q.setBody(req.body().trim());
        q.setAuthorId(authorId);
        q.setTags(req.tags() != null ? req.tags().trim() : null);
        q = questionRepository.save(q);
        return toResponse(q);
    }

    @Transactional
    public QuestionResponse update(Long id, Long userId, QuestionRequest req) {
        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!q.getAuthorId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        q.setTitle(req.title().trim());
        q.setBody(req.body().trim());
        q.setTags(req.tags() != null ? req.tags().trim() : null);
        q = questionRepository.save(q);
        return toResponse(q);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!q.getAuthorId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        questionRepository.delete(q);
    }

    public boolean exists(Long id) {
        return questionRepository.existsById(id);
    }

    private QuestionResponse toResponse(Question q) {
        return new QuestionResponse(
                q.getId(), q.getTitle(), q.getBody(), q.getAuthorId(), q.getTags(),
                q.getCreatedAt(), q.getUpdatedAt());
    }
}
