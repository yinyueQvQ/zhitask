package cs.sbs.web.personalprojectweb2026.controller;

import cs.sbs.web.personalprojectweb2026.common.ApiResponse;
import cs.sbs.web.personalprojectweb2026.dto.auth.AuthRequest;
import cs.sbs.web.personalprojectweb2026.dto.auth.AuthResponse;
import cs.sbs.web.personalprojectweb2026.dto.auth.RegisterRequest;
import cs.sbs.web.personalprojectweb2026.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ApiResponse.ok(authService.login(request));
    }
}
