package restaurant.system.main;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import restaurant.system.model.MenuItem;
import restaurant.system.model.Order;
import restaurant.system.model.OrderItem;
import restaurant.system.model.User;
import restaurant.system.service.MenuService;
import restaurant.system.dao.OrderServiceDao;
import restaurant.system.dao.PaymentDao;
import restaurant.system.service.UserService;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static UserService userService = new UserService();
    private static MenuService menuService = new MenuService();
    private static OrderServiceDao orderService = new OrderServiceDao();
    private static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("=== Restaurant Management System ===");
        showMainMenu();
    }

    private static void showMainMenu() {
        while (true) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Admin Login");
            System.out.println("2. Customer Login/Register");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    adminLogin();
                    break;
                case 2:
                    customerMenu();
                    break;
                case 3:
                    System.out.println("Exiting system...");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void adminLogin() {
        System.out.println("\n=== Admin Login ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        if (username.equals("flame") && password.equals("flame@123")) {
            System.out.println("\nAdmin login successful!");
            showAdminMenu();
        } else {
            System.out.println("Invalid admin credentials.");
        }
    }

    private static void customerMenu() {
        System.out.println("\n=== Customer ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Back to Main Menu");
        System.out.print("Enter your choice: ");

        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    private static void showAdminMenu() {
        while (true) {
            System.out.println("\nAdmin Menu:");
            System.out.println("1. View Daily Sales Report");
            System.out.println("2. View Monthly Sales Report");
            System.out.println("3. Logout");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    generateDailySalesReport();
                    break;
                case 2:
                    generateMonthlySalesReport();
                    break;
                case 3:
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void generateDailySalesReport() {
        try {
            LocalDateTime dateTime = LocalDateTime.now();
            String currentDate = dateTime.toLocalDate().toString();
            System.out.println(currentDate);
            String fileName = "C:\\Users\\ADMIN\\OneDrive\\Documents\\ROS\\DailyReport\\daily_sales_" + dateTime.toString().replace(':', '&') + ".txt";
            FileWriter writer = new FileWriter(fileName);
            
            double totalSales = orderService.getTotalSalesForDate(currentDate);
            List<Order> dailyOrders = orderService.getDailyOrders(currentDate);
            
            writer.write("=== Daily Sales Report ===\n");
            writer.write("Date: " + currentDate + "\n");
            writer.write("Total Sales: $" + String.format("%.2f", totalSales) + "\n\n");
            writer.write("=== Order Details ===\n");
            
            for (Order order : dailyOrders) {
                writer.write("Order ID: " + order.getId() + "\n");
                writer.write("Customer ID: " + order.getCustomerId() + "\n");
                writer.write("Amount: $" + String.format("%.2f", order.getTotal()) + "\n");
                writer.write("Time: " + order.getCreatedAt() + "\n");
                if (order.getNotes() != null && !order.getNotes().isEmpty()) {
                    writer.write("Notes: " + order.getNotes() + "\n");
                }
                writer.write("----------------------------\n");
            }
            
            writer.write("\n=== End of Report ===\n");
            writer.close();
            
            System.out.println("\nDaily sales report generated successfully!");
            System.out.println("File saved as: " + fileName);
        } catch (IOException e) {
            System.err.println("Error generating daily sales report: " + e.getMessage());
        }
    }

    private static void generateMonthlySalesReport() {
        try {
        	LocalDateTime dateTime = LocalDateTime.now();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");
            String currentMonth = dateFormat.format(new Date());
            System.out.println(currentMonth);
            String fileName = "C:\\Users\\ADMIN\\OneDrive\\Documents\\ROS\\MonthlyReport\\monthly_sales_" + dateTime.toString().replace(':', '&') + ".txt";
            FileWriter writer = new FileWriter(fileName);
            
            double totalSales = orderService.getTotalSalesForMonth(currentMonth);
            List<Order> monthlyOrders = orderService.getMonthlyOrders(currentMonth);
            
            writer.write("=== Monthly Sales Report ===\n");
            writer.write("Month: " + currentMonth + "\n");
            writer.write("Total Sales: $" + String.format("%.2f", totalSales) + "\n\n");
            writer.write("=== Order Details ===\n");
            
            SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd");
            String currentDay = "";
            
            for (Order order : monthlyOrders) {
                String orderDay = dayFormat.format(order.getCreatedAt());
                if (!orderDay.equals(currentDay)) {
                    writer.write("\nDate: " + orderDay + "\n");
                    currentDay = orderDay;
                }
                writer.write("  Order ID: " + order.getId() + "\n");
                writer.write("  Customer ID: " + order.getCustomerId() + "\n");
                writer.write("  Amount: $" + String.format("%.2f", order.getTotal()) + "\n");
                writer.write("  Time: " + order.getCreatedAt() + "\n");
                if (order.getNotes() != null && !order.getNotes().isEmpty()) {
                    writer.write("  Notes: " + order.getNotes() + "\n");
                }
                writer.write("  ----------------------------\n");
            }
            
            writer.write("\n=== End of Report ===\n");
            writer.close();
            
            System.out.println("\nMonthly sales report generated successfully!");
            System.out.println("File saved as: " + fileName);
        } catch (IOException e) {
            System.err.println("Error generating monthly sales report: " + e.getMessage());
        }
    }    private static void login() {
        System.out.println("\n=== Login ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        currentUser = userService.login(username, password);

        if (currentUser != null) {
            System.out.println("\nLogin successful! Welcome, " + currentUser.getFullName() + "!");
            showUserMenu();
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    private static void register() {
        System.out.println("\n=== Registration ===");
        User newUser = new User();

        System.out.print("Full Name: ");
        newUser.setFullName(scanner.nextLine());
        System.out.print("Username: ");
        newUser.setUsername(scanner.nextLine());
        System.out.print("Password: ");
        newUser.setPassword(scanner.nextLine());
        System.out.print("Email: ");
        newUser.setEmail(scanner.nextLine());
        System.out.print("Phone: ");
        newUser.setPhone(scanner.nextLine());

        if (userService.register(newUser)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed. Username may already be taken.");
        }
    }

    private static void showUserMenu() {
        while (currentUser != null) {
            System.out.println("\nUser Menu (" + currentUser.getRole() + ")");
            System.out.println("1. View Menu");
            System.out.println("2. Place Order");
            System.out.println("3. View Orders");
            System.out.println("4. Logout");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    viewMenu();
                    break;
                case 2:
                    placeOrder();
                    break;
                case 3:
                    viewOrders();
                    break;
                case 4:
                    currentUser = null;
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void viewMenu() {
        System.out.println("\n=== Restaurant Menu ===");
        List<MenuItem> menuItems = menuService.getFullMenu();

        System.out.println("ID\tName\t\tPrice\tCategory");
        System.out.println("----------------------------------");
        for (MenuItem item : menuItems) {
            System.out.printf("%d\t%-15s\t$%.2f\t%s\n",
                    item.getId(), item.getName(), item.getPrice(), item.getCategory());
            System.out.println("   " + item.getDescription());
            System.out.println("----------------------------------");
        }
    }

    private static void placeOrder() {
        System.out.println("\n=== Place New Order ===");
        viewMenu();
        List<OrderItem> items = new ArrayList<>();

        while (true) {
            System.out.print("\nEnter menu item ID to add (0 to finish): ");
            int itemId = scanner.nextInt();
            if (itemId == 0) break;

            System.out.print("Quantity: ");
            int quantity = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            MenuItem menuItem = menuService.getMenuItemById(itemId);
            if (menuItem == null) {
                System.out.println("Invalid menu item ID. Please try again.");
                continue;
            }

            OrderItem item = new OrderItem();
            item.setMenuItemId(itemId);
            item.setQuantity(quantity);
            item.setPriceAtOrder(menuItem.getPrice());
            items.add(item);

            System.out.printf("Added %s x%d @ $%.2f each\n", menuItem.getName(), quantity, menuItem.getPrice());
        }

        if (items.isEmpty()) {
            System.out.println("No items in order. Order cancelled.");
            return;
        }

        double subtotal = items.stream()
                .mapToDouble(item -> item.getPriceAtOrder() * item.getQuantity())
                .sum();
        double tax = subtotal * 0.1;
        double total = subtotal + tax;

        System.out.println("\n=== Order Summary ===");
        System.out.printf("Subtotal: $%.2f\n", subtotal);
        System.out.printf("Tax (10%%): $%.2f\n", tax);
        System.out.printf("Total: $%.2f\n", total);

        System.out.print("Any special requests? (press enter for none): ");
        String notes = scanner.nextLine();

        System.out.println("\n=== Payment Options ===");
        System.out.println("1. Pay Now");
        System.out.println("2. Pay Later");
        System.out.print("Enter your choice: ");
        int paymentChoice = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (paymentChoice == 1) {
            boolean success = orderService.placeOrder(currentUser.getId(), items, notes, "paid");
            if (success) {
                System.out.println("\nPayment successful!");
                generateReceipt(items, subtotal, tax, total);
            } else {
                System.out.println("\nPayment failed. Please try again.");
            }
        } else if (paymentChoice == 2) {
            boolean success = orderService.placeOrder(currentUser.getId(), items, notes, "pending");
            if (success) {
                System.out.println("\nOrder placed successfully. You can pay later.");
            } else {
                System.out.println("\nOrder placement failed. Please try again.");
            }
        } else {
            System.out.println("\nInvalid choice. Order cancelled.");
        }
    }

    private static void generateReceipt(List<OrderItem> items, double subtotal, double tax, double total) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentDate = dateFormat.format(new Date());

        System.out.println("\n=== Receipt ===");
        System.out.println("Flame Restaurant");
        System.out.println("123 Food Street");
        System.out.println("Tamilnadu");
        System.out.println("Tel: 2425061");
        System.out.println("\nDate: " + currentDate);
        System.out.println("Customer: " + currentUser.getFullName());
        System.out.println("----------------------------------");
        System.out.println("Item\t\tQty\tPrice\tTotal");
        System.out.println("----------------------------------");

        for (OrderItem item : items) {
            MenuItem menuItem = menuService.getMenuItemById(item.getMenuItemId());
            System.out.printf("%-15s\t%d\t$%.2f\t$%.2f\n",
                    menuItem.getName(),
                    item.getQuantity(),
                    item.getPriceAtOrder(),
                    item.getPriceAtOrder() * item.getQuantity());
        }

        System.out.println("----------------------------------");
        System.out.printf("Subtotal:\t\t$%.2f\n", subtotal);
        System.out.printf("Tax (10%%):\t\t$%.2f\n", tax);
        System.out.printf("Total:\t\t\t$%.2f\n", total);
        System.out.println("\nThank you for dining with us!");
        System.out.println("==================================");
    }

    private static void viewOrders() {
        System.out.println("\n=== Your Orders ===");
        List<Order> orders = orderService.getOrdersByCustomer(currentUser.getId());
        
        if (orders.isEmpty()) {
            System.out.println("You have no orders yet.");
            return;
        }

        for (Order order : orders) {
            System.out.printf("Order #%d - $%.2f - %s\n", 
                order.getId(), order.getTotal(), order.getStatus());
            System.out.println("   Created: " + order.getCreatedAt());
            if (order.getNotes() != null && !order.getNotes().isEmpty()) {
                System.out.println("   Notes: " + order.getNotes());
            }
            
            if ("pending".equals(order.getStatus())) {
                System.out.println("1. Pay Now");
                System.out.println("2. Cancel Order");
                System.out.println("3. Next Order");
                System.out.print("Enter your choice: ");
                
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                if (choice == 1) {
                    payOrder(order);
                } else if (choice == 2) {
                    cancelOrder(order);
                }
            }
        }
    }

    private static void payOrder(Order order) {
        System.out.printf("\nPayment due: $%.2f\n", order.getTotal());
        System.out.println("Press 'P' to make payment, any other key to cancel");
        String paymentChoice = scanner.nextLine();

        if (paymentChoice.equalsIgnoreCase("P")) {
            if (orderService.updateOrderStatus(order.getId(), "completed")) {
                System.out.println("\nPayment successful!");
            } else {
                System.out.println("\nPayment failed. Please try again.");
            }
        } else {
            System.out.println("\nPayment cancelled.");
        }
    }

    private static void cancelOrder(Order order) {
        System.out.println("Are you sure you want to cancel this order? (Y/N)");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("Y")) {
            if (orderService.updateOrderStatus(order.getId(), "cancelled")) {
                System.out.println("Order #" + order.getId() + " has been cancelled.");
            } else {
                System.out.println("Failed to cancel order. Please try again.");
            }
        }
    }
}