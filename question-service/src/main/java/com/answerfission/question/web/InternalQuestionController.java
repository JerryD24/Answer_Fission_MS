package com.answerfission.question.web;

import com.answerfission.question.service.QuestionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/questions")
public class InternalQuestionController {
    private final QuestionService questionService;

    public InternalQuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/{id}/exists")
    public boolean exists(@PathVariable Long id) {
        return questionService.exists(id);
    }
}
