package org.example.model;

import lombok.Getter;

@Getter
public class OrderItem {
    private final Item item;
    private final int quantity;
    private final double price;
    public OrderItem(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
        price = item.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return "Item: " + item + ", quantity: " + quantity + ", totalPrice: " + price;
    }
}

