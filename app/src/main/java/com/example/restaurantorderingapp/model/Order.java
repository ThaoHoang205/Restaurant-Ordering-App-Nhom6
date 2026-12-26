package com.example.restaurantorderingapp.model;
import java.io.Serializable;
import java.util.ArrayList;

public class Order implements Serializable {
    private String orderId;
    private ArrayList<OrderItem> items;
    private boolean isCompleted; // false = đơn chưa hoàn tất, true = đã thanh toán

    public Order() {
        this.items = new ArrayList<>();
        this.isCompleted = false;
    }

    public Order(String orderId, ArrayList<OrderItem> items, boolean isCompleted) {
        this.orderId = orderId;
        this.items = (items != null) ? items : new ArrayList<>();
        this.isCompleted = isCompleted;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public ArrayList<OrderItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<OrderItem> items) {
        this.items = items;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    private int tableNumber; // 0 = chưa chọn
    private String note = "";

    public int getTableNumber() { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note == null ? "" : note; }

    public String info() {
        String table = tableNumber > 0 ? "Bàn " + tableNumber : "Chưa chọn bàn";
        return note.isEmpty() ? table : table + "\nGhi chú: " + note;
    }
}
