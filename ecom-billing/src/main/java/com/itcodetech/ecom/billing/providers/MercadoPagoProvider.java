package com.itcodetech.ecom.billing.providers;

import com.itcodetech.ecom.billing.PaymentProvider;
import org.springframework.stereotype.Component;

@Component
public class MercadoPagoProvider implements PaymentProvider {

    @Override
    public CheckoutResponse createCheckout(CheckoutRequest req) {
        // Stub: integrar SDK/REST do Mercado Pago depois
        String fakeUrl = "https://www.mercadopago.com/checkout?ref=fake-" + req.planCode();
        return new CheckoutResponse(fakeUrl, "mp_fake_ref");
    }

    @Override
    public void handleWebhook(WebhookPayload payload) {
        // TODO: tratar eventos paid/authorized/refunded e atualizar assinatura
    }
}
