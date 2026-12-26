package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.restaurantorderingapp.database.*;
import com.example.restaurantorderingapp.logic.OrderManager;
import com.example.restaurantorderingapp.model.*;

public class HistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        DatabaseHelper db = new DatabaseHelper(this);
        LinearLayout col = Ui.screen(this);
        java.util.ArrayList<Order> orders = db.getCompletedOrders();
        double sum = 0;
        for (Order o : orders) sum += OrderManager.calculateFinalTotal(o);
        Ui.text(col, orders.isEmpty() ? "Chưa có đơn nào." : orders.size() + " đơn gần nhất • " + OrderManager.formatCurrency(sum), 18);
        for (Order o : orders) {
            String when = o.getOrderId();
            try {
                when = new java.text.SimpleDateFormat("HH:mm dd/MM/yyyy", java.util.Locale.US)
                        .format(new java.util.Date(Long.parseLong(when.substring(4))));
            } catch (RuntimeException ignored) { }
            StringBuilder s = new StringBuilder(o.info() + "\nĐặt lúc " + when);
            for (OrderItem i : o.getItems()) s.append("\n• ").append(i.getFood().getName()).append(" x").append(i.getQuantity());
            s.append("\nTổng: ").append(OrderManager.formatCurrency(OrderManager.calculateFinalTotal(o)));
            Ui.text(col, s.toString(), 16);
            Ui.button(col, "Xem hóa đơn", () -> startActivity(new Intent(this, InvoiceActivity.class).putExtra(MainActivity.EXTRA_ORDER, o)));
            Ui.button(col, "Đặt lại đơn này", () -> {
                Order cart = Ui.cart(db);
                for (OrderItem i : o.getItems())
                    for (int n = 0; n < i.getQuantity(); n++) OrderManager.addFoodToOrder(cart, i.getFood());
                db.saveOrUpdateOrder(cart);
                startActivity(new Intent(this, OrderActivity.class));
            });
        }
    }
}
