package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

import com.example.restaurantorderingapp.model.OrderItem;

public class OrderActivity extends AppCompatActivity {

    private TableLayout tblSelectedItems;
    private Button btnBackToMenu, btnGoToBill;
    private ArrayList<OrderItem> orderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        tblSelectedItems = findViewById(R.id.tblSelectedItems);
        btnBackToMenu = findViewById(R.id.btnBackToMenu);
        btnGoToBill = findViewById(R.id.btnGoToBill);

        if (getIntent() != null && getIntent().hasExtra("ORDER_LIST")) {
            orderList = (ArrayList<OrderItem>) getIntent().getSerializableExtra("ORDER_LIST");
        }

        renderOrderTable();

        btnBackToMenu.setOnClickListener(v -> {
            Intent intent = new Intent(OrderActivity.this, MenuActivity.class);
            intent.putExtra("ORDER_LIST", orderList);
            startActivity(intent);
            finish();
        });

        btnGoToBill.setOnClickListener(v -> {
            Intent intent = new Intent(OrderActivity.this, BillActivity.class);
            intent.putExtra("ORDER_LIST", orderList);
            startActivity(intent);
        });
    }

    private void renderOrderTable() {
        if (orderList == null) return;
        for (OrderItem item : orderList) {
            TableRow row = new TableRow(this);
            row.setPadding(8, 8, 8, 8);

            TextView tvName = new TextView(this);
            tvName.setText(item.getFood().getName());

            TextView tvQty = new TextView(this);
            tvQty.setText(String.valueOf(item.getQuantity()));
            tvQty.setPadding(24, 0, 24, 0);

            TextView tvPrice = new TextView(this);
            tvPrice.setText(String.valueOf(item.getFood().getPrice()));

            row.addView(tvName);
            row.addView(tvQty);
            row.addView(tvPrice);
            tblSelectedItems.addView(row);
        }
    }
}