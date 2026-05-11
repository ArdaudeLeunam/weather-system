package com.weather.controller;

import com.weather.dto.AuthDTOs.*;
import com.weather.dto.WeatherDTOs.ApiResponse;
import com.weather.model.User;
import com.weather.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** POST /api/auth/register */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(201)
                .body(ApiResponse.ok(response, "Registo efectuado com sucesso"));
    }

    /** POST /api/auth/login */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Login efectuado com sucesso"));
    }

    /** GET /api/auth/me */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> me(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(AuthService.toUserDTO(user)));
    }

    /** POST /api/auth/forgot-password */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        String token = authService.forgotPassword(request.getEmail());
        // Em produção: enviar por email — devolvemos aqui para testes
        return ResponseEntity.ok(ApiResponse.ok(token, "Email de recuperação enviado"));
    }

    /** POST /api/auth/reset-password */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.ok(null, "Senha alterada com sucesso"));
    }

    /** PUT /api/auth/preferences */
    @PutMapping("/preferences")
    public ResponseEntity<ApiResponse<UserDTO>> updatePreferences(
            @AuthenticationPrincipal User user,
            @RequestBody PreferencesRequest request) {
        UserDTO updated = authService.updatePreferences(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.ok(updated, "Preferências actualizadas"));
    }
}