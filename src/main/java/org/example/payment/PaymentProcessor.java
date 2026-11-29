package org.example.payment;

import org.example.model.Order;
import org.example.model.PaymentResult;

public class PaymentProcessor {
    public PaymentResult process(Order order, PaymentMethod paymentMethod){
        // TODO: prevent paying already paid orders
        // TODO: prevent paying empty orders

        if (order == null) {
            return new PaymentResult(false, "Order cannot be null.");
        }

        if (order.getItems() == null || order.getItems().isEmpty()){
            return new PaymentResult(false, "Can't process payment for empty orders");
        }

        if (order.isPaid()) {
            return new PaymentResult(false, "Order is already paid");
        }

        if (paymentMethod == null){
            return new PaymentResult(false, "payment method doesn't exist");
        }

        PaymentResult result = paymentMethod.pay(order.calculateTotal());

        if(result.isSuccessful()){
            order.markAsPaid();
        }

        return result;
    }
}
