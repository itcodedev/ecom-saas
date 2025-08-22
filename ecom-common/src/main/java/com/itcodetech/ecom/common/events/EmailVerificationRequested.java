package com.itcodetech.ecom.common.events;

public record EmailVerificationRequested(
        String email,
        String name,
        String code,
        int minutes
) {}
