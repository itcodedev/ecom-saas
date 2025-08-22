package com.itcodetech.ecom.api.records;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResendWelcomeRequest(
        @NotBlank @Email String email
) {}