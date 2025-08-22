package com.itcodetech.ecom.auth.spi;

public interface VerificationMailSender {
    void sendVerificationCode(String to, String name, String code, int ttlMinutes);
}
