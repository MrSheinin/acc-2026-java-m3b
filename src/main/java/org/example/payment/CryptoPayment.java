package org.example.payment;

import org.example.model.PaymentResult;

public class CryptoPayment extends PaymentMethod {
    private final String walletAddress;
    private double balance;

    public CryptoPayment(String walletAddress, double balance) {
        super("Crypto");
        this.walletAddress = walletAddress;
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
        if (walletAddress == null || walletAddress.isBlank()){
            return new PaymentResult(false, "Wallet address must not be blank");
        }
        if (balance < amount){
            return new PaymentResult(false, "Not enough balance on the crypto wallet");
        }
        return null;
    }
}
