package com.answerfission.answer.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "question-service", path = "/internal/questions")
public interface QuestionClient {
    @GetMapping("/{id}/exists")
    boolean exists(@PathVariable("id") Long id);
}
