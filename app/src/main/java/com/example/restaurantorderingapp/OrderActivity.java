package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.restaurantorderingapp.database.DatabaseHelper;
import com.example.restaurantorderingapp.database.OrderStateHelper;
import com.example.restaurantorderingapp.logic.OrderManager;
import com.example.restaurantorderingapp.model.Order;
import com.example.restaurantorderingapp.model.OrderItem;

public class OrderActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Order currentOrder;
    private LinearLayout containerOrderItems;
    private TextView tvSubTotal, tvServiceFee, tvDiscount, tvFinalTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        dbHelper = new DatabaseHelper(this);

        // Ưu tiên lấy giỏ hàng dùng chung MainActivity.sharedOrder để không bao giờ bị mất món
        if (MainActivity.sharedOrder != null) {
            currentOrder = MainActivity.sharedOrder;
        } else if (savedInstanceState != null) {
            currentOrder = OrderStateHelper.restoreOrder(savedInstanceState, dbHelper);
            MainActivity.sharedOrder = currentOrder;
        } else {
            currentOrder = (Order) getIntent().getSerializableExtra(MainActivity.EXTRA_ORDER);
            if (currentOrder == null) {
                currentOrder = OrderStateHelper.restoreOrder(null, dbHelper);
            }
            MainActivity.sharedOrder = currentOrder;
        }

        containerOrderItems = findViewById(R.id.containerOrderItems);
        tvSubTotal = findViewById(R.id.tvSubTotal);
        tvServiceFee = findViewById(R.id.tvServiceFee);
        tvDiscount = findViewById(R.id.tvDiscount);
        tvFinalTotal = findViewById(R.id.tvFinalTotal);
        Button btnCheckout = findViewById(R.id.btnCheckout);

        String[] tables = new String[21];
        tables[0] = "— Chọn số bàn —";
        for (int i = 1; i < tables.length; i++) tables[i] = "Bàn " + i;
        android.widget.Spinner spTable = findViewById(R.id.spTable);
        spTable.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, tables));
        spTable.setSelection(currentOrder.getTableNumber());
        spTable.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, android.view.View v, int position, long id) {
                currentOrder.setTableNumber(position);
                dbHelper.saveOrUpdateOrder(currentOrder);
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) { }
        });
        android.widget.EditText edtNote = findViewById(R.id.edtNote);
        edtNote.setText(currentOrder.getNote());
        edtNote.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable s) {
                currentOrder.setNote(s.toString().trim());
                dbHelper.saveOrUpdateOrder(currentOrder);
            }
        });

        renderOrderItems();

        btnCheckout.setOnClickListener(v -> {
            if (currentOrder.getItems().isEmpty()) {
                Toast.makeText(this, "Đơn hàng đang trống!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentOrder.getTableNumber() == 0) {
                Toast.makeText(this, "Vui lòng chọn số bàn!", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(this, PaymentActivity.class));
            finish();
        });

        Button btnBackToMenu = findViewById(R.id.btnBackToMenu);
        Button btnBackToHome = findViewById(R.id.btnBackToHomeFromOrder);

        // 1. Quay lại màn Thực đơn (MainActivity) - giữ nguyên món
        btnBackToMenu.setOnClickListener(v -> finish());

        // 2. Quay thẳng về màn Trang chủ (HomeActivity) - giữ nguyên món
        btnBackToHome.setOnClickListener(v -> {
            Intent intent = new Intent(OrderActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        OrderStateHelper.saveOrderToBundle(outState, currentOrder);
    }

    private void confirmRemove(OrderItem item) {
        new AlertDialog.Builder(this)
                .setMessage("Xóa " + item.getFood().getName() + " khỏi đơn?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    OrderManager.removeItem(currentOrder, item);
                    dbHelper.saveOrUpdateOrder(currentOrder);
                    renderOrderItems();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void renderOrderItems() {
        containerOrderItems.removeAllViews();

        for (OrderItem item : currentOrder.getItems()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(16, 16, 16, 16);
            row.setBackgroundColor(getResources().getColor(R.color.white));
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.setMargins(0, 0, 0, 10);
            row.setLayoutParams(rowParams);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvName = new TextView(this);
            tvName.setText(item.getFood().getName());
            tvName.setTextSize(16);
            tvName.setTextColor(getResources().getColor(R.color.black));

            TextView tvSub = new TextView(this);
            tvSub.setText(OrderManager.formatCurrency(item.getSubTotal()));
            tvSub.setTextColor(getResources().getColor(R.color.text_secondary));

            info.addView(tvName);
            info.addView(tvSub);

            Button btnMinus = new Button(this);
            btnMinus.setText("-");
            btnMinus.setOnClickListener(v -> {
                if (item.getQuantity() <= 1) {
                    confirmRemove(item);
                    return;
                }
                OrderManager.decreaseQuantity(currentOrder, item);
                MainActivity.sharedOrder = currentOrder;
                dbHelper.saveOrUpdateOrder(currentOrder);
                renderOrderItems();
            });

            TextView tvQty = new TextView(this);
            tvQty.setText("  " + item.getQuantity() + "  ");
            tvQty.setTextSize(16);

            Button btnPlus = new Button(this);
            btnPlus.setText("+");
            btnPlus.setOnClickListener(v -> {
                OrderManager.increaseQuantity(item);
                MainActivity.sharedOrder = currentOrder;
                dbHelper.saveOrUpdateOrder(currentOrder);
                renderOrderItems();
            });

            Button btnDel = new Button(this);
            btnDel.setText("X");
            btnDel.setTextColor(getResources().getColor(R.color.danger_red));
            btnDel.setOnClickListener(v -> confirmRemove(item));

            row.addView(info);
            row.addView(btnMinus);
            row.addView(tvQty);
            row.addView(btnPlus);
            row.addView(btnDel);
            containerOrderItems.addView(row);
        }

        tvSubTotal.setText("Tạm tính: " + OrderManager.formatCurrency(OrderManager.calculateSubTotal(currentOrder)));
        tvServiceFee.setText("Phí phục vụ (5%): " + OrderManager.formatCurrency(OrderManager.calculateServiceFee(currentOrder)));
        tvDiscount.setText("Giảm giá (10% đơn từ 200k): -" + OrderManager.formatCurrency(OrderManager.calculateDiscount(currentOrder)));
        double missing = OrderManager.DISCOUNT_THRESHOLD - OrderManager.calculateSubTotal(currentOrder);
        if (missing > 0 && !currentOrder.getItems().isEmpty()) {
            tvDiscount.append("\nMua thêm " + OrderManager.formatCurrency(missing) + " để được giảm 10%");
        }
        tvFinalTotal.setText("Tổng cộng: " + OrderManager.formatCurrency(OrderManager.calculateFinalTotal(currentOrder)));
    }
}