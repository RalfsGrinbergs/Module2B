package org.example.payment;

import org.example.model.PaymentResult;

public class CryptoPayment extends PaymentMethod{
    private final String walletAddress;
    private final String password;
    private final double balance;

    public CryptoPayment(String walletAddress, String password, double balance) {
        super("CryptoPayment");
        this.walletAddress = walletAddress;
        this.password = password;
        this.balance = balance;
    }

    @Override
    protected PaymentResult processPayment(double amount) {
        return new PaymentResult(true, "Paid " + amount + " using crypto");
    }
}
