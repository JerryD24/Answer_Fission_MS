package com.answerfission.main.web;

import com.answerfission.main.dto.AuthResponse;
import com.answerfission.main.dto.LoginRequest;
import com.answerfission.main.dto.RegisterRequest;
import com.answerfission.main.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest body) {
        return userService.register(body);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest body) {
        return userService.login(body);
    }
}
