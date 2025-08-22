package com.itcodetech.ecom.auth.service;

import com.itcodetech.ecom.auth.domain.AppUser;
import com.itcodetech.ecom.auth.domain.EmailVerificationCode;
import com.itcodetech.ecom.auth.repo.AppUserRepository;
import com.itcodetech.ecom.auth.repo.EmailVerificationCodeRepository;
import com.itcodetech.ecom.auth.spi.VerificationMailSender;
import com.itcodetech.ecom.common.events.EmailVerificationRequested;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationCodeService {

    private final EmailVerificationCodeRepository codes;
    private final AppUserRepository users;
    private final ApplicationEventPublisher events;

    private static final SecureRandom RAND = new SecureRandom();

    // TTL do código (ex.: 15 min)
    @Value("${app.emailVerification.ttl-minutes:15}")
    private int ttlMinutes;

    @Value("${app.emailVerification.maxAttempts:5}")
    private int maxAttempts;

    @Transactional
    public void sendCodeToUser(UUID userId) {
        AppUser u = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        codes.deleteByUserId(userId);

        String code = String.format("%06d", RAND.nextInt(1_000_000));
        EmailVerificationCode evc = EmailVerificationCode.builder()
                .userId(userId)
                .code(code)
                .expiresAt(Instant.now().plus(Duration.ofMinutes(ttlMinutes)))
                .maxAttempts(maxAttempts)
                .attempts(0)
                .build();

        codes.save(evc);

        try {
            events.publishEvent(new EmailVerificationRequested(
                    u.getEmail(), u.getName(), evc.getCode(), ttlMinutes
            ));
        } catch (Exception e) {
            log.warn("[email-verify] falha ao enviar código para {}: {}", u.getEmail(), e.getMessage());
        }
    }

    @Transactional
    public void verify(String email, String code) {
        AppUser user = users.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        EmailVerificationCode evc = codes.findTopByUserIdOrderByCreatedAtDesc(user.getId())
                .orElseThrow(() -> new IllegalStateException("Solicite um novo código"));

        if (evc.used()) throw new IllegalStateException("Código já utilizado");
        if (evc.expired()) throw new IllegalStateException("Código expirado");
        if (evc.getAttempts() >= evc.getMaxAttempts()) throw new IllegalStateException("Tentativas esgotadas");

        evc.setAttempts(evc.getAttempts() + 1);

        if (!evc.getCode().equals(code)) {
            codes.save(evc);
            throw new IllegalArgumentException("Código inválido");
        }

        evc.setUsedAt(Instant.now());
        codes.save(evc);

        user.setEmailVerifiedAt(Instant.now());
        users.save(user);
    }
}
