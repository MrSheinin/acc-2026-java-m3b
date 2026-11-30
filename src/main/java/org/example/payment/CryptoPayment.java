package org.example.payment;

import org.example.model.PaymentResult;

public class CryptoPayment extends PaymentMethod {
    private final String privateKey;
    private double balance;

    public CryptoPayment(String privateKey, double balance) {
        super("Crypto");
        this.privateKey = privateKey;
        this.balance = balance;
    }

    @Override
    protected PaymentResult processPayment(double amount) {
        PaymentResult failureResult = findValidationError(amount);
        if (failureResult != null) return failureResult;

        balance -= amount;

        return new PaymentResult(true, "Paid " + amount + " " + getCurrency() + " using crypto");
    }

    private PaymentResult findValidationError(double amount) {
        if (privateKey == null || privateKey.isBlank()){
            return new PaymentResult(false, "Payment key must not be blank");
        }
        if (balance < 0){
            return new PaymentResult(false, "Crypto wallet balance must not be negative");
        }
        if (balance < amount){
            return new PaymentResult(false, "Not enough balance on the crypto wallet");
        }
        return null;
    }
}
