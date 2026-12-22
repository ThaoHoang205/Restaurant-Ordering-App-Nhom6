package com.example.restaurantorderingapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.restaurantorderingapp.model.Food;

import java.util.ArrayList;
import java.util.List;

public class FoodDao {
    private final DatabaseHelper dbHelper;

    public FoodDao(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public void upsertFood(Food food) {
        if (food == null || food.getId() == null) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", food.getId());
        values.put("name", food.getName());
        values.put("price", food.getPrice());
        values.put("is_available", 1);
        db.insertWithOnConflict(DatabaseHelper.TABLE_FOODS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void seedDefaultFoodsIfEmpty() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_FOODS, null)) {
            if (c.moveToFirst() && c.getInt(0) > 0) return;
        }
        upsertFood(new Food("F01", "Phở bò tái", 55000));
        upsertFood(new Food("F02", "Cơm tấm sườn", 60000));
        upsertFood(new Food("F03", "Bún chả Hà Nội", 50000));
        upsertFood(new Food("F04", "Trà đào cam sả", 35000));
    }

    public List<Food> getAllFoods() {
        List<Food> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, name, price FROM " + DatabaseHelper.TABLE_FOODS +
                " WHERE is_available = 1 ORDER BY name ASC";
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c.moveToNext()) {
                result.add(new Food(c.getString(0), c.getString(1), c.getDouble(2)));
            }
        }
        return result;
    }

    public int deleteFood(String id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_FOODS, "id = ?", new String[]{id});
    }
}