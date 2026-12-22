package com.example.restaurantorderingapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.restaurantorderingapp.model.Food;
import com.example.restaurantorderingapp.model.Order;
import com.example.restaurantorderingapp.model.OrderItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class OrderStateManager {
    private final DatabaseHelper dbHelper;

    public OrderStateManager(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public String toJson(Order order) {
        JSONObject root = new JSONObject();
        try {
            root.put("orderId", order != null ? order.getOrderId() : "");
            root.put("isCompleted", order != null && order.isCompleted());
            JSONArray arr = new JSONArray();
            if (order != null && order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    if (item == null || item.getFood() == null) continue;
                    JSONObject itemObj = new JSONObject();
                    itemObj.put("foodId", item.getFood().getId());
                    itemObj.put("foodName", item.getFood().getName());
                    itemObj.put("price", item.getFood().getPrice());
                    itemObj.put("quantity", item.getQuantity());
                    arr.put(itemObj);
                }
            }
            root.put("items", arr);
        } catch (JSONException ignored) {
        }
        return root.toString();
    }

    public Order fromJson(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            JSONObject root = new JSONObject(json);
            String orderId = root.optString("orderId", null);
            boolean completed = root.optBoolean("isCompleted", false);
            ArrayList<OrderItem> items = new ArrayList<>();
            JSONArray arr = root.optJSONArray("items");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    if (obj == null) continue;
                    Food food = new Food(
                            obj.optString("foodId", ""),
                            obj.optString("foodName", ""),
                            obj.optDouble("price", 0)
                    );
                    items.add(new OrderItem(food, obj.optInt("quantity", 1)));
                }
            }
            return new Order(orderId, items, completed);
        } catch (JSONException e) {
            return null;
        }
    }

    public void saveDraftOrder(Order order) {
        if (order == null || order.isCompleted()) {
            clearDraftOrder();
            return;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", 1);
        values.put("order_id", order.getOrderId());
        values.put("payload_json", toJson(order));
        values.put("updated_at", System.currentTimeMillis());
        db.insertWithOnConflict(DatabaseHelper.TABLE_DRAFT, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public Order restoreDraftOrder() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT payload_json FROM " + DatabaseHelper.TABLE_DRAFT + " WHERE id = 1", null)) {
            if (c.moveToFirst()) {
                Order order = fromJson(c.getString(0));
                if (order != null && !order.isCompleted()) {
                    return order;
                }
            }
            return null;
        }
    }

    public void clearDraftOrder() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_DRAFT, "id = ?", new String[]{"1"});
    }
}