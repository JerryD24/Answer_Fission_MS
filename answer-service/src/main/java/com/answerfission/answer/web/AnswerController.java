package com.answerfission.answer.web;

import com.answerfission.answer.dto.AnswerRequest;
import com.answerfission.answer.dto.AnswerResponse;
import com.answerfission.answer.service.AnswerService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {
    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @GetMapping("/question/{questionId}")
    public List<AnswerResponse> byQuestion(@PathVariable Long questionId) {
        return answerService.listByQuestion(questionId);
    }

    @GetMapping("/{id}")
    public AnswerResponse get(@PathVariable Long id) {
        return answerService.get(id);
    }

    @PostMapping
    public AnswerResponse create(Authentication auth, @Valid @RequestBody AnswerRequest body) {
        Long userId = (Long) auth.getPrincipal();
        return answerService.create(userId, body);
    }

    @PutMapping("/{id}")
    public AnswerResponse update(
            Authentication auth,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String text = body.get("body");
        if (text == null || text.isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "body required");
        }
        Long userId = (Long) auth.getPrincipal();
        return answerService.update(id, userId, text);
    }

    @DeleteMapping("/{id}")
    public void delete(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        answerService.delete(id, userId);
    }
}
