package org.example.internshiptrainingplacement.controller;

import org.example.internshiptrainingplacement.dto.AuthLoginRequest;
import org.example.internshiptrainingplacement.dto.AuthLoginResponse;
import org.example.internshiptrainingplacement.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/auth", "/api/auth"})
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthLoginResponse login(@Valid @RequestBody AuthLoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/github/callback")
    public ResponseEntity<AuthLoginResponse> githubCallback(@RequestParam String code) {
        AuthLoginResponse response = authService.loginWithGithub(code);
        return ResponseEntity.ok(response);
    }
}
