package com.itcodetech.ecom.api.controllers;

import com.itcodetech.ecom.auth.dto.AuthDtos.*;
import com.itcodetech.ecom.auth.repo.AppUserRepository;
import com.itcodetech.ecom.auth.service.AuthService;
import com.itcodetech.ecom.auth.service.EmailVerificationCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AppUserRepository users;
    private final AuthService auth;
    private final EmailVerificationCodeService verification;

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest req){
        return ResponseEntity.ok(auth.register(req));
    }

    /** Valida o código de 6 dígitos */
    @PostMapping("/verify-code")
    public ResponseEntity<?> verify(@RequestBody VerifyCodeRequest req){
        verification.verify(req.email().toLowerCase(), req.code().trim());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req){
        return ResponseEntity.ok(auth.login(req));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody TokenResponse current){
        // Simplificado: em produção, valide o refresh token e gere novo access token
        return ResponseEntity.ok(new TokenResponse(current.accessToken(), current.refreshToken(), current.name(), current.email()));
    }
}
