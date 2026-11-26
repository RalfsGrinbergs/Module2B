package org.example.payment;

import org.example.model.PaymentResult;

public class CryptoPayment extends PaymentMethod{
    private final String walletAddress;
    private final String password;

    public CryptoPayment(String walletAddress, String password) {
        super("CryptoPayment");
        this.walletAddress = walletAddress;
        this.password = password;
    }

    @Override
    protected PaymentResult processPayment(double amount) {
        return new PaymentResult(true, "Paid " + amount + " using crypto");
    }
}
