package restaurant.system.service;


import restaurant.system.dao.UserDao;
import restaurant.system.model.User;

public class UserService {
    private UserDao userDao = new UserDao();

    public restaurant.system.model.User login(String username, String password) {
        return userDao.getUserByCredentials(username, password);
    }

    public boolean register(User user) {
        
        user.setRole("customer");
        return userDao.addUser(user);
    }
}
