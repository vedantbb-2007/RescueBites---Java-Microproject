import java.sql.*;

public class DatabaseHelper {
    private static final String URL = "jdbc:mysql://localhost:3306/rescue_bites";
    private static final String USER = "root";
    private static final String PASSWORD = "BrainStar@2007"; // Your MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Register a new Restaurant
    public static boolean registerRestaurant(String name, String address, String username, String password) {
        String sql = "INSERT INTO restaurants (name, address, username, password) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, address);
            stmt.setString(3, username);
            stmt.setString(4, password);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Login Restaurant & Return ID (-1 if failed)
    public static int loginRestaurant(String username, String password) {
        String sql = "SELECT id FROM restaurants WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Fetch Restaurant Details by ID (Index 0 = Name, Index 1 = Address)
    public static String[] getRestaurantDetails(int restaurantId) {
        String sql = "SELECT name, address FROM restaurants WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, restaurantId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new String[]{rs.getString("name"), rs.getString("address")};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String[]{"Unknown", "N/A"};
    }

    // Register a new NGO
    public static boolean registerNGO(String name, String address, String username, String password) {
        String sql = "INSERT INTO ngos (name, address, username, password) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, address);
            stmt.setString(3, username);
            stmt.setString(4, password);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Login NGO & Return ID (-1 if failed)
    public static int loginNGO(String username, String password) {
        String sql = "SELECT id FROM ngos WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Fetch NGO Details by ID (Index 0 = Name, Index 1 = Address)
    public static String[] getNGODetails(int ngoId) {
        String sql = "SELECT name, address FROM ngos WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ngoId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new String[]{rs.getString("name"), rs.getString("address")};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String[]{"Unknown", "N/A"};
    }

    // Add Food Batch with Restaurant ID
    public static boolean addFoodBatch(String foodName, int servings, String donorName, int restaurantId) {
        String sql = "INSERT INTO food_batches (food_name, servings, donor_name, restaurant_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, foodName);
            stmt.setInt(2, servings);
            stmt.setString(3, donorName);
            stmt.setInt(4, restaurantId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Fetch Restaurant Address for a given Batch ID
    public static String getRestaurantAddressForBatch(int batchId) {
        String sql = "SELECT r.address FROM restaurants r JOIN food_batches f ON r.id = f.restaurant_id WHERE f.id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, batchId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("address");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}