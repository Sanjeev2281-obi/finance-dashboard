package com.example.dto;


import com.example.entity.User.Role;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class AuthDto {

    @Data
    public static class LoginRequest {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;

        private Role role = Role.VIEWER;
    }

    @Data
    public static class TokenResponse {
        private String token;
        private String username;
        private Role role;
        private Long userId;

        public TokenResponse(String token, String username, Role role, Long userId) {
            this.token    = token;
            this.username = username;
            this.role     = role;
            this.userId   = userId;
        }
    }
}