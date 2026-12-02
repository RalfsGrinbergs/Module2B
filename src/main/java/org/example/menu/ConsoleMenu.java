package org.example.menu;

import org.example.config.AppConfig;
import org.example.model.Item;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.PaymentResult;
import org.example.model.Discount;
import org.example.model.PercentageDiscount;
import org.example.model.FixedAmountDiscount;
import org.example.model.NoDiscount;
import org.example.payment.PaymentMethod;
import org.example.payment.PaymentMethodFactory;
import org.example.payment.PaymentProcessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final PaymentProcessor paymentProcessor = new PaymentProcessor();
    private Order currentOrder;
    private static final List<PaymentMethod> paymentMethods = List.of(
            PaymentMethodFactory.createCryptoPayment("35335532", "password", 1000000),
            PaymentMethodFactory.createGiftCardPayment("giftCard", 1000000),
            PaymentMethodFactory.createCreditCardPayment("55739204820294", "User", 1000000),
            PaymentMethodFactory.createPaypalPayment("user@gmail.com", 1000000)
    );
    private static final Item PC = new Item("PC", 300);
    private static final Item PLAY_STATION = new Item("PlayStation", 400);
    private static final Item XBOX_360 = new Item("Xbox", 250);
    private static List<Order> ORDER_HISTORY = new ArrayList<>();

    private static final List<Item> AVAILABLE_ITEMS = List.of(
            PC, PLAY_STATION, XBOX_360
    );

    public void start() {
        AppConfig config = AppConfig.getInstance();
        System.out.println("Welcome to " + config.getApplicationName());

        boolean running = true;
        while (running) {
            mainMenu();
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> orderMenu();
                    case 2 -> running = false;
                    case 3 -> orderHistoryMenu();

                }
            } catch (NumberFormatException e) {
                System.out.println("please enter a number");
            }
        }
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

        System.out.println("Discount is: " + currentOrder.getDiscount() + " , Total after it: " + currentOrder.calculateTotal());
    }

    private void mainMenu() {
        System.out.println("""
                1. Create order
                2. Exit
                3. Order History
                """);
    }

    private void orderMenu() {
        System.out.println("Customer name:");
        String customerName = scanner.nextLine();
        currentOrder = new Order(customerName);
        System.out.println("Order created for " + customerName);
        while (true) {
            try {
                System.out.println("""
                        1. Add item
                        2. Select discount
                        3. View order
                        4. Pay order
                        5. Go back
                        """);
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice < 1 || choice > 5) {
                    System.out.println("please enter the number between 1 and 5");
                    continue;
                }
                switch (choice) {
                    case 1: {
                        itemMenu();
                        break;
                    }
                    case 2: {
                        discountMenu();
                        break;
                    }
                    case 3: {
                        viewOrder();
                        break;
                    }
                    case 4: {
                        paymentMenu();
                        if (currentOrder == null) {
                            return;
                        }
                        break;
                    }
                    case 5: {
                        return;
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("please enter the number");
            }
        }

    }

    private void itemMenu() {
        while (true) {
            try {
                System.out.println("""
                        Select items:
                        1. PC
                        2. PlayStation
                        3. Xbox
                        4. Exit
                        """);
                String choice = scanner.nextLine();
                if (choice == null || choice.isEmpty()) {
                    System.out.println("please enter a valid option");
                    continue;
                }
                if (choice.equalsIgnoreCase("exit")) {
                    break;
                }

                Item chosenItem = itemAvailable(choice);

                if (chosenItem == null) {
                    System.out.println(choice + " is not available on the list");
                    continue;
                }
                System.out.println("choose quantity for " + choice);
                int itemCount = Integer.parseInt(scanner.nextLine().trim());
                currentOrder.addItem(new OrderItem(chosenItem, itemCount));
                System.out.println("Item added to order");
            } catch (NumberFormatException e) {
                System.out.println("please enter the number");
            }
        }
    }

    private static Item itemAvailable(String itemName) {
        return AVAILABLE_ITEMS.stream()
                .filter(item -> item.getName().equalsIgnoreCase(itemName))
                .findFirst().orElseGet(
                        () -> null
                );
    }

    private void discountMenu() {
        while (true) {
            System.out.println("""
                    Select discount:
                    1. Percentage discount
                    2. Fixed discount
                    3. No discount
                    """);
            if (currentOrder.getItems().isEmpty()) {
                System.out.println("There is no items for discount");
                return;
            }
            try {
                int choose = Integer.parseInt(scanner.nextLine());
                Discount selectedDiscount = switch (choose) {
                    case 1 -> new PercentageDiscount("PERCENTAGE", 10);
                    case 2 -> new FixedAmountDiscount("FIXED", 20);
                    case 3 -> new NoDiscount();
                    default -> throw new IllegalArgumentException();
                };
                currentOrder.applyDiscount(selectedDiscount);
                System.out.println("the price after discount is: " + currentOrder.calculateTotal());
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Please enter the number between 1 and 3");
            }
        }
    }

    private void paymentMenu() {
        while (true) {
            try {
                System.out.println("""
                        Select payment method:
                        1. Crypto
                        2. Gift card
                        3. Credit card
                        4. Paypal
                        5. Go back
                        """);
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice < 1 || choice > 5) {
                    System.out.println("please enter the number between 1 and 5");
                    continue;
                }
                if (choice == 5) {
                    break;
                }
                PaymentMethod paymentMethod = paymentMethods.get(choice - 1);
                PaymentResult result = paymentProcessor.process(currentOrder, paymentMethod);
                System.out.println(result.getMessage());
                if (!result.isSuccessful()) {
                    break;
                }
                if (currentOrder.isPaid()) {
                    ORDER_HISTORY.add(currentOrder);
                }
                currentOrder = null;
                break;
            } catch (NumberFormatException e) {
                System.out.println("please enter the number");
            }
        }
    }

    private void orderHistoryMenu() {
        boolean running = true;
        while (running) {
            System.out.println("""
                    Select what you want to do:
                    1. See your order history
                    2. Exit""");
            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1 -> System.out.println(ORDER_HISTORY);
                case 2 -> running = false;
                default -> System.out.println("please enter the number between 1 and 2");
            }
        }
    }
}

