package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.restaurantorderingapp.database.DatabaseHelper;
import com.example.restaurantorderingapp.database.OrderStateHelper;
import com.example.restaurantorderingapp.logic.OrderManager;
import com.example.restaurantorderingapp.model.Food;
import com.example.restaurantorderingapp.model.Order;
import com.example.restaurantorderingapp.model.OrderItem;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_ORDER = "extra_order";

    private DatabaseHelper dbHelper;
    private Order currentOrder;
    private LinearLayout containerMenu;
    private Button btnViewOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        currentOrder = OrderStateHelper.restoreOrder(savedInstanceState, dbHelper);

        containerMenu = findViewById(R.id.containerMenu);
        btnViewOrder = findViewById(R.id.btnViewOrder);

        loadMenuItems();
        updateOrderButtonText();

        btnViewOrder.setOnClickListener(v -> {
            if (currentOrder.getItems().isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ít nhất 1 món!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(MainActivity.this, OrderActivity.class);
            intent.putExtra(EXTRA_ORDER, currentOrder);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Đồng bộ lại đơn hàng chưa hoàn tất từ SQLite khi quay về màn hình thực đơn
        Order latest = dbHelper.getUnfinishedOrder();
        if (latest != null) {
            currentOrder = latest;
        } else {
            currentOrder = new Order("ORD-" + System.currentTimeMillis(), null, false);
        }
        updateOrderButtonText();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        OrderStateHelper.saveOrderToBundle(outState, currentOrder);
    }

    private void loadMenuItems() {
        containerMenu.removeAllViews();
        ArrayList<Food> foods = dbHelper.getAllFoods();

        for (Food food : foods) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(20, 20, 20, 20);
            row.setBackgroundColor(getResources().getColor(R.color.white));

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.setMargins(0, 0, 0, 12);
            row.setLayoutParams(rowParams);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvName = new TextView(this);
            tvName.setText(food.getName());
            tvName.setTextSize(17);
            tvName.setTextColor(getResources().getColor(R.color.black));

            TextView tvPrice = new TextView(this);
            tvPrice.setText(OrderManager.formatCurrency(food.getPrice()));
            tvPrice.setTextColor(getResources().getColor(R.color.text_secondary));

            info.addView(tvName);
            info.addView(tvPrice);

            Button btnAdd = new Button(this);
            btnAdd.setText(R.string.btn_add_to_order);
            btnAdd.setBackgroundTintList(getResources().getColorStateList(R.color.accent_green));
            btnAdd.setTextColor(getResources().getColor(R.color.white));
            btnAdd.setOnClickListener(v -> {
                OrderManager.addFoodToOrder(currentOrder, food);
                dbHelper.saveOrUpdateOrder(currentOrder);
                updateOrderButtonText();
                Toast.makeText(this, "Đã thêm " + food.getName(), Toast.LENGTH_SHORT).show();
            });

            row.addView(info);
            row.addView(btnAdd);
            containerMenu.addView(row);
        }
    }

    private void updateOrderButtonText() {
        int totalQty = 0;
        for (OrderItem item : currentOrder.getItems()) {
            totalQty += item.getQuantity();
        }
        btnViewOrder.setText("Xem đơn hàng (" + totalQty + " món)");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_clear_order) {
            currentOrder.getItems().clear();
            dbHelper.saveOrUpdateOrder(currentOrder);
            updateOrderButtonText();
            Toast.makeText(this, "Đã làm mới đơn hàng", Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == R.id.menu_go_order) {
            btnViewOrder.performClick();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}