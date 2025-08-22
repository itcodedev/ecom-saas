package com.itcodetech.ecom.api.controllers;

import com.itcodetech.ecom.api.events.TenantOnboardedEvent;
import com.itcodetech.ecom.api.records.RegisterTenantRequest;
import com.itcodetech.ecom.api.records.RegisterTenantResponse;
import com.itcodetech.ecom.api.records.ResendWelcomeRequest;
import com.itcodetech.ecom.auth.domain.AppUser;
import com.itcodetech.ecom.auth.dto.AuthDtos;
import com.itcodetech.ecom.auth.dto.AuthDtos.RegisterRequest;
import com.itcodetech.ecom.auth.repo.AppUserRepository;
import com.itcodetech.ecom.auth.service.AuthService;
import com.itcodetech.ecom.auth.service.EmailVerificationCodeService;
import com.itcodetech.ecom.tenancy.domain.Plan;
import com.itcodetech.ecom.tenancy.domain.Subscription;
import com.itcodetech.ecom.tenancy.domain.Tenant;
import com.itcodetech.ecom.tenancy.repo.PlanRepository;
import com.itcodetech.ecom.tenancy.repo.SubscriptionRepository;
import com.itcodetech.ecom.tenancy.repo.TenantRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.Option;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final AuthService auth;
    private final AppUserRepository users;
    private final TenantRepository tenants;
    private final PlanRepository plans;
    private final SubscriptionRepository subs;
    private final ApplicationEventPublisher events;
    private final EmailVerificationCodeService verification;


    @PostMapping("/register")
    @Transactional
    public ResponseEntity<RegisterTenantResponse> register(@Valid @RequestBody RegisterTenantRequest req) {
        final String email = req.email().trim().toLowerCase();
        final String subdomain = req.subdomain().trim().toLowerCase();

        tenants.findBySubdomain(subdomain).ifPresent(t -> { throw new IllegalStateException("Subdomínio já em uso"); });
        users.findByEmail(email).ifPresent(u -> { throw new IllegalStateException("E-mail já cadastrado. Faça login ou use outro e-mail."); });

        Plan plan = plans.findByCode(req.planCode() != null ? req.planCode().toUpperCase() : "BASIC")
                .orElseThrow(() -> new IllegalStateException("Plano não encontrado"));

        var tokens = auth.register(new RegisterRequest(req.name(), email, req.password()));
        users.flush(); // garante visibilidade da escrita neste TX

        AppUser newUser = users.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado após registro"));

        Tenant tenant = tenants.save(Tenant.builder()
                .name(req.storeName())
                .subdomain(subdomain)
                .active(true)
                .build());

        subs.save(Subscription.builder()
                .tenantId(tenant.getId())
                .plan(plan)
                .status("active")
                .provider("mercadopago")
                .build());

        int updated = users.attachTenant(tenant.getId(), email);
        if (updated != 1) throw new IllegalStateException("Não foi possível associar o usuário ao tenant");

        events.publishEvent(new TenantOnboardedEvent(
                email, req.name(), req.storeName(), subdomain
        ));

        verification.sendCodeToUser(newUser.getId()); // agora existe

        return ResponseEntity.ok(new RegisterTenantResponse(tokens, tenant.getId(), tenant.getSubdomain()));
    }


    @Transactional
    @PostMapping("/resend-welcome")
    public ResponseEntity<?> resendWelcome(@Valid @RequestBody ResendWelcomeRequest req) {
        final String email = req.email().trim().toLowerCase();

        var user = users.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado"));

        if (user.getTenantId() == null) {
            throw new IllegalStateException("Usuário ainda não possui loja vinculada");
        }

        var tenant = tenants.findById(user.getTenantId())
                .orElseThrow(() -> new IllegalStateException("Tenant não encontrado"));

        events.publishEvent(new TenantOnboardedEvent(user.getEmail(), user.getName(),
                tenant.getName(), tenant.getSubdomain()));

        verification.sendCodeToUser(user.getId());
        return ResponseEntity.accepted().build();

    }
}
