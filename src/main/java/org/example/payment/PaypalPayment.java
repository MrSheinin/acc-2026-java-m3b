package org.example.payment;

import org.example.model.PaymentResult;

public class PaypalPayment extends PaymentMethod {
    private final String email;

    public PaypalPayment(String email) {
        super("PayPal");
        if (email == null || email.isBlank() || !email.contains("@")){
            throw new IllegalArgumentException("Email should contain `@` ");
        }
        this.email = email;
    }

    @Override
    protected PaymentResult processPayment(double amount) {
        return new PaymentResult(true, email + " paid " + amount + " using PayPal");
    }
}
