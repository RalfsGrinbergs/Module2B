package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Item {
    private String name;
    private double price;

    @Override
    public String toString() {
        return name + ", price: " + price;
    }
}
