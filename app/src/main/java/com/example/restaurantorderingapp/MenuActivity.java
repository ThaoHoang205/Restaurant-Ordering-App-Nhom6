package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

import com.example.restaurantorderingapp.model.OrderItem;

public class MenuActivity extends AppCompatActivity {

    private ListView lvMenu;
    private Button btnGoToOrder;
    private ArrayList<OrderItem> currentOrderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        lvMenu = findViewById(R.id.lvMenu);
        btnGoToOrder = findViewById(R.id.btnGoToOrder);

        if (getIntent() != null && getIntent().hasExtra("ORDER_LIST")) {
            currentOrderList = (ArrayList<OrderItem>) getIntent().getSerializableExtra("ORDER_LIST");
        }

        btnGoToOrder.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, OrderActivity.class);
            intent.putExtra("ORDER_LIST", currentOrderList);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_history) {
            Toast.makeText(this, "Mở lịch sử đơn hàng", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_reset) {
            currentOrderList.clear();
            Toast.makeText(this, "Đã làm mới đơn hàng!", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}