package restaurant.system.dao;


import restaurant.databaseconnector.DatabaseConnector;
import restaurant.system.model.MenuItem;

import restaurant.system.model.MenuItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDao {
   
    // Get all menu items
    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE available = TRUE";
        Connection connection = null;
       
        try {
            connection = DatabaseConnector.getConnection();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(sql);
           
            while (result.next()) {
                items.add(new MenuItem(
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("description"),
                    result.getDouble("price"),
                    result.getString("category"),
                    result.getBoolean("available"),
                    result.getInt("stock")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting menu items: " + e.getMessage());
        } finally {
            DatabaseConnector.closeConnection(connection);
        }
        return items;
    }

 
    public List<MenuItem> getItemsByCategory(String category) {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE category = ? AND available = TRUE";
        Connection connection = null;
       
        try {
            connection = DatabaseConnector.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, category);
            ResultSet result = statement.executeQuery();
           
            while (result.next()) {
                items.add(new MenuItem(
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("description"),
                    result.getDouble("price"),
                    result.getString("category"),
                    result.getBoolean("available"),
                    result.getInt("stock")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting items by category: " + e.getMessage());
        } finally {
            DatabaseConnector.closeConnection(connection);
        }
        return items;
        }
        public MenuItem getMenuItemById(int id) {
            String sql = "SELECT * FROM menu_items WHERE id = ?";
            try (Connection connection = DatabaseConnector.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                
                statement.setInt(1, id);
                ResultSet result = statement.executeQuery();
                
                if (result.next()) {
                    return new MenuItem(
                    		result.getInt(1),
                    		result.getString(2),
                    		result.getString(3),
                    		result.getInt(4),
                    		result.getString(5),
                    		result.getBoolean(6),
                    		result.getInt(7)
                    		);
                }
            } catch (SQLException e) {
                System.err.println("Error fetching menu item: " + e.getMessage());
            }
            return null;
        
    }
     // Add these methods to the MenuItemDao class
        public boolean updateMenuItemStock(int itemId, int quantityChange) {
            String sql = "UPDATE menu_items SET stock = stock + ? WHERE id = ?";
            try (Connection connection = DatabaseConnector.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, quantityChange);
                statement.setInt(2, itemId);
                return statement.executeUpdate() > 0;
            } catch (SQLException e) {
                System.err.println("Error updating menu item stock: " + e.getMessage());
                return false;
            }
        }

        public int getMenuItemStock(int itemId) {
            String sql = "SELECT stock FROM menu_items WHERE id = ?";
            try (Connection connection = DatabaseConnector.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, itemId);
                ResultSet result = statement.executeQuery();
                if (result.next()) {
                    return result.getInt(1);
                }
            } catch (SQLException e) {
                System.err.println("Error getting menu item stock: " + e.getMessage());
            }
            return 0;
        }
}
