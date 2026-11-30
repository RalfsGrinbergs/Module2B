package org.example.payment;

import org.example.model.PaymentResult;

public class GiftCardPayment extends PaymentMethod{
    private final String code;
    private double balance;

    public GiftCardPayment(String code, double balance) {
        super("GiftCard");
        this.code = code;
        this.balance = balance;
    }

    @Override
    public PaymentResult processPayment(double amount){
        if(balance < amount) {
            return new PaymentResult(false, "the gift card balance is smaller than price");
        }
        return new PaymentResult(true, "Paid " + amount + " using gift card");
    }

    public String getCode() {
        return code;
    }
}
