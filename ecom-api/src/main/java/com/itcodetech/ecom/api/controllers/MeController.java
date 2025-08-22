package com.itcodetech.ecom.api.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    @GetMapping
    public ResponseEntity<Resp> me(Authentication auth){
        return ResponseEntity.ok(new Resp(auth != null ? auth.getName() : "anonymous"));
    }

    public static record Resp(String subject) {}
}

