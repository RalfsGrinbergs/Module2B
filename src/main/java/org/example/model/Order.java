package org.example.model;

import lombok.Getter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
@Getter
public class Order {
    private final String customerName;
    private List<OrderItem> items;
    private OrderStatus status;
    private double totalPrice;
    private Discount discount = new NoDiscount();

    public Order(String customerName) {
        this.customerName = customerName;
        this.status = OrderStatus.NEW;
        this.totalPrice = 0;
        this.items = new ArrayList<>();
    }

    public void addItem(OrderItem item) {
        if (status == OrderStatus.PAID) {
            System.out.println("The order is already paid");
            return;
        }
        items.add(item);
        totalPrice += item.getPrice();
    }

    public void markAsPaid() {
        if (items.isEmpty()) {
            System.out.println("There is no items in this order");
            return;
        }
        this.status = OrderStatus.PAID;
    }

    public void applyDiscount(Discount discount) {
        this.discount = discount;
    }

    public boolean isPaid() {
        return this.status == OrderStatus.PAID;
    }

    public double calculateTotal(){
        return discount.apply(totalPrice);
    }

    @Override
    public String toString() {
        return "customerName='" + customerName + ", items=" + items + ", status=" + status + ", totalPrice=" + totalPrice + ", discount=" + discount + '}';
    }
}