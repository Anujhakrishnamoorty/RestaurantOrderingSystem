package restaurant.system.dao;


import restaurant.databaseconnector.*;
import restaurant.system.dao.OrderDao;
import restaurant.system.model.Order;
import restaurant.system.model.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class OrderServiceDao {
    private static OrderDao orderDao = new OrderDao();
    private static PaymentDao paymentDao = new PaymentDao();
    public static boolean placeOrder(int customerId, List<OrderItem> items, String notes, String status) {
        double total = calculateTotal(items);
        
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setTotal(total);
        order.setNotes(notes);
        order.setStatus(status);
        
        boolean orderSuccess = orderDao.createOrder(order, items);
        
        if (orderSuccess && "paid".equals(status)) {
            return paymentDao.recordPayment(customerId, total, "completed");
        }
        return orderSuccess;
    }
    private static double calculateTotal(List<OrderItem> items) {
        return items.stream()
            .mapToDouble(item -> item.getPriceAtOrder() * item.getQuantity())
            .sum() * 1.1; // Including 10% tax
    }

    public double getTotalSalesForDate(String date) {
        return orderDao.getTotalSalesForDate(date);
    }

    public double getTotalSalesForMonth(String month) {
        return orderDao.getTotalSalesForMonth(month);
    }

	public List<Order> getOrdersByCustomer(int id) {
		
		return null;
	}
	public List<OrderItem> getOrderItems(int orderId) {
	    return orderDao.getOrderItems(orderId);
	}

	 public boolean updateOrderStatus(int orderId, String status) {
		 return orderDao.updateOrderStatus(orderId,status);
	 }
	

    public double getTotalSalesForDate1(String date) {
        return orderDao.getTotalSalesForDate(date);
    }

    public double getTotalSalesForMonth1(String month) {
        return orderDao.getTotalSalesForMonth(month);
    }

    public List<Order> getDailyOrders(String date) {
        return orderDao.getDailyOrders(date);
    }

    public List<Order> getMonthlyOrders(String month) {
        return orderDao.getMonthlyOrders(month);
    }
}
	 