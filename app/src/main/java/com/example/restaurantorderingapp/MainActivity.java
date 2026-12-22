package com.example.restaurantorderingapp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.restaurantorderingapp.data.FoodDao;
import com.example.restaurantorderingapp.data.OrderDao;
import com.example.restaurantorderingapp.data.OrderStateManager;
import com.example.restaurantorderingapp.model.Food;
import com.example.restaurantorderingapp.model.Order;
import com.example.restaurantorderingapp.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_ORDER_JSON = "key_order_json";

    private FoodDao foodDao;
    private OrderDao orderDao;
    private OrderStateManager stateManager;

    private List<Food> menuFoods = new ArrayList<>();
    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initStorageAndState(savedInstanceState);
    }

    private void initStorageAndState(Bundle savedInstanceState) {
        foodDao = new FoodDao(this);
        orderDao = new OrderDao(this);
        stateManager = new OrderStateManager(this);

        // 1. Seed & nạp thực đơn từ SQLite
        foodDao.seedDefaultFoodsIfEmpty();
        menuFoods = foodDao.getAllFoods();

        // 2. Khôi phục đơn: ưu tiên Bundle (xoay màn hình) -> draft_order (mở lại app) -> tạo đơn mới
        if (savedInstanceState != null) {
            currentOrder = stateManager.fromJson(savedInstanceState.getString(KEY_ORDER_JSON));
        }
        if (currentOrder == null) {
            currentOrder = stateManager.restoreDraftOrder();
        }
        if (currentOrder == null || currentOrder.isCompleted()) {
            currentOrder = new Order("ORD-" + System.currentTimeMillis(), new ArrayList<>(), false);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (currentOrder != null) {
            outState.putString(KEY_ORDER_JSON, stateManager.toJson(currentOrder));
            if (!currentOrder.isCompleted()) {
                stateManager.saveDraftOrder(currentOrder);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (currentOrder != null && !currentOrder.isCompleted() && !currentOrder.getItems().isEmpty()) {
            stateManager.saveDraftOrder(currentOrder);
        }
    }

    // --- Các hàm helper để Mai / Mạnh gọi khi ghép UI & nghiệp vụ ---

    public Order getCurrentOrder() {
        return currentOrder;
    }

    public List<Food> getMenuFoods() {
        return menuFoods;
    }

    public void addOrIncrementFood(Food food, int qtyToAdd) {
        if (food == null || qtyToAdd <= 0 || currentOrder == null) return;
        ArrayList<OrderItem> items = currentOrder.getItems();
        for (OrderItem item : items) {
            if (item.getFood() != null && food.getId() != null && food.getId().equals(item.getFood().getId())) {
                item.setQuantity(item.getQuantity() + qtyToAdd);
                stateManager.saveDraftOrder(currentOrder);
                return;
            }
        }
        items.add(new OrderItem(food, qtyToAdd));
        stateManager.saveDraftOrder(currentOrder);
    }

    public void completeAndSaveOrder(double subtotal, double discount, double serviceFee, double total) {
        if (currentOrder == null) return;
        currentOrder.setCompleted(true);
        orderDao.saveCompletedOrder(currentOrder, subtotal, discount, serviceFee, total);
        stateManager.clearDraftOrder();
        currentOrder = new Order("ORD-" + System.currentTimeMillis(), new ArrayList<>(), false);
    }

    public void resetDraftOrder() {
        stateManager.clearDraftOrder();
        currentOrder = new Order("ORD-" + System.currentTimeMillis(), new ArrayList<>(), false);
    }
}
