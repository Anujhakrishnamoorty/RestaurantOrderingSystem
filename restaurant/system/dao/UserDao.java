package restaurant.system.dao;



import restaurant.databaseconnector.DatabaseConnector;
import restaurant.system.model.User;
import java.sql.*;

public class UserDao {
   
    public User getUserByCredentials(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        Connection connection = null;
       
        try {
            connection = DatabaseConnector.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, username);
            statement.setString(2, password);
           
            ResultSet result = statement.executeQuery();
           
            if (result.next()) {
                return new User(
                    result.getInt("id"),
                    result.getString("username"),
                    result.getString("password"),
                    result.getString("role"),
                    result.getString("full_name"),
                    result.getString("email"),
                    result.getString("phone")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error getting user: " + e.getMessage());
        } finally {
            DatabaseConnector.closeConnection(connection);
        }
        return null;
    }

    // Add a new user (for registration)
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, role, full_name, email, phone) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = null;
       
        try {
            connection = DatabaseConnector.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setString(3, user.getRole());
            statement.setString(4, user.getFullName());
            statement.setString(5, user.getEmail());
            statement.setString(6, user.getPhone());
           
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
            return false;
        } finally {
            DatabaseConnector.closeConnection(connection);
        }
    }
}
