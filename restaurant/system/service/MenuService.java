package restaurant.system.service;

import restaurant.system.dao.MenuItemDao;
import restaurant.system.model.MenuItem;

import java.util.List;

public class MenuService {
    private MenuItemDao menuItemDao = new MenuItemDao();

    public List<MenuItem> getFullMenu() {
        return menuItemDao.getAllMenuItems();
    }

    public List<MenuItem> getMenuByCategory(String category) {
        return menuItemDao.getItemsByCategory(category);
    }
    public boolean updateStock(int itemId, int quantity) {
        return menuItemDao.updateMenuItemStock(itemId, quantity);
    }

    public  MenuItem getMenuItemById(int itemId) {
        return menuItemDao.getMenuItemById(itemId);
    }
}