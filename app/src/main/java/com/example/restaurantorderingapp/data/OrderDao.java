package com.example.restaurantorderingapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.restaurantorderingapp.model.Food;
import com.example.restaurantorderingapp.model.Order;
import com.example.restaurantorderingapp.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

public class OrderDao {
    private final DatabaseHelper dbHelper;

    public OrderDao(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public boolean saveCompletedOrder(Order order, double subtotal, double discount, double serviceFee, double total) {
        if (order == null || order.getOrderId() == null) return false;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues orderValues = new ContentValues();
            orderValues.put("order_id", order.getOrderId());
            orderValues.put("created_at", System.currentTimeMillis());
            orderValues.put("subtotal", subtotal);
            orderValues.put("discount", discount);
            orderValues.put("service_fee", serviceFee);
            orderValues.put("total", total);
            orderValues.put("is_completed", 1);

            db.insertWithOnConflict(DatabaseHelper.TABLE_ORDERS, null, orderValues, SQLiteDatabase.CONFLICT_REPLACE);
            db.delete(DatabaseHelper.TABLE_ORDER_ITEMS, "order_id = ?", new String[]{order.getOrderId()});

            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    if (item == null || item.getFood() == null) continue;
                    Food food = item.getFood();
                    ContentValues itemValues = new ContentValues();
                    itemValues.put("order_id", order.getOrderId());
                    itemValues.put("food_id", food.getId());
                    itemValues.put("food_name", food.getName());
                    itemValues.put("unit_price", food.getPrice());
                    itemValues.put("quantity", item.getQuantity());
                    itemValues.put("line_total", item.getSubTotal());
                    db.insert(DatabaseHelper.TABLE_ORDER_ITEMS, null, itemValues);
                }
            }

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public List<Order> getCompletedOrders() {
        List<Order> orders = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT order_id, is_completed FROM " + DatabaseHelper.TABLE_ORDERS +
                " WHERE is_completed = 1 ORDER BY created_at DESC";

        try (Cursor c = db.rawQuery(sql, null)) {
            while (c.moveToNext()) {
                String orderId = c.getString(0);
                boolean completed = c.getInt(1) == 1;
                ArrayList<OrderItem> items = getItemsByOrderId(db, orderId);
                orders.add(new Order(orderId, items, completed));
            }
        }
        return orders;
    }

    private ArrayList<OrderItem> getItemsByOrderId(SQLiteDatabase db, String orderId) {
        ArrayList<OrderItem> items = new ArrayList<>();
        String sql = "SELECT food_id, food_name, unit_price, quantity FROM " +
                DatabaseHelper.TABLE_ORDER_ITEMS + " WHERE order_id = ?";
        try (Cursor c = db.rawQuery(sql, new String[]{orderId})) {
            while (c.moveToNext()) {
                Food food = new Food(c.getString(0), c.getString(1), c.getDouble(2));
                items.add(new OrderItem(food, c.getInt(3)));
            }
        }
        return items;
    }
}