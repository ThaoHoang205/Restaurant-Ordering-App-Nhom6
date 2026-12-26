package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.restaurantorderingapp.logic.OrderManager;
import com.example.restaurantorderingapp.model.Order;
import com.example.restaurantorderingapp.model.OrderItem;

public class InvoiceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice);

        Order order = (Order) getIntent().getSerializableExtra(MainActivity.EXTRA_ORDER);
        TextView tvOrderId = findViewById(R.id.tvOrderId);
        TableLayout tableInvoice = findViewById(R.id.tableInvoice);
        TextView tvInvoiceSummary = findViewById(R.id.tvInvoiceSummary);
        Button btnBackHome = findViewById(R.id.btnBackHome);

        if (order != null) {
            tvOrderId.setText("Mã đơn: " + order.getOrderId() + "\n" + order.info());
            for (OrderItem item : order.getItems()) {
                TableRow row = new TableRow(this);
                row.setPadding(8, 12, 8, 12);

                TextView tvName = new TextView(this);
                tvName.setText(item.getFood().getName());

                TextView tvQty = new TextView(this);
                tvQty.setText(String.valueOf(item.getQuantity()));
                tvQty.setPadding(24, 0, 24, 0);

                TextView tvSub = new TextView(this);
                tvSub.setText(OrderManager.formatCurrency(item.getSubTotal()));

                row.addView(tvName);
                row.addView(tvQty);
                row.addView(tvSub);
                tableInvoice.addView(row);
            }

            String summary = "Tạm tính: " + OrderManager.formatCurrency(OrderManager.calculateSubTotal(order)) +
                    "\nPhí phục vụ (5%): " + OrderManager.formatCurrency(OrderManager.calculateServiceFee(order)) +
                    "\nGiảm giá: -" + OrderManager.formatCurrency(OrderManager.calculateDiscount(order)) +
                    "\nTỔNG THANH TOÁN: " + OrderManager.formatCurrency(OrderManager.calculateFinalTotal(order));
            tvInvoiceSummary.setText(summary);
        }

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}