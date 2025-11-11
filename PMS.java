import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

class Medicine {
    private String name;
    private int quantity;
    private double price;
    private LocalDate expiryDate;

    public Medicine(String name, int quantity, double price, LocalDate expiryDate) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.expiryDate = expiryDate;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    public String toString() {
        return "Name: " + name + ", Price: " + price + ", Expiry Date: " + expiryDate;
    }
}

class User {
    private String username;
    private String password;
    private double revenue;
    private Map<String, Medicine> medicines;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.revenue = 0.0;
        this.medicines = new HashMap<>();
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public double getRevenue() {
        return revenue;
    }

    public void addRevenue(double amount) {
        this.revenue += amount;
    }

    public Map<String, Medicine> getMedicines() {
        return medicines;
    }
}

class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/pharmacy_management";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

class MedicineDAO {
    public void addMedicine(Medicine medicine, String username) throws SQLException {
        String query = "INSERT INTO medicines (name, quantity, price, expiry_date, username) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, medicine.getName());
            pstmt.setInt(2, medicine.getQuantity());
            pstmt.setDouble(3, medicine.getPrice());
            pstmt.setDate(4, Date.valueOf(medicine.getExpiryDate()));
            pstmt.setString(5, username);
            pstmt.executeUpdate();
        }
    }

    public void removeMedicine(String medicineName, String username) throws SQLException {
        String query = "DELETE FROM medicines WHERE name = ? AND username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, medicineName);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        }
    }

    public void updateMedicine(Medicine medicine, String username) throws SQLException {
        String query = "UPDATE medicines SET quantity = ?, price = ?, expiry_date = ? WHERE name = ? AND username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, medicine.getQuantity());
            pstmt.setDouble(2, medicine.getPrice());
            pstmt.setDate(3, Date.valueOf(medicine.getExpiryDate()));
            pstmt.setString(4, medicine.getName());
            pstmt.setString(5, username);
            pstmt.executeUpdate();
        }
    }

    public Map<String, Medicine> getMedicinesByUser(String username) throws SQLException {
        String query = "SELECT * FROM medicines WHERE username = ?";
        Map<String, Medicine> medicines = new HashMap<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Medicine medicine = new Medicine(
                    rs.getString("name"),
                    rs.getInt("quantity"),
                    rs.getDouble("price"),
                    rs.getDate("expiry_date").toLocalDate()
                );
                medicines.put(medicine.getName(), medicine);
            }
        }
        return medicines;
    }
}

class UserDAO {
    public void addUser(User user) throws SQLException {
        String query = "INSERT INTO users (username, password, revenue) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setDouble(3, user.getRevenue());
            pstmt.executeUpdate();
        }
    }

    public void removeUser(String username) throws SQLException {
        String query = "DELETE FROM users WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        }
    }

    public User getUser(String username) throws SQLException {
        String query = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User(rs.getString("username"), rs.getString("password"));
                user.addRevenue(rs.getDouble("revenue"));
                return user;
            }
        }
        return null;
    }

    public void updateUser(User user) throws SQLException {
        String query = "UPDATE users SET password = ?, revenue = ? WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, user.getPassword());
            pstmt.setDouble(2, user.getRevenue());
            pstmt.setString(3, user.getUsername());
            pstmt.executeUpdate();
        }
    }

    public Map<String, User> getAllUsers() throws SQLException {
        String query = "SELECT * FROM users";
        Map<String, User> users = new HashMap<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                User user = new User(rs.getString("username"), rs.getString("password"));
                user.addRevenue(rs.getDouble("revenue"));
                users.put(user.getUsername(), user);
            }
        }
        return users;
    }
}

class Management {
    private UserDAO userDAO;
    private MedicineDAO medicineDAO;

    public Management() {
        this.userDAO = new UserDAO();
        this.medicineDAO = new MedicineDAO();
    }

    public void addUser(User user) {
        try {
            userDAO.addUser(user);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeUser(String username) {
        try {
            userDAO.removeUser(username);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public User getUser(String username) {
        try {
            return userDAO.getUser(username);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean authenticateOwner(String username, String password) {
        // Implement owner authentication logic here
        return "owner".equals(username) && "password".equals(password);
    }

    public boolean authenticateUser(String username, String password) {
        User user = getUser(username);
        return user != null && user.getPassword().equals(password);
    }

    public double calculateTotalRevenue() {
        try {
            Map<String, User> users = userDAO.getAllUsers();
            return users.values().stream().mapToDouble(User::getRevenue).sum();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void displayUsers() {
        try {
            Map<String, User> users = userDAO.getAllUsers();
            System.out.println("Users:");
            for (User user : users.values()) {
                System.out.println("Username: " + user.getUsername() + ", Revenue: " + user.getRevenue());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void displayInventory() {
        try {
            Map<String, User> users = userDAO.getAllUsers();
            for (User user : users.values()) {
                System.out.println("\nInventory for user: " + user.getUsername());
                displayMedicinesDetails(medicineDAO.getMedicinesByUser(user.getUsername()));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void displayMedicinesDetails(Map<String, Medicine> medicines) {
        for (Medicine medicine : medicines.values()) {
            System.out.println(medicine.toString());
        }
    }
}

public class PharmacyManagementSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Management management = new Management();

        while (true) {
            System.out.println("\nPharmacy Management System");
            System.out.println("1. Owner Login");
            System.out.println("2. User Login");
            System.out.println("3. Exit");
            System.out.print("Select an option: ");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter owner username: ");
                    String ownerUsername = scanner.next();
                    System.out.print("Enter owner password: ");
                    String ownerPassword = scanner.next();

                    if (management.authenticateOwner(ownerUsername, ownerPassword)) {
                        while (true) {
                            System.out.println("\nOwner Menu");
                            System.out.println("1. Manage Users");
                            System.out.println("2. Show Owner Profit");
                            System.out.println("3. Exit");
                            System.out.print("Select an option: ");
                            int ownerChoice = scanner.nextInt();

                            switch (ownerChoice) {
                                case 1:
                                    while (true) {
                                        System.out.println("\nManage Users");
                                        System.out.println("1. Add User");
                                        System.out.println("2. Remove User");
                                        System.out.println("3. Update User");
                                        System.out.println("4. Search User");
                                        System.out.println("5. Display User Revenue");
                                        System.out.println("6. Display User Inventory");
                                        System.out.println("7. Back");
                                        System.out.print("Select an option: ");
                                        int manageUserChoice = scanner.nextInt();

                                        switch (manageUserChoice) {
                                            case 1:
                                                System.out.print("Enter new username: ");
                                                String newUsername = scanner.next();
                                                System.out.print("Enter new password: ");
                                                String newPassword = scanner.next();
                                                management.addUser(new User(newUsername, newPassword));
                                                System.out.println("User added.");
                                                break;
                                            case 2:
                                                System.out.print("Enter username to remove: ");
                                                String removeUsername = scanner.next();
                                                management.removeUser(removeUsername);
                                                System.out.println("User removed.");
                                                break;
                                            case 3:
                                                System.out.print("Enter username to update: ");
                                                String updateUsername = scanner.next();
                                                User user = management.getUser(updateUsername);
                                                if (user != null) {
                                                    System.out.print("Enter new password: ");
                                                    String updatePassword = scanner.next();
                                                    user = new User(updateUsername, updatePassword);
                                                    management.addUser(user);
                                                    System.out.println("User updated.");
                                                } else {
                                                    System.out.println("User not found.");
                                                }
                                                break;
                                            case 4:
                                                System.out.print("Enter username to search: ");
                                                String searchUsername = scanner.next();
                                                user = management.getUser(searchUsername);
                                                if (user != null) {
                                                    System.out.println("User found: Username: " + user.getUsername() + ", Revenue: " + user.getRevenue());
                                                } else {
                                                    System.out.println("User not found.");
                                                }
                                                break;
                                            case 5:
                                                management.displayUsers();
                                                break;
                                            case 6:
                                                management.displayInventory();
                                                break;
                                            case 7:
                                                System.out.println("Returning to Owner Menu.");
                                                break;
                                            default:
                                                System.out.println("Invalid option. Try again.");
                                        }

                                        if (manageUserChoice == 7) break;
                                    }
                                    break;
                                case 2:
                                    System.out.println("Total Revenue: " + management.calculateTotalRevenue());
                                    break;
                                case 3:
                                    System.out.println("Exiting Owner Menu.");
                                    break;
                                default:
                                    System.out.println("Invalid option. Try again.");
                            }

                            if (ownerChoice == 3) break;
                        }
                    } else {
                        System.out.println("Invalid username or password.");
                    }
                    break;
                case 2:
                    System.out.print("Enter username: ");
                    String username = scanner.next();
                    System.out.print("Enter password: ");
                    String password = scanner.next();

                    if (management.authenticateUser(username, password)) {
                        User user = management.getUser(username);
                        while (true) {
                            System.out.println("\nUser Menu");
                            System.out.println("1. Manage Medicines");
                            System.out.println("2. Buy/Sell Medicines");
                            System.out.println("3. Logout");
                            System.out.print("Select an option: ");
                            int userChoice = scanner.nextInt();

                            switch (userChoice) {
                                case 1:
                                    while (true) {
                                        System.out.println("\nManage Medicines");
                                        System.out.println("1. Add Medicine");
                                        System.out.println("2. Remove Medicine");
                                        System.out.println("3. Update Medicine");
                                        System.out.println("4. Search Medicine");
                                        System.out.println("5. Show Expired Medicines");
                                        System.out.println("6. Display Revenue");
                                        System.out.println("7. Display Inventory");
                                        System.out.println("8. Back");
                                        System.out.print("Select an option: ");
                                        int manageMedChoice = scanner.nextInt();

                                        switch (manageMedChoice) {
                                            case 1:
                                                System.out.print("Enter medicine name: ");
                                                String addName = scanner.next();
                                                System.out.print("Enter quantity: ");
                                                int addQuantity = scanner.nextInt();
                                                System.out.print("Enter price: ");
                                                double addPrice = scanner.nextDouble();
                                                System.out.print("Enter expiry date (YYYY-MM-DD): ");
                                                String addExpiryDate = scanner.next();
                                                Medicine medicine = new Medicine(addName, addQuantity, addPrice, LocalDate.parse(addExpiryDate));
                                                user.getMedicines().put(addName, medicine);
                                                try {
                                                    management.medicineDAO.addMedicine(medicine, user.getUsername());
                                                } catch (SQLException e) {
                                                    e.printStackTrace();
                                                }
                                                System.out.println("Medicine added.");
                                                break;
                                            case 2:
                                                System.out.print("Enter medicine name to remove: ");
                                                String removeName = scanner.next();
                                                user.getMedicines().remove(removeName);
                                                try {
                                                    management.medicineDAO.removeMedicine(removeName, user.getUsername());
                                                } catch (SQLException e) {
                                                    e.printStackTrace();
                                                }
                                                System.out.println("Medicine removed.");
                                                break;
                                            case 3:
                                                System.out.print("Enter medicine name to update: ");
                                                String updateName = scanner.next();
                                                if (user.getMedicines().containsKey(updateName)) {
                                                    Medicine updateMedicine = user.getMedicines().get(updateName);
                                                    System.out.print("Enter new quantity: ");
                                                    int updateQuantity = scanner.nextInt();
                                                    System.out.print("Enter new price: ");
                                                    double updatePrice = scanner.nextDouble();
                                                    System.out.print("Enter new expiry date (YYYY-MM-DD): ");
                                                    String updateExpiryDate = scanner.next();
                                                    updateMedicine.setQuantity(updateQuantity);
                                                    updateMedicine.setPrice(updatePrice);
                                                    updateMedicine.setExpiryDate(LocalDate.parse(updateExpiryDate));
                                                    user.getMedicines().put(updateName, updateMedicine);
                                                    try {
                                                        management.medicineDAO.updateMedicine(updateMedicine, user.getUsername());
                                                    } catch (SQLException e) {
                                                        e.printStackTrace();
                                                    }
                                                    System.out.println("Medicine updated.");
                                                } else {
                                                    System.out.println("Medicine not found.");
                                                }
                                                break;
                                            case 4:
                                                System.out.print("Enter medicine name to search: ");
                                                String searchName = scanner.next();
                                                if (user.getMedicines().containsKey(searchName)) {
                                                    Medicine searchMedicine = user.getMedicines().get(searchName);
                                                    System.out.println("Medicine found:");
                                                    System.out.println(searchMedicine.toString());
                                                } else {
                                                    System.out.println("Medicine not found.");
                                                }
                                                break;
                                            case 5:
                                                System.out.println("Expired Medicines:");
                                                displayExpiredMedicines(user.getMedicines());
                                                break;
                                            case 6:
                                                System.out.println("Your Revenue: " + user.getRevenue());
                                                break;
                                            case 7:
                                                displayUserInventory(user);
                                                break;
                                            case 8:
                                                System.out.println("Returning to User Menu.");
                                                break;
                                            default:
                                                System.out.println("Invalid option. Try again.");
                                        }

                                        if (manageMedChoice == 8) break;
                                    }
                                    break;
                                case 2:
                                    while (true) {
                                        System.out.println("\nBuy/Sell Medicines");
                                        System.out.println("1. Buy Medicine");
                                        System.out.println("2. Sell Medicine");
                                        System.out.println("3. Back");
                                        System.out.print("Select an option: ");
                                        int buySellChoice = scanner.nextInt();

                                        switch (buySellChoice) {
                                            case 1:
                                                buyMedicine(scanner, user, management);
                                                break;
                                            case 2:
                                                sellMedicine(scanner, user, management);
                                                break;
                                            case 3:
                                                System.out.println("Returning to User Menu.");
                                                break;
                                            default:
                                                System.out.println("Invalid option. Try again.");
                                        }

                                        if (buySellChoice == 3) break;
                                    }
                                    break;
                                case 3:
                                    System.out.println("Logging out.");
                                    break;
                                default:
                                    System.out.println("Invalid option. Try again.");
                            }

                            if (userChoice == 3) break;
                        }
                    } else {
                        System.out.println("Invalid username or password.");
                    }
                    break;
                case 3:
                    System.out.println("Exiting Pharmacy Management System.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void displayExpiredMedicines(Map<String, Medicine> medicines) {
        for (Medicine medicine : medicines.values()) {
            if (medicine.isExpired()) {
                System.out.println(medicine.toString());
            }
        }
    }

    private static void displayUserInventory(User user) {
        displayMedicinesDetails(user.getMedicines());
    }

    private static void displayMedicinesDetails(Map<String, Medicine> medicines) {
        for (Medicine medicine : medicines.values()) {
            System.out.println(medicine.toString());
        }
    }

    private static void buyMedicine(Scanner scanner, User user, Management management) {
        System.out.print("Enter medicine name: ");
        String name = scanner.next();
        System.out.print("Enter quantity: ");
        int quantity = scanner.nextInt();
        System.out.print("Enter price: ");
        double price = scanner.nextDouble();
        System.out.print("Enter expiry date (YYYY-MM-DD): ");
        String expiryDate = scanner.next();

        Medicine medicine = new Medicine(name, quantity, price, LocalDate.parse(expiryDate));
        user.getMedicines().put(name, medicine);
        try {
            management.medicineDAO.addMedicine(medicine, user.getUsername());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Medicine bought successfully.");
    }

    private static void sellMedicine(Scanner scanner, User user, Management management) {
        System.out.print("Enter medicine name: ");
        String name = scanner.next();
        System.out.print("Enter quantity to sell: ");
        int quantity = scanner.nextInt();

        if (user.getMedicines().containsKey(name)) {
            Medicine medicine = user.getMedicines().get(name);
            if (medicine.getQuantity() >= quantity) {
                medicine.setQuantity(medicine.getQuantity() - quantity);
                user.addRevenue(medicine.getPrice() * quantity);
                try {
                    management.medicineDAO.updateMedicine(medicine, user.getUsername());
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                System.out.println("Medicine sold successfully.");
            } else {
                System.out.println("Insufficient quantity.");
            }
        } else {
            System.out.println("Medicine not found.");
        }
    }
}