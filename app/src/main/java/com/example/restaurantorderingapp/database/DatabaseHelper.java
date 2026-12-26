package com.example.restaurantorderingapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.restaurantorderingapp.model.Food;
import com.example.restaurantorderingapp.model.Order;
import com.example.restaurantorderingapp.model.OrderItem;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "RestaurantOrdering.db";
    private static final int DATABASE_VERSION = 3;

    // Bảng thực đơn
    private static final String TABLE_FOODS = "foods";
    private static final String COL_FOOD_ID = "id";
    private static final String COL_FOOD_NAME = "name";
    private static final String COL_FOOD_PRICE = "price";

    // Bảng đơn hàng
    private static final String TABLE_ORDERS = "orders";
    private static final String COL_ORDER_ID = "order_id";
    private static final String COL_IS_COMPLETED = "is_completed"; // 0 = chưa hoàn tất, 1 = đã thanh toán

    // Bảng chi tiết đơn hàng
    private static final String TABLE_ORDER_ITEMS = "order_items";
    private static final String COL_ITEM_ID = "item_id";
    private static final String COL_ITEM_ORDER_ID = "order_id";
    private static final String COL_ITEM_FOOD_ID = "food_id";
    private static final String COL_ITEM_QUANTITY = "quantity";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Tạo bảng foods
        String createFoodsTable = "CREATE TABLE " + TABLE_FOODS + " (" +
                COL_FOOD_ID + " TEXT PRIMARY KEY, " +
                COL_FOOD_NAME + " TEXT NOT NULL, " +
                COL_FOOD_PRICE + " REAL NOT NULL)";
        db.execSQL(createFoodsTable);

        // 2. Tạo bảng orders
        String createOrdersTable = "CREATE TABLE " + TABLE_ORDERS + " (" +
                COL_ORDER_ID + " TEXT PRIMARY KEY, " +
                COL_IS_COMPLETED + " INTEGER NOT NULL DEFAULT 0, " +
                "table_number INTEGER NOT NULL DEFAULT 0, note TEXT NOT NULL DEFAULT '')";
        db.execSQL(createOrdersTable);

        // 3. Tạo bảng order_items
        String createOrderItemsTable = "CREATE TABLE " + TABLE_ORDER_ITEMS + " (" +
                COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ITEM_ORDER_ID + " TEXT NOT NULL, " +
                COL_ITEM_FOOD_ID + " TEXT NOT NULL, " +
                COL_ITEM_QUANTITY + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_ITEM_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + COL_ORDER_ID + "), " +
                "FOREIGN KEY(" + COL_ITEM_FOOD_ID + ") REFERENCES " + TABLE_FOODS + "(" + COL_FOOD_ID + "))";
        db.execSQL(createOrderItemsTable);

        // Thêm sẵn dữ liệu mẫu thực đơn lần đầu cài app
        insertSampleFoods(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Nâng cấp mà không xóa lịch sử đơn
        if (oldVersion < 2) insertSampleFoods(db);
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN table_number INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN note TEXT NOT NULL DEFAULT ''");
        }
    }

    private void insertSampleFoods(SQLiteDatabase db) {
        addFoodInternal(db, new Food("F1", "Há cảo tôm tươi", 55000));
        addFoodInternal(db, new Food("F2", "Há cảo chay", 45000));
        addFoodInternal(db, new Food("F3", "Há cảo cá hồi", 70000));
        addFoodInternal(db, new Food("F4", "Há cảo trứng cá", 75000));
        addFoodInternal(db, new Food("F5", "Heo quay", 180000));
        addFoodInternal(db, new Food("F6", "Vịt quay", 220000));
        addFoodInternal(db, new Food("F7", "Vịt om", 210000));
        addFoodInternal(db, new Food("F8", "Cải xào", 45000));
        addFoodInternal(db, new Food("F9", "Trứng cuộn", 40000));
        addFoodInternal(db, new Food("F10", "Cơm trắng", 20000));
        addFoodInternal(db, new Food("F11", "Mì xào thập cẩm", 65000));
        addFoodInternal(db, new Food("F12", "Cháo", 45000));
        addFoodInternal(db, new Food("F13", "Nước cam", 35000));
        addFoodInternal(db, new Food("F14", "Nước chanh leo", 30000));
        addFoodInternal(db, new Food("F15", "Nước táo", 35000));
    }

    private void addFoodInternal(SQLiteDatabase db, Food food) {
        ContentValues values = new ContentValues();
        values.put(COL_FOOD_ID, food.getId());
        values.put(COL_FOOD_NAME, food.getName());
        values.put(COL_FOOD_PRICE, food.getPrice());
        db.insertWithOnConflict(TABLE_FOODS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // Lấy toàn bộ thực đơn
    public ArrayList<Food> getAllFoods() {
        ArrayList<Food> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FOODS, null);

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FOOD_PRICE));
                list.add(new Food(id, name, price));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Lưu hoặc cập nhật một đơn hàng (bao gồm cả danh sách món bên trong)
    public void saveOrUpdateOrder(Order order) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues orderValues = new ContentValues();
            orderValues.put(COL_ORDER_ID, order.getOrderId());
            orderValues.put(COL_IS_COMPLETED, order.isCompleted() ? 1 : 0);
            orderValues.put("table_number", order.getTableNumber());
            orderValues.put("note", order.getNote());
            db.insertWithOnConflict(TABLE_ORDERS, null, orderValues, SQLiteDatabase.CONFLICT_REPLACE);

            // Xóa chi tiết món cũ của đơn này rồi lưu lại danh sách mới
            db.delete(TABLE_ORDER_ITEMS, COL_ITEM_ORDER_ID + " = ?", new String[]{order.getOrderId()});

            for (OrderItem item : order.getItems()) {
                ContentValues itemValues = new ContentValues();
                itemValues.put(COL_ITEM_ORDER_ID, order.getOrderId());
                itemValues.put(COL_ITEM_FOOD_ID, item.getFood().getId());
                itemValues.put(COL_ITEM_QUANTITY, item.getQuantity());
                db.insert(TABLE_ORDER_ITEMS, null, itemValues);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // Đánh dấu đơn hàng đã hoàn tất thanh toán
    public void markOrderCompleted(String orderId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_COMPLETED, 1);
        db.update(TABLE_ORDERS, values, COL_ORDER_ID + " = ?", new String[]{orderId});
    }

    // Khôi phục đơn hàng chưa hoàn tất (is_completed = 0) gần nhất khi mở lại app
    public Order getUnfinishedOrder() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor orderCursor = db.query(
                TABLE_ORDERS,
                null,
                COL_IS_COMPLETED + " = ?",
                new String[]{"0"},
                null,
                null,
                "rowid DESC",
                "1"
        );

        Order order = null;
        if (orderCursor.moveToFirst()) {
            String orderId = orderCursor.getString(orderCursor.getColumnIndexOrThrow(COL_ORDER_ID));
            ArrayList<OrderItem> items = getOrderItemsByOrderId(orderId);
            order = new Order(orderId, items, false);
            readDetails(orderCursor, order);
        }
        orderCursor.close();
        return order;
    }

    // Lịch sử: 20 đơn đã thanh toán gần nhất
    public ArrayList<Order> getCompletedOrders() {
        ArrayList<Order> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_ORDERS +
                " WHERE " + COL_IS_COMPLETED + " = 1 ORDER BY rowid DESC LIMIT 20", null);
        while (c.moveToNext()) {
            String id = c.getString(c.getColumnIndexOrThrow(COL_ORDER_ID));
            Order order = new Order(id, getOrderItemsByOrderId(id), true);
            readDetails(c, order);
            list.add(order);
        }
        c.close();
        return list;
    }

    private void readDetails(Cursor c, Order order) {
        order.setTableNumber(c.getInt(c.getColumnIndexOrThrow("table_number")));
        order.setNote(c.getString(c.getColumnIndexOrThrow("note")));
    }

    // Lấy danh sách món của một đơn hàng
    public ArrayList<OrderItem> getOrderItemsByOrderId(String orderId) {
        ArrayList<OrderItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT f." + COL_FOOD_ID + ", f." + COL_FOOD_NAME + ", f." + COL_FOOD_PRICE + ", oi." + COL_ITEM_QUANTITY +
                " FROM " + TABLE_ORDER_ITEMS + " oi " +
                " INNER JOIN " + TABLE_FOODS + " f ON oi." + COL_ITEM_FOOD_ID + " = f." + COL_FOOD_ID +
                " WHERE oi." + COL_ITEM_ORDER_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{orderId});
        if (cursor.moveToFirst()) {
            do {
                String foodId = cursor.getString(0);
                String foodName = cursor.getString(1);
                double foodPrice = cursor.getDouble(2);
                int quantity = cursor.getInt(3);

                Food food = new Food(foodId, foodName, foodPrice);
                items.add(new OrderItem(food, quantity));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }
}