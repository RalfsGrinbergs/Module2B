package org.example.payment;

import org.example.model.PaymentResult;

public class CreditCardPayment extends PaymentMethod {
    private final String cardNumber;
    private final String cardHolderName;
    private final double balance;

    public CreditCardPayment(String cardNumber, String cardHolderName, double balance) {
        super("CreditCard");
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.balance = balance;
    }

    @Override
    public PaymentResult processPayment(double amount) {
        if(amount < 0) {
            return new PaymentResult(false,"amount must be more than 0");
        }
        return new PaymentResult(true, "Paid " + amount + " using credit card ending with " + cardNumber.substring(cardNumber.length() - 4));
    }
}
