package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.restaurantorderingapp.database.*;
import com.example.restaurantorderingapp.logic.OrderManager;
import com.example.restaurantorderingapp.model.*;

public class FoodDetailActivity extends AppCompatActivity {
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) quantity = state.getInt("quantity", 1);
        Food food = (Food) getIntent().getSerializableExtra("food");
        DatabaseHelper db = new DatabaseHelper(this);
        LinearLayout col = Ui.screen(this);
        ImageView image = new ImageView(this);
        image.setImageResource(getIntent().getIntExtra("image", 0));
        image.setAdjustViewBounds(true);
        col.addView(image);
        Ui.text(col, food.getName(), 26);
        Ui.text(col, OrderManager.formatCurrency(food.getPrice()), 20);
        TextView count = Ui.text(col, "Số lượng: " + quantity, 18);
        Ui.button(col, "+", () -> count.setText("Số lượng: " + (quantity = Math.min(quantity + 1, OrderManager.MAX_QUANTITY))));
        Ui.button(col, "−", () -> count.setText("Số lượng: " + (quantity = Math.max(quantity - 1, 1))));
        Ui.button(col, "Thêm vào đơn", () -> {
            Order cart = Ui.cart(db);
            for (int n = 0; n < quantity; n++) OrderManager.addFoodToOrder(cart, food);
            db.saveOrUpdateOrder(cart);
            finish();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("quantity", quantity);
    }
}
