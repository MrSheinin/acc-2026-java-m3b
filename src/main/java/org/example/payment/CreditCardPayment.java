package org.example.payment;

import org.example.model.PaymentResult;

public class CreditCardPayment extends PaymentMethod {
    private final String cardNumber;
    private final String cardHolderName;

    public CreditCardPayment(String cardNumber, String cardHolderName) {
        super("CreditCard");
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
    }

    @Override
    protected PaymentResult processPayment(double amount) {
        PaymentResult failureResult = findValidationError();
        if (failureResult != null) return failureResult;

        return new PaymentResult(true, "Paid " + amount + " " + getCurrency() + " using credit card ending with "
                + cardNumber.substring(cardNumber.length() - 4)
                + " by " + cardHolderName);
    }

    private PaymentResult findValidationError() {
        if (cardNumber == null || cardNumber.isBlank()){
            return new PaymentResult(false, "Card number must not be blank");
        }
        if (!isOnlyDigits(cardNumber)){
            return new PaymentResult(false, "Card number must contain only digits");
        }
        if (cardNumber.length() < 12) {
            return new PaymentResult(false, "Cards number should contain at least 12 numbers");
        }
        if (cardHolderName == null || cardHolderName.isBlank()){
            return new PaymentResult(false, "Cards holder name must not be blank");
        }
        return null;
    }

    private boolean isOnlyDigits(String str){
        if (str == null || str.isBlank()){
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            if (!(Character.isDigit(str.charAt(i)))) return false;
        }
        return true;
    }
}
