package com.itcodetech.ecom.api.events;

import com.itcodetech.ecom.api.services.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class WelcomeEmailListener {

    private final EmailService emails;

    @Async("mailExecutor")
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT,
            fallbackExecution = true
    )
    public void on(TenantOnboardedEvent ev) {
        log.info("[mail] recebendo evento TenantOnboardedEvent: email={} loja={} sub={}",
                ev.email(), ev.storeName(), ev.subdomain());
        emails.sendWelcome(ev.email(), ev.name(), ev.storeName(), ev.subdomain());
    }
}
