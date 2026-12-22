package com.example.restaurantorderingapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "restaurant_pos.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_FOODS = "foods";
    public static final String TABLE_ORDERS = "orders";
    public static final String TABLE_ORDER_ITEMS = "order_items";
    public static final String TABLE_DRAFT = "draft_order";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_FOODS + " (" +
                "id TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "price REAL NOT NULL, " +
                "is_available INTEGER DEFAULT 1)");

        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (" +
                "order_id TEXT PRIMARY KEY, " +
                "created_at INTEGER NOT NULL, " +
                "subtotal REAL NOT NULL, " +
                "discount REAL DEFAULT 0, " +
                "service_fee REAL DEFAULT 0, " +
                "total REAL NOT NULL, " +
                "is_completed INTEGER NOT NULL DEFAULT 1)");

        db.execSQL("CREATE TABLE " + TABLE_ORDER_ITEMS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id TEXT NOT NULL, " +
                "food_id TEXT NOT NULL, " +
                "food_name TEXT NOT NULL, " +
                "unit_price REAL NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "line_total REAL NOT NULL, " +
                "FOREIGN KEY(order_id) REFERENCES " + TABLE_ORDERS + "(order_id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_DRAFT + " (" +
                "id INTEGER PRIMARY KEY CHECK (id = 1), " +
                "order_id TEXT, " +
                "payload_json TEXT NOT NULL, " +
                "updated_at INTEGER NOT NULL)");
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOODS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DRAFT);
        onCreate(db);
    }
}
