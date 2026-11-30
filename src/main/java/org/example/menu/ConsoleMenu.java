package org.example.menu;

import org.example.config.AppConfig;
import org.example.model.*;
import org.example.payment.GiftCardPayment;
import org.example.payment.PaymentMethod;
import org.example.payment.PaymentMethodFactory;
import org.example.payment.PaymentProcessor;

import java.util.List;
import java.util.Scanner;


public class ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final PaymentProcessor paymentProcessor = new PaymentProcessor();
    private Order currentOrder;

    public void start() {
        AppConfig config = AppConfig.getInstance();
        System.out.println("Welcome to " + config.getApplicationName());

        boolean running = true;
        while (running) {
            printMenu();
            try {
                int option = Integer.parseInt(scanner.nextLine());

            switch (option) {
                case 1 -> createOrder();
                case 2 -> addItem();
                case 3 -> createDiscount();
                case 4 -> viewOrder();
                case 5 -> payOrder();
                case 0 -> running = false;
                default -> System.out.println("Invalid option");
            }
        } catch (NumberFormatException e) {
                System.out.println("please enter a number");
            }
    }
    }

    private void createOrder() {
        System.out.println("Customer name:");
        String customerName = scanner.nextLine();
        currentOrder = Order.builder()
                .customerName(customerName)
                .build();
        System.out.println("Order created for " + customerName);
    }

    private void addItem() {
        if (currentOrder == null) {
            System.out.println("Please create an order");
            return;
        }
        System.out.println("Item name:");
        String itemName = scanner.nextLine();

        System.out.println("Price:");
        double price = Double.parseDouble(scanner.nextLine());

        System.out.println("Quantity:");
        int quantity = Integer.parseInt(scanner.nextLine());

        currentOrder.addItem(new OrderItem(itemName, price, quantity));
        System.out.println("Item added to order");
    }

    private void viewOrder() {
        if (currentOrder == null) {
            System.out.println("There is no order to view");
            return;
        }
        System.out.println("Customer: " + currentOrder.getCustomerName());
        System.out.println("Status: " + currentOrder.getStatus());
        System.out.println("Items:");

        for (OrderItem item : currentOrder.getItems()) {
            System.out.println("- " + item);
        }
        System.out.println("Total: " + currentOrder.calculateTotal());
    }

    private void payOrder() {
        if (currentOrder == null) {
            System.out.println("There is no order to pay");
            return;
        }
        System.out.println("""
                Select payment method:
                1. Credit Card
                2. PayPal
                3. Gift Card
                4. Crypto
                """);
        int option = Integer.parseInt(scanner.nextLine());

        PaymentMethod paymentMethod = switch (option) {
            case 1 -> createCreditCardPayment();
            case 2 -> createPaypalPayment();
            case 3 -> createGiftCardPayment();
            case 4 -> createCryptoPayment();
            default -> throw new IllegalArgumentException("Invalid payment method");
        };

        PaymentResult result = paymentProcessor.process(currentOrder, paymentMethod);
        System.out.println(result.getMessage());
    }

    private PaymentMethod createCreditCardPayment() {
        System.out.println("Card number:");
        String cardNumber = scanner.nextLine();

        System.out.println("Card holder name:");
        String cardHolderName = scanner.nextLine();

        return PaymentMethodFactory.createCreditCardPayment(cardNumber, cardHolderName);
    }

    private PaymentMethod createPaypalPayment() {
        System.out.println("Email: ");
        String email = scanner.nextLine();
        return PaymentMethodFactory.createPaypalPayment(email);
    }

    private PaymentMethod createGiftCardPayment() {
        List<GiftCardPayment> cards = List.of(
                new GiftCardPayment("team500", 500),
                new GiftCardPayment("team800", 800),
                new GiftCardPayment("team1000", 1000)
        );
        while (true) {
            System.out.println("Enter code: ");
            System.out.println("You have cards : team500, team800, team1000");
            String code = scanner.nextLine();

            GiftCardPayment selectedCard = cards.stream()
                    .filter(card -> card.getCode().equalsIgnoreCase(code))
                    .findFirst()
                    .orElse(null);
            if (selectedCard != null) {
                return selectedCard;
            }
            System.out.println("there is no card with that code");
        }

    }

    private PaymentMethod createCryptoPayment() {
        System.out.println("Enter a wallet address: ");
        String address = scanner.nextLine();
        System.out.println("Enter password: ");
        String password = scanner.nextLine();
        return PaymentMethodFactory.createCryptoPayment(address, password);
    }

    private void createDiscount() {
        if (currentOrder == null || currentOrder.getItems().isEmpty()) {
            System.out.println("There is no items for discount");
            return;
        }
        System.out.println("""
                Select discount type:
                1. percentage discount (10%)
                2. fixed discount (20EUR)
                3. no discount
                """);
        try {
            int choose = Integer.parseInt(scanner.nextLine());
            Discount selectedDiscount = switch (choose) {
                case 1 -> new PercentageDiscount("SALE10", 10);
                case 2 -> new FixedAmountDiscount("TEAM20", 20);
                case 3 -> new NoDiscount();
                default -> throw new IllegalArgumentException();
            };
            currentOrder.applyDiscount(selectedDiscount);
            System.out.println("the price after discount is: " + currentOrder.calculateTotal());
        } catch (IllegalArgumentException e) {
            System.out.println("Please enter the number between 1 and 3");
        }
    }

    private void printMenu(){
        System.out.println("""
                1. Create order
                2. Add item to order
                3. select a discount
                4. View order
                5. Pay order
                0. Exit
                """);
    }
}
