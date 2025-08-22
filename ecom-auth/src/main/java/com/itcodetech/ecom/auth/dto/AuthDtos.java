package com.itcodetech.ecom.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank String name,
            @Email String email,
            @NotBlank String password
    ) {}

    public record LoginRequest(
            @Email String email,
            @NotBlank String password
    ) {}

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            String name,
            String email
    ) {}

    public record SendCodeRequest(@Email String email) {}

    public record VerifyCodeRequest(@Email String email, @NotBlank String code) {}
}
