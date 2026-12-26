package com.example.restaurantorderingapp;

import static org.junit.Assert.assertEquals;

import com.example.restaurantorderingapp.logic.OrderManager;
import com.example.restaurantorderingapp.model.Food;
import com.example.restaurantorderingapp.model.Order;

import org.junit.Test;

public class OrderManagerTest {
    @Test
    public void duplicateFoodIsMerged() {
        Order order = new Order();
        Food food = new Food("F13", "Nước cam", 35000);
        OrderManager.addFoodToOrder(order, food);
        OrderManager.addFoodToOrder(order, food);
        assertEquals(1, order.getItems().size());
        assertEquals(2, order.getItems().get(0).getQuantity());
    }

    @Test
    public void discountStartsAt200k() {
        Order order = new Order();
        OrderManager.addFoodToOrder(order, new Food("X", "Món", 200000));
        assertEquals(190000, OrderManager.calculateFinalTotal(order), 0.01);
    }

    @Test
    public void decreaseToZeroRemovesItem() {
        Order order = new Order();
        OrderManager.addFoodToOrder(order, new Food("X", "Món", 1000));
        OrderManager.decreaseQuantity(order, order.getItems().get(0));
        assertEquals(0, order.getItems().size());
    }
}
