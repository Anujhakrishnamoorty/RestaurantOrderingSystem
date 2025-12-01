package restaurant.system.dao;



import restaurant.databaseconnector.*;
import restaurant.system.model.Order;
import restaurant.system.model.OrderItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {
 public boolean createOrder(Order order, List<OrderItem> items) {
     Connection connection = null;
     try {
         connection = DatabaseConnector.getConnection();
         connection.setAutoCommit(false); // Start transaction

         // 1. Insert the order
         String orderSql = "INSERT INTO orders (customer_id, total, notes) VALUES (?, ?, ?)";
         PreparedStatement orderStmt = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
         orderStmt.setInt(1, order.getCustomerId());
         orderStmt.setDouble(2, order.getTotal());
         orderStmt.setString(3, order.getNotes());
         
         int affectedRows = orderStmt.executeUpdate();
         if (affectedRows == 0) {
             throw new SQLException("Creating order failed, no rows affected.");
         }

         // Get the generated order ID
         int orderId;
         try (ResultSet generatedKeys = orderStmt.getGeneratedKeys()) {
             if (generatedKeys.next()) {
                 orderId = generatedKeys.getInt(1);
             } else {
                 throw new SQLException("Creating order failed, no ID obtained.");
             }
         }

         // 2. Insert all order items
         String itemSql = "INSERT INTO order_items (order_id, menu_item_id, quantity, price_at_order) VALUES (?, ?, ?, ?)";
         PreparedStatement itemStmt = connection.prepareStatement(itemSql);
         
         for (OrderItem item : items) {
             itemStmt.setInt(1, orderId);
             itemStmt.setInt(2, item.getMenuItemId());
             itemStmt.setInt(3, item.getQuantity());
             itemStmt.setDouble(4, item.getPriceAtOrder());
             itemStmt.addBatch();
         }
         
         itemStmt.executeBatch();
         connection.commit();
         return true;
     } catch (SQLException e) {
         try {
             if (connection != null) {
                 connection.rollback();
             }
         } catch (SQLException ex) {
             System.err.println("Error during rollback: " + ex.getMessage());
         }
         System.err.println("Error creating order: " + e.getMessage());
         return false;
     } finally {
         DatabaseConnector.closeConnection(connection);
     }
 }

 public boolean updateOrderStatus(int orderId, String status) {
	 String sql = "UPDATE orders SET status = ? WHERE id = ?";
     try (Connection connection = DatabaseConnector.getConnection();
          PreparedStatement statement = connection.prepareStatement(sql)) {
         statement.setString(1, status);
         statement.setInt(2, orderId);
         return statement.executeUpdate() > 0;
     } catch (SQLException e) {
         System.err.println("Error updating order status: " + e.getMessage());
         return false;
     }
 }

 public double getTotalSalesForDate(String date) {
     String sql = "SELECT SUM(total) FROM orders WHERE status = 'pending' AND DATE(created_at) = ?";
     try (Connection connection = DatabaseConnector.getConnection();
          PreparedStatement statement = connection.prepareStatement(sql)) {
         statement.setString(1, date);
         ResultSet result = statement.executeQuery();
         if (result.next()) {
             return result.getDouble(1);
         }
     } catch (SQLException e) {
         System.err.println("Error getting daily sales: " + e.getMessage());
     }
     return 0.0;
 }

 public double getTotalSalesForMonth(String month) {
     String sql = "SELECT SUM(total) FROM orders WHERE status = 'paid' AND DATE_FORMAT(created_at, '%Y-%m') = ?";
     try (Connection connection = DatabaseConnector.getConnection();
          PreparedStatement statement = connection.prepareStatement(sql)) {
         statement.setString(1, month);
         ResultSet result = statement.executeQuery();
         if (result.next()) {
             return result.getDouble(1);
         }
     } catch (SQLException e) {
         System.err.println("Error getting monthly sales: " + e.getMessage());
     }
     return 0.0;
 }
 public double getTotalSalesForDate1(String date) {
	    String sql = "SELECT SUM(total) FROM orders WHERE status = 'paid' AND DATE(created_at) = ?";
	    try (Connection connection = DatabaseConnector.getConnection();
	         PreparedStatement statement = connection.prepareStatement(sql)) {
	        statement.setString(1, date);
	        ResultSet result = statement.executeQuery();
	        if (result.next()) {
	            return result.getDouble(1);
	        }
	    } catch (SQLException e) {
	        System.err.println("Error getting daily sales: " + e.getMessage());
	    }
	    return 0.0;
	}

	public double getTotalSalesForMonth1(String month) {
	    String sql = "SELECT SUM(total) FROM orders WHERE status = 'paid' AND DATE_FORMAT(created_at, '%Y-%m') = ?";
	    try (Connection connection = DatabaseConnector.getConnection();
	         PreparedStatement statement = connection.prepareStatement(sql)) {
	        statement.setString(1, month);
	        ResultSet result = statement.executeQuery();
	        if (result.next()) {
	            return result.getDouble(1);
	        }
	    } catch (SQLException e) {
	        System.err.println("Error getting monthly sales: " + e.getMessage());
	    }
	    return 0.0;
	}
 // Modify the existing createOrder method to handle stock updates
 public boolean createOrder1(Order order, List<OrderItem> items) {
     Connection connection = null;
     try {
         connection = DatabaseConnector.getConnection();
         connection.setAutoCommit(false); // Start transaction

         // 1. First check stock availability
         MenuItemDao menuItemDao = new MenuItemDao();
         for (OrderItem item : items) {
             int currentStock = menuItemDao.getMenuItemStock(item.getMenuItemId());
             if (currentStock < item.getQuantity()) {
                 throw new SQLException("Insufficient stock for item ID: " + item.getMenuItemId());
             }
         }

       
         String orderSql = "INSERT INTO orders (customer_id, total, notes, status) VALUES (?, ?, ?, ?)";
        
         for (OrderItem item : items) {
             if (!menuItemDao.updateMenuItemStock(item.getMenuItemId(), -item.getQuantity())) {
                 throw new SQLException("Failed to update stock for item ID: " + item.getMenuItemId());
             }
         }

         connection.commit();
         return true;
     } catch (SQLException e) {
         // ... (existing error handling)
     } finally {
         DatabaseConnector.closeConnection(connection);
     }
	 return false;
 }

 public List<Order> getOrdersByCustomer(int customerId) {
     List<Order> orders = new ArrayList<>();
     String sql = "SELECT * FROM orders WHERE customer_id = ?";
     Connection connection = null;
     
     try {
         connection = DatabaseConnector.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         statement.setInt(1, customerId);
         
         ResultSet result = statement.executeQuery();
         
         while (result.next()) {
             Order order = new Order(
                 result.getInt("id"),
                 result.getInt("customer_id"),
                 result.getObject("staff_id") != null ? result.getInt("staff_id") : null,
                 result.getString("status"),
                 result.getDouble("total"),
                 result.getTimestamp("created_at"),
                 result.getString("notes")
             );
             orders.add(order);
         }
     } catch (SQLException e) {
         System.err.println("Error getting orders: " + e.getMessage());
     } finally {
         DatabaseConnector.closeConnection(connection);
     }
     return orders;
     
 }
 
	    public List<Order> getDailyOrders(String date) {
	        List<Order> orders = new ArrayList<>();
	        String sql = "SELECT * FROM payments WHERE status = 'completed' AND DATE(payment_date) = ?";
	        try (Connection connection = DatabaseConnector.getConnection();
	             PreparedStatement statement = connection.prepareStatement(sql)) {
	            statement.setString(1, date);
	            ResultSet result = statement.executeQuery();
	            while (result.next()) {
	                orders.add(new Order(
	                    result.getInt("id"),
	                    result.getInt("user_id"),
	                    result.getString("status"),
	                    result.getDouble("amount"),
	                    result.getTimestamp("payment_date")
	                   
	                ));
	            }
	        } catch (SQLException e) {
	            System.err.println("Error getting daily orders: " + e.getMessage());
	        }
	        return orders;
	    }

	    public List<Order> getMonthlyOrders(String month) {
	        List<Order> orders = new ArrayList<>();
	        String sql = "SELECT * FROM payments WHERE status = 'completed' AND DATE_FORMAT(payment_date, '%Y-%m') = ?";
	        try (Connection connection = DatabaseConnector.getConnection();
	             PreparedStatement statement = connection.prepareStatement(sql)) {
	            statement.setString(1, month);
	            ResultSet result = statement.executeQuery();
	            while (result.next()) {
	                orders.add(new Order(
	                    result.getInt("id"),
	                    result.getInt("user_id"),
	                    result.getString("status"),
	                    result.getDouble("amount"),
	                    result.getTimestamp("payment_date")
	                   
	                ));
	            }
	        } catch (SQLException e) {
	            System.err.println("Error getting monthly orders: " + e.getMessage());
	        }
	        return orders;
	    }

		public List<OrderItem> getOrderItems(int orderId) {
			
			return null;
		}
	
}