package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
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

    // Biến static giữ giỏ hàng dùng chung cho toàn app (không bị mất khi Back)
    public static Order sharedOrder = null;

    private DatabaseHelper dbHelper;
    private Order currentOrder;
    private LinearLayout containerMenu;
    private Button btnViewOrder;
    private TextView tvMenuTitle;
    private String selectedCategory = "Tất cả";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // Nếu chưa có giỏ hàng dùng chung thì mới khôi phục từ SQLite/Bundle, có rồi thì giữ nguyên
        if (sharedOrder == null) {
            Order saved = OrderStateHelper.restoreOrder(savedInstanceState, dbHelper);
            if (saved != null) {
                sharedOrder = saved;
            } else {
                sharedOrder = new Order("ORD-" + System.currentTimeMillis(), null, false);
            }
        }
        currentOrder = sharedOrder;

        containerMenu = findViewById(R.id.containerMenu);
        btnViewOrder = findViewById(R.id.btnViewOrder);
        tvMenuTitle = findViewById(R.id.tvMenuTitle);

        // Nhận danh mục được truyền từ HomeActivity
        String catFromIntent = getIntent().getStringExtra(HomeActivity.EXTRA_CATEGORY);
        if (catFromIntent != null && !catFromIntent.isEmpty()) {
            selectedCategory = catFromIntent;
        }
        if (tvMenuTitle != null) {
            tvMenuTitle.setText(selectedCategory.equals("Tất cả") ? "TẤT CẢ MÓN ĂN" : selectedCategory.toUpperCase());
        }

        ((android.widget.EditText) findViewById(R.id.edtSearch)).addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable s) {
                query = s.toString().trim();
                loadMenuItems();
            }
        });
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

        Button btnBackHome = findViewById(R.id.btnBackHome);
        btnBackHome.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Luôn đồng bộ từ sharedOrder, KHÔNG tạo Order rỗng đè lên nữa
        if (sharedOrder != null) {
            currentOrder = sharedOrder;
        }
        loadMenuItems();
        updateOrderButtonText();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        OrderStateHelper.saveOrderToBundle(outState, currentOrder);
    }

    private String query = "";

    // Bỏ dấu để gõ "ha cao" vẫn tìm được "Há cảo"
    private static String plain(String s) {
        return java.text.Normalizer.normalize(s.toLowerCase(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd');
    }

    private void loadMenuItems() {
        containerMenu.removeAllViews();
        ArrayList<Food> foods = getMenuFoodsByCategory(selectedCategory);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Food food : foods) {
            if (!plain(food.getName()).contains(plain(query))) continue;
            View itemView = inflater.inflate(R.layout.item_food, containerMenu, false);

            ImageView imgFood = itemView.findViewById(R.id.imgFood);
            TextView tvFoodName = itemView.findViewById(R.id.tvFoodName);
            TextView tvFoodPrice = itemView.findViewById(R.id.tvFoodPrice);
            Button btnAddFood = itemView.findViewById(R.id.btnAddFood);

            imgFood.setImageResource(getImageResByName(food.getName()));
            tvFoodName.setText(food.getName());
            tvFoodPrice.setText(OrderManager.formatCurrency(food.getPrice()));
            for (OrderItem i : currentOrder.getItems()) {
                if (i.getFood().getId().equals(food.getId())) tvFoodPrice.append("  •  Đã chọn: " + i.getQuantity());
            }

            btnAddFood.setOnClickListener(v -> {
                if (!OrderManager.addFoodToOrder(currentOrder, food)) {
                    Toast.makeText(this, "Tối đa 99 phần mỗi món", Toast.LENGTH_SHORT).show();
                    return;
                }
                sharedOrder = currentOrder;
                dbHelper.saveOrUpdateOrder(currentOrder);
                updateOrderButtonText();
                loadMenuItems();
                Toast.makeText(this, "Đã thêm " + food.getName(), Toast.LENGTH_SHORT).show();
            });

            itemView.setOnClickListener(v -> startActivity(new Intent(this, FoodDetailActivity.class)
                    .putExtra("food", food).putExtra("image", getImageResByName(food.getName()))));
            containerMenu.addView(itemView);
        }
    }

    // Danh sách 15 món chuẩn khớp 100% với ảnh trong res/drawable
    private ArrayList<Food> getMenuFoodsByCategory(String category) {
        ArrayList<Food> list = new ArrayList<>();

        boolean showAll = category == null || category.equals("Tất cả");

        // 1. Khai vị & Dimsum
        if (showAll || category.equals("Khai vị & Dimsum")) {
            list.add(new Food("F1", "Há cảo tôm tươi", 55000));
            list.add(new Food("F2", "Há cảo chay", 45000));
            list.add(new Food("F3", "Há cảo cá hồi", 70000));
            list.add(new Food("F4", "Há cảo trứng cá", 75000));
        }

        // 2. Món chính
        if (showAll || category.equals("Món chính")) {
            list.add(new Food("F5", "Heo quay", 180000));
            list.add(new Food("F6", "Vịt quay", 220000));
            list.add(new Food("F7", "Vịt om", 210000));
            list.add(new Food("F8", "Cải xào", 45000));
            list.add(new Food("F9", "Trứng cuộn", 40000));
        }

        // 3. Cơm – Mì – Cháo
        if (showAll || category.equals("Cơm – Mì – Cháo")) {
            list.add(new Food("F10", "Cơm trắng", 20000));
            list.add(new Food("F11", "Mì xào thập cẩm", 65000));
            list.add(new Food("F12", "Cháo", 45000));
        }

        // 4. Lẩu – Canh (tạm hiển thị món Vịt om)
        if (category.equals("Lẩu – Canh")) {
            list.add(new Food("F7", "Vịt om", 210000));
        }

        // 5. Đồ uống
        if (showAll || category.equals("Đồ uống")) {
            list.add(new Food("F13", "Nước cam", 35000));
            list.add(new Food("F14", "Nước chanh leo", 30000));
            list.add(new Food("F15", "Nước táo", 35000));
        }

        return list;
    }

    // Tự động gán đúng ảnh theo tên món
    private int getImageResByName(String foodName) {
        if (foodName == null) return R.drawable.ha_cao_tom_tuoi;
        String name = foodName.toLowerCase();

        if (name.contains("tôm tươi")) return R.drawable.ha_cao_tom_tuoi;
        if (name.contains("chay")) return R.drawable.ha_cao_chay;
        if (name.contains("cá hồi")) return R.drawable.ha_cao_ca_hoi;
        if (name.contains("trứng cá")) return R.drawable.ha_cao_trung_ca;
        if (name.contains("heo quay")) return R.drawable.heo_quay;
        if (name.contains("vịt quay")) return R.drawable.vit_quay;
        if (name.contains("vịt om")) return R.drawable.vit_om;
        if (name.contains("cải xào")) return R.drawable.cai_xao;
        if (name.contains("trứng cuộn")) return R.drawable.trung_cuon;
        if (name.contains("cơm")) return R.drawable.com_trang;
        if (name.contains("mì xào")) return R.drawable.mi_xao_thap_cam;
        if (name.contains("cháo")) return R.drawable.chao;
        if (name.contains("nước cam")) return R.drawable.nuoc_cam;
        if (name.contains("chanh leo")) return R.drawable.nuoc_chanh_leo;
        if (name.contains("nước táo")) return R.drawable.nuoc_tao;

        return R.drawable.ha_cao_tom_tuoi;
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
            currentOrder.setTableNumber(0);
            currentOrder.setNote("");
            loadMenuItems();
            sharedOrder = currentOrder;
            dbHelper.saveOrUpdateOrder(currentOrder);
            updateOrderButtonText();
            Toast.makeText(this, "Đã làm mới đơn hàng", Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == R.id.menu_go_order) {
            btnViewOrder.performClick();
            return true;
        }
        if (item.getItemId() == R.id.menu_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
