package com.example.restaurantorderingapp.database;

import android.os.Bundle;
import com.example.restaurantorderingapp.model.Order;

public class OrderStateHelper {
    private static final String KEY_CURRENT_ORDER = "key_current_order";

    // Gọi trong onSaveInstanceState(Bundle outState) để giữ đơn khi xoay màn hình
    public static void saveOrderToBundle(Bundle outState, Order currentOrder) {
        if (outState != null && currentOrder != null) {
            outState.putSerializable(KEY_CURRENT_ORDER, currentOrder);
        }
    }

    // Gọi trong onCreate(Bundle savedInstanceState) để lấy lại đơn sau khi xoay hoặc mở lại app
    public static Order restoreOrder(Bundle savedInstanceState, DatabaseHelper dbHelper) {
        // 1. Ưu tiên lấy từ Bundle khi xoay màn hình
        if (savedInstanceState != null && savedInstanceState.containsKey(KEY_CURRENT_ORDER)) {
            Order order = (Order) savedInstanceState.getSerializable(KEY_CURRENT_ORDER);
            if (order != null) {
                return order;
            }
        }

        // 2. Nếu mở lại ứng dụng (savedInstanceState == null), lấy đơn chưa hoàn tất từ SQLite
        Order unfinishedOrder = dbHelper.getUnfinishedOrder();
        if (unfinishedOrder != null) {
            return unfinishedOrder;
        }

        // 3. Nếu chưa có đơn nào, tạo đơn mới
        return new Order("ORD-" + System.currentTimeMillis(), null, false);
    }
}