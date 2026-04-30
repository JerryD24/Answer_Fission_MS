package com.answerfission.question.web;

import com.answerfission.question.dto.QuestionRequest;
import com.answerfission.question.dto.QuestionResponse;
import com.answerfission.question.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public Page<QuestionResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        return questionService.list(pageable);
    }

    @GetMapping("/{id}")
    public QuestionResponse get(@PathVariable Long id) {
        return questionService.get(id);
    }

    @PostMapping
    public QuestionResponse create(Authentication auth, @Valid @RequestBody QuestionRequest body) {
        Long userId = (Long) auth.getPrincipal();
        return questionService.create(userId, body);
    }

    @PutMapping("/{id}")
    public QuestionResponse update(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody QuestionRequest body) {
        Long userId = (Long) auth.getPrincipal();
        return questionService.update(id, userId, body);
    }

    @DeleteMapping("/{id}")
    public void delete(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        questionService.delete(id, userId);
    }
}
