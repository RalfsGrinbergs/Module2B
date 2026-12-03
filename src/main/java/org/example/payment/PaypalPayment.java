package org.example.payment;

import org.example.model.PaymentResult;

public class PaypalPayment extends PaymentMethod {
    private final String email;
    private final double balance;

    public PaypalPayment(String email, double balance) {
        super("PayPal");
        this.email = email;
        this.balance = balance;
    }

    @Override
    public PaymentResult processPayment(double amount) {
        return new PaymentResult(true, "Paid " + amount + " using PayPal");
    }
}
