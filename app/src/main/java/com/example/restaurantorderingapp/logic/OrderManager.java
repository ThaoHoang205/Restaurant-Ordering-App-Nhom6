package com.example.restaurantorderingapp.logic;

import com.example.restaurantorderingapp.model.Food;
import com.example.restaurantorderingapp.model.Order;
import com.example.restaurantorderingapp.model.OrderItem;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class OrderManager {
    public static final double SERVICE_FEE_RATE = 0.05; // Phí phục vụ 5%
    public static final double DISCOUNT_THRESHOLD = 200000; // Giảm giá cho đơn >= 200k
    public static final double DISCOUNT_RATE = 0.10; // Giảm 10%

    public static final int MAX_QUANTITY = 99;

    // Thêm món vào đơn: nếu trùng mã món thì cộng dồn số lượng
    public static boolean addFoodToOrder(Order order, Food food) {
        if (order == null || food == null) return false;
        ArrayList<OrderItem> items = order.getItems();
        for (OrderItem item : items) {
            if (item.getFood().getId().equals(food.getId())) {
                if (item.getQuantity() >= MAX_QUANTITY) return false;
                item.setQuantity(item.getQuantity() + 1);
                return true;
            }
        }
        items.add(new OrderItem(food, 1));
        return true;
    }

    // Tăng số lượng
    public static void increaseQuantity(OrderItem item) {
        if (item != null && item.getQuantity() < MAX_QUANTITY) {
            item.setQuantity(item.getQuantity() + 1);
        }
    }

    // Giảm số lượng (nếu về 0 thì xóa khỏi đơn)
    public static void decreaseQuantity(Order order, OrderItem item) {
        if (order == null || item == null) return;
        if (item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
        } else {
            order.getItems().remove(item);
        }
    }

    // Xóa hẳn món khỏi đơn
    public static void removeItem(Order order, OrderItem item) {
        if (order != null && item != null) {
            order.getItems().remove(item);
        }
    }

    // Tính tạm tính (tổng thành tiền các món)
    public static double calculateSubTotal(Order order) {
        double sum = 0;
        if (order == null) return sum;
        for (OrderItem item : order.getItems()) {
            sum += item.getSubTotal();
        }
        return sum;
    }

    // Tính phí phục vụ
    public static double calculateServiceFee(Order order) {
        return calculateSubTotal(order) * SERVICE_FEE_RATE;
    }

    // Tính giảm giá
    public static double calculateDiscount(Order order) {
        double subTotal = calculateSubTotal(order);
        return (subTotal >= DISCOUNT_THRESHOLD) ? subTotal * DISCOUNT_RATE : 0;
    }

    // Tính tổng tiền thanh toán cuối cùng
    public static double calculateFinalTotal(Order order) {
        return calculateSubTotal(order) + calculateServiceFee(order) - calculateDiscount(order);
    }

    // Định dạng tiền tệ VNĐ
    public static String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        return formatter.format(Math.round(amount)) + " đ";
    }
}