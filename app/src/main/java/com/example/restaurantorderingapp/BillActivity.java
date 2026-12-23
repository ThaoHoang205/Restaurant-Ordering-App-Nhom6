package com.example.restaurantorderingapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

import com.example.restaurantorderingapp.model.OrderItem;

public class BillActivity extends AppCompatActivity {

    private TableLayout tblBill;
    private TextView tvTotalAmount;
    private Button btnConfirmPay;
    private ArrayList<OrderItem> orderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill);

        tblBill = findViewById(R.id.tblBill);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        btnConfirmPay = findViewById(R.id.btnConfirmPay);

        if (getIntent() != null && getIntent().hasExtra("ORDER_LIST")) {
            orderList = (ArrayList<OrderItem>) getIntent().getSerializableExtra("ORDER_LIST");
        }

        renderBillTable();
    }

    private void renderBillTable() {
        if (orderList == null) return;
        for (OrderItem item : orderList) {
            TableRow row = new TableRow(this);
            row.setPadding(8, 8, 8, 8);

            TextView tvName = new TextView(this);
            tvName.setText(item.getFood().getName());

            TextView tvQty = new TextView(this);
            tvQty.setText(String.valueOf(item.getQuantity()));
            tvQty.setPadding(16, 0, 16, 0);

            double subtotal = item.getFood().getPrice() * item.getQuantity();
            TextView tvSub = new TextView(this);
            tvSub.setText(String.valueOf(subtotal));

            row.addView(tvName);
            row.addView(tvQty);
            row.addView(tvSub);
            tblBill.addView(row);
        }
    }
}