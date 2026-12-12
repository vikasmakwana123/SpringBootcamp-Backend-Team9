package com.vikasmakwana.studentplacementportal.auth.controller;

import com.vikasmakwana.studentplacementportal.auth.dto.AuthResponse;
import com.vikasmakwana.studentplacementportal.auth.dto.LoginRequest;
import com.vikasmakwana.studentplacementportal.auth.dto.RegisterRequest;
import com.vikasmakwana.studentplacementportal.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.vikasmakwana.studentplacementportal.auth.service.JwtService;
import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.repository.UserAccountRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private UserAccountRepository userAccountRepository;

    public AuthController(AuthService authService, UserAccountRepository userAccountRepository) {
        this.authService = authService;
        this.userAccountRepository = userAccountRepository;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public AuthResponse me(@AuthenticationPrincipal JwtService.TokenIdentity identity) {
        UserAccount account = userAccountRepository.findById(identity.userId())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
        return new AuthResponse(account.getId(), account.getFullName(), account.getEmail(), account.getRole(),
                "Bearer", null, null);
    }
}
