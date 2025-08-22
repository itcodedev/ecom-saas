package com.itcodetech.ecom.tenancy;

import com.itcodetech.ecom.tenancy.repo.TenantRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TenantResolverFilter extends OncePerRequestFilter {

    private final TenantRepository tenants;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String header = request.getHeader("X-Tenant");
            if (header == null || header.isBlank()) {
                // tenta por subdomínio
                String host = Optional.ofNullable(request.getHeader("Host")).orElse(request.getServerName());
                String sub = host.split(":")[0].split("\\.")[0]; // subdomínio simples
                tenants.findBySubdomain(sub).ifPresent(t -> TenantContext.set(t.getId()));
            } else {
                tenants.findBySubdomain(header).ifPresent(t -> TenantContext.set(t.getId()));
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
