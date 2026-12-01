package org.example.payment;

import org.example.model.PaymentResult;

public class PaypalPayment extends PaymentMethod {
    private final String email;

    public PaypalPayment(String email) {
        super("PayPal");
        this.email = email;
    }

    @Override
    protected PaymentResult processPayment(double amount) {
        PaymentResult failureResult = findValidationError();
        if (failureResult != null) return failureResult;

        return new PaymentResult(true, email + " paid " + amount + " " + getCurrency() + " using PayPal");
    }

    private PaymentResult findValidationError() {
        if (email == null || email.isBlank() || !email.contains("@")){
            return new PaymentResult(false, email + " Email should contain `@` ");
        }
        return null;
    }
}
