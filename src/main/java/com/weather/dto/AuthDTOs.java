package com.weather.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

public class AuthDTOs {

    @Getter @Setter
    public static class RegisterRequest {
        @NotBlank(message = "Nome obrigatório")
        private String name;
        @Email(message = "Email inválido")
        @NotBlank(message = "Email obrigatório")
        private String email;
        @NotBlank @Size(min = 6, message = "Senha mínimo 6 caracteres")
        private String password;
    }

    @Getter @Setter
    public static class LoginRequest {
        @NotBlank private String email;
        @NotBlank private String password;
    }

    @Getter @Setter
    public static class ForgotPasswordRequest {
        @Email @NotBlank private String email;
    }

    @Getter @Setter
    public static class ResetPasswordRequest {
        @NotBlank private String token;
        @NotBlank @Size(min = 6) private String password;
    }

    @Getter @Setter
    public static class PreferencesRequest {
        private String language;
        private String theme;
    }

    @Getter
    @Builder
    public static class AuthResponse {
        private String token;
        private UserDTO user;
    }

    @Getter
    @Builder
    public static class UserDTO {
        private Long id;
        private String name;
        private String email;
        private String role;
        private String language;
        private String theme;
        private LocalDateTime createdAt;
    }
}