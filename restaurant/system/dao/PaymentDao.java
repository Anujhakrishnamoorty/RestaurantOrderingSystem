package restaurant.system.dao;



import restaurant.databaseconnector.DatabaseConnector;
import java.sql.*;


public class PaymentDao {
    public boolean recordPayment(int userId, double amount, String status) {
        String sql = "INSERT INTO payments (user_id, amount, status, payment_date) VALUES (?, ?, ?, NOW())";
        try (Connection connection = DatabaseConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDouble(2, amount);
            statement.setString(3, status);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error recording payment: " + e.getMessage());
            return false;
        }
    }
    public boolean recordPayment1(int userId, double amount, String status) {
        String sql = "INSERT INTO payments (user_id, amount, status, payment_date) VALUES (?, ?, ?, NOW())";
        
		return false;
    }
}