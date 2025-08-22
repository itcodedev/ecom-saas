package com.itcodetech.ecom.billing;

public interface PaymentProvider {
    record CheckoutRequest(String customerEmail, String planCode, String successUrl, String cancelUrl) {}
    record CheckoutResponse(String checkoutUrl, String providerReference) {}
    record WebhookPayload(String eventType, String externalId, String rawJson) {}

    CheckoutResponse createCheckout(CheckoutRequest req);
    void handleWebhook(WebhookPayload payload);
}
