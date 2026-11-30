package org.example.payment;

import org.example.model.PaymentResult;

public class GiftCardPayment extends PaymentMethod{
    private final String code;
    private double balance;

    public GiftCardPayment(String code, double balance) {
        super("Gift card");
        this.code = code;
        this.balance = balance;
    }

    @Override
    protected PaymentResult processPayment(double amount) {
        PaymentResult failureResult = findValidationError(amount);
        if (failureResult != null) return failureResult;

        balance -= amount;
        return new PaymentResult(true, "Paid " + amount + " " + getCurrency() + " using gift card " + code);
    }

    private PaymentResult findValidationError(double amount) {
        if (code == null || code.isBlank()){
            return new PaymentResult(false, "Gift card code must not be blank");
        }
        if (balance < 0){
            return new PaymentResult(false, "Gift card balance must not be negative");
        }
        if (balance < amount){
            return new PaymentResult(false, "Not enough balance on the gift card " + code);
        }
        return null;
    }
}
