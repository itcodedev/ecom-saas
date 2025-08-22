package com.itcodetech.ecom.auth.service;

import com.itcodetech.ecom.auth.domain.AppUser;
import com.itcodetech.ecom.auth.domain.Role;
import com.itcodetech.ecom.auth.dto.AuthDtos.*;
import com.itcodetech.ecom.auth.repo.AppUserRepository;
import com.itcodetech.ecom.auth.repo.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwt;

    public TokenResponse register(RegisterRequest req){
        String email = req.email().toLowerCase();
        if (users.findByEmail(email).isPresent()) {
            throw new IllegalStateException("E-mail já em uso");
        }
        Role role = roles.findByName("ADMIN_LOJA")
                .orElseGet(() -> roles.save(Role.builder().name("ADMIN_LOJA").build()));
        AppUser user = users.save(AppUser.builder()
                .name(req.name())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .roles(Set.of(role))
                .enabled(true)
                .build());
        var access = jwt.generateAccess(user.getEmail(), List.of("ADMIN_LOJA"));
        var refresh = jwt.generateRefresh(user.getEmail());
        return new TokenResponse(access, refresh, user.getName(), user.getEmail());
    }


    public TokenResponse login(LoginRequest req){
        var user = users.findByEmail(req.email().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())){
            throw new RuntimeException("Credenciais inválidas");
        }
        var rolesList = user.getRoles().stream().map(Role::getName).toList();
        var access = jwt.generateAccess(user.getEmail(), rolesList);
        var refresh = jwt.generateRefresh(user.getEmail());
        return new TokenResponse(access, refresh, user.getName(), user.getEmail());
    }
}
