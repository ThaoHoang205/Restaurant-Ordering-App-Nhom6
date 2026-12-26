package com.example.restaurantorderingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.restaurantorderingapp.database.*;
import com.example.restaurantorderingapp.logic.OrderManager;
import com.example.restaurantorderingapp.model.*;

class Ui {
    static LinearLayout screen(AppCompatActivity a) {
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(40, 40, 40, 40);
        ScrollView scroll = new ScrollView(a);
        scroll.setFitsSystemWindows(true);
        scroll.addView(col);
        a.setContentView(scroll);
        return col;
    }
    static TextView text(LinearLayout p, String s, int size) {
        TextView t = new TextView(p.getContext());
        t.setText(s);
        t.setTextSize(size);
        t.setPadding(0, 12, 0, 12);
        p.addView(t);
        return t;
    }
    static Button button(LinearLayout p, String s, Runnable action) {
        Button b = new Button(p.getContext());
        b.setText(s);
        b.setOnClickListener(v -> action.run());
        p.addView(b);
        return b;
    }
    static Order cart(DatabaseHelper db) {
        if (MainActivity.sharedOrder == null) MainActivity.sharedOrder = OrderStateHelper.restoreOrder(null, db);
        return MainActivity.sharedOrder;
    }
}
