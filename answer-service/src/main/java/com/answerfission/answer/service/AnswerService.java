package com.answerfission.answer.service;

import com.answerfission.answer.client.QuestionClient;
import com.answerfission.answer.dto.AnswerRequest;
import com.answerfission.answer.dto.AnswerResponse;
import com.answerfission.answer.model.Answer;
import com.answerfission.answer.repo.AnswerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AnswerService {
    private final AnswerRepository answerRepository;
    private final QuestionClient questionClient;

    public AnswerService(AnswerRepository answerRepository, QuestionClient questionClient) {
        this.answerRepository = answerRepository;
        this.questionClient = questionClient;
    }

    public List<AnswerResponse> listByQuestion(Long questionId) {
        return answerRepository.findByQuestionIdOrderByCreatedAtAsc(questionId).stream()
                .map(this::toResponse)
                .toList();
    }

    public AnswerResponse get(Long id) {
        return answerRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public AnswerResponse create(Long authorId, AnswerRequest req) {
        if (!questionClient.exists(req.questionId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question does not exist");
        }
        Answer a = new Answer();
        a.setQuestionId(req.questionId());
        a.setAuthorId(authorId);
        a.setBody(req.body().trim());
        a = answerRepository.save(a);
        return toResponse(a);
    }

    @Transactional
    public AnswerResponse update(Long id, Long userId, String body) {
        Answer a = answerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!a.getAuthorId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        a.setBody(body.trim());
        a = answerRepository.save(a);
        return toResponse(a);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Answer a = answerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!a.getAuthorId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        answerRepository.delete(a);
    }

    private AnswerResponse toResponse(Answer a) {
        return new AnswerResponse(
                a.getId(), a.getQuestionId(), a.getAuthorId(), a.getBody(),
                a.getCreatedAt(), a.getUpdatedAt());
    }
}
