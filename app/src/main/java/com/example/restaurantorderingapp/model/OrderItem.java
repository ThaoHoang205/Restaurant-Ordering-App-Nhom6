package com.example.restaurantorderingapp.model;
import java.io.Serializable;

public class OrderItem implements Serializable {
    private Food food;
    private int quantity;

    public OrderItem() {
    }

    public OrderItem(Food food, int quantity) {
        this.food = food;
        this.quantity = quantity;
    }

    public Food getFood() {
        return food;
    }

    public void setFood(Food food) {
        this.food = food;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSubTotal() {
        return food.getPrice() * quantity;
    }
}