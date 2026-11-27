package org.example.payment;

import org.example.model.PaymentResult;

public class GiftCardPayment extends PaymentMethod{
    private final String code;
    private double balance;

    public GiftCardPayment(String code, double balance) {
        super("Gift card");
        if (code == null || code.isBlank()){
            throw new IllegalArgumentException("Gift card code must not be blank");
        }
        if (balance < 0){
            throw new IllegalArgumentException("Gift card balance must not be negative");
        }
        this.code = code;
        this.balance = balance;
    }

    @Override
    protected PaymentResult processPayment(double amount) {
        if (balance < amount){
            return new PaymentResult(false, "Not enough balance on the gift card " + code);
        }
        balance -= amount;
        return new PaymentResult(true, "Paid " + amount + " using gift card " + code);
    }
}
