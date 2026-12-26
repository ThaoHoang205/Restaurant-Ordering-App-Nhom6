package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.restaurantorderingapp.database.*;
import com.example.restaurantorderingapp.logic.OrderManager;
import com.example.restaurantorderingapp.model.*;

public class PaymentActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        DatabaseHelper db = new DatabaseHelper(this);
        Order order = Ui.cart(db);
        if (order.getItems().isEmpty() || order.getTableNumber() == 0) {
            finish();
            return;
        }
        double total = Math.round(OrderManager.calculateFinalTotal(order));
        LinearLayout col = Ui.screen(this);
        Ui.text(col, "Cần thanh toán: " + OrderManager.formatCurrency(total), 22);
        Ui.text(col, order.info(), 18);
        EditText cash = new EditText(this);
        cash.setId(android.R.id.input);
        cash.setHint("Tiền khách đưa (đ)");
        cash.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        cash.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(10)});
        col.addView(cash);
        Ui.button(col, "Đưa đúng số tiền", () -> cash.setText(String.valueOf((long) total)));
        Ui.button(col, getString(R.string.btn_checkout), () -> {
            String input = cash.getText().toString();
            if (input.isEmpty()) {
                cash.setError("Vui lòng nhập số tiền");
                return;
            }
            double paid = Double.parseDouble(input);
            if (paid < total) {
                cash.setError("Còn thiếu " + OrderManager.formatCurrency(total - paid));
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_checkout_title)
                    .setMessage("Tổng: " + OrderManager.formatCurrency(total) + "\nTiền thừa: " + OrderManager.formatCurrency(paid - total))
                    .setPositiveButton(R.string.btn_confirm, (d, w) -> {
                        order.setCompleted(true);
                        db.saveOrUpdateOrder(order);
                        MainActivity.sharedOrder = new Order("ORD-" + System.currentTimeMillis(), null, false);
                        startActivity(new Intent(this, InvoiceActivity.class).putExtra(MainActivity.EXTRA_ORDER, order));
                        finish();
                    })
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show();
        });
    }
}
