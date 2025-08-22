package com.itcodetech.ecom.api.controllers;

import com.itcodetech.ecom.billing.PaymentProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
public class BillingController {

    private final PaymentProvider provider; // MercadoPagoProvider por @Component

    public record CheckoutReq(String customerEmail, String planCode, String successUrl, String cancelUrl) {}
    public record CheckoutResp(String checkoutUrl, String providerReference) {}

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResp> checkout(@RequestBody CheckoutReq req){
        var resp = provider.createCheckout(new PaymentProvider.CheckoutRequest(
                req.customerEmail(), req.planCode(), req.successUrl(), req.cancelUrl()
        ));
        return ResponseEntity.ok(new CheckoutResp(resp.checkoutUrl(), resp.providerReference()));
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@RequestBody String payload,
                                        @RequestHeader(name="X-Event-Type", required=false) String eventType,
                                        @RequestHeader(name="X-External-Id", required=false) String externalId){
        provider.handleWebhook(new PaymentProvider.WebhookPayload(
                eventType != null ? eventType : "unknown",
                externalId != null ? externalId : "unknown",
                payload
        ));
        return ResponseEntity.ok().build();
    }
}
