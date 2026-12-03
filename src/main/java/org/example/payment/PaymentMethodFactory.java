package org.example.payment;

public class PaymentMethodFactory {
    public static PaymentMethod createCreditCardPayment(String cardNumber,String cardHolderName, double balance){
        return new CreditCardPayment(cardNumber,cardHolderName, balance);
    }

    public static PaymentMethod createPaypalPayment(String email, double balance) {
        return new PaypalPayment(email, balance);
    }

    public static PaymentMethod createGiftCardPayment(String code, double balance) {
        return new GiftCardPayment(code, balance);
    }

    public static PaymentMethod createCryptoPayment(String walletAddress, String password, double balance) {
        return new CryptoPayment(walletAddress, password, balance);
    }

}
