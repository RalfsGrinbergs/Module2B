package org.example.payment;

import org.example.model.Order;
import org.example.model.PaymentResult;

public class PaymentProcessor {
    public PaymentResult process(Order order, PaymentMethod paymentMethod){
        if(order.isPaid()) {
            System.out.println("Order is already paid");
            return new PaymentResult(false, "error");
        }
        if(order.getItems().isEmpty()) {
            System.out.println("There is no items in order");
            return new PaymentResult(false, "error");
        }
        PaymentResult result = paymentMethod.pay(order.calculateTotal());

        if(result.isSuccessful()){
            order.markAsPaid();
        }

        return result;
    }
}
