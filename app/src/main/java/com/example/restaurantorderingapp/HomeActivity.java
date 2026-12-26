package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY = "EXTRA_CATEGORY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        root.addView(getLayoutInflater().inflate(R.layout.activity_home, root, false),
                new LinearLayout.LayoutParams(-1, 0, 1));
        Ui.button(root, "Lịch sử đặt món", () -> startActivity(new Intent(this, HistoryActivity.class)));
        setContentView(root);

        // Các danh mục có ảnh cuộn ngang
        View btnCatDimsum = findViewById(R.id.btnCatDimsum);
        View btnCatMain = findViewById(R.id.btnCatMain);
        View btnCatRice = findViewById(R.id.btnCatRice);
        View btnCatHotpot = findViewById(R.id.btnCatHotpot);
        View btnCatDrink = findViewById(R.id.btnCatDrink);

        // Các nút xem tất cả & thẻ món nổi bật
        View btnViewAll = findViewById(R.id.btnViewAll);
        View tvSeeAllCat = findViewById(R.id.tvSeeAllCat);
        View tvSeeAllFood = findViewById(R.id.tvSeeAllFood);
        View cardFood1 = findViewById(R.id.cardFood1);
        View cardFood2 = findViewById(R.id.cardFood2);

        btnCatDimsum.setOnClickListener(v -> openMenu("Khai vị & Dimsum"));
        btnCatMain.setOnClickListener(v -> openMenu("Món chính"));
        btnCatRice.setOnClickListener(v -> openMenu("Cơm – Mì – Cháo"));
        btnCatHotpot.setOnClickListener(v -> openMenu("Lẩu – Canh"));
        btnCatDrink.setOnClickListener(v -> openMenu("Đồ uống"));

        btnViewAll.setOnClickListener(v -> openMenu("Tất cả"));
        tvSeeAllCat.setOnClickListener(v -> openMenu("Tất cả"));
        tvSeeAllFood.setOnClickListener(v -> openMenu("Tất cả"));
        cardFood1.setOnClickListener(v -> openMenu("Khai vị & Dimsum"));
        cardFood2.setOnClickListener(v -> openMenu("Món chính"));
    }

    private void openMenu(String category) {
        Intent intent = new Intent(HomeActivity.this, MainActivity.class);
        intent.putExtra(EXTRA_CATEGORY, category);
        startActivity(intent);
    }
}