package com.itcodetech.ecom.api.events;

import com.itcodetech.ecom.api.services.EmailService;
import com.itcodetech.ecom.common.events.EmailVerificationRequested;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
@RequiredArgsConstructor
@Slf4j
public class VerificationMailListener {

    private final EmailService emails;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT,
            fallbackExecution = true
    )
    public void on(EmailVerificationRequested ev) {
        log.info("[mail] verificação para {}", ev.email());
        emails.sendVerificationCode(ev.email(), ev.name(), ev.code(), ev.minutes());
    }
}
