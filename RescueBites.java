import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public class RescueBites extends JFrame {

    private int currentUserId;
    private String userType;
    private String userName;
    private String userAddress;

    private JTextField nameField, servingsField, donorField;
    private JButton addButton, claimButton, deleteButton, refreshButton, mapButton;
    private JTable foodTable;
    private DefaultTableModel tableModel;

    private final Color PRIMARY_COLOR = new Color(46, 125, 50);
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color CARD_BG = Color.WHITE;
    private final Color TEXT_DARK = new Color(33, 37, 41);
    private final Color DANGER_COLOR = new Color(211, 47, 47);
    private final Color ACCENT_BLUE = new Color(25, 118, 210);
    private final Color MAP_ORANGE = new Color(230, 81, 0);

    public RescueBites(int userId, String userType) {
        this.currentUserId = userId;
        this.userType = userType;

        if ("Restaurant".equals(userType)) {
            String[] details = DatabaseHelper.getRestaurantDetails(userId);
            this.userName = details[0];
            this.userAddress = details[1];
        } else {
            String[] details = DatabaseHelper.getNGODetails(userId);
            this.userName = details[0];
            this.userAddress = details[1];
        }

        setTitle("RescueBites — " + userName + " (" + userType + ")");
        setSize(850, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(15, 15));

        // ---------------- 1. HEADER PANEL ----------------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("RescueBites — " + userName);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JLabel subTitleLabel = new JLabel("<html><div style='text-align: right;'>" + userAddress + "<br><b>UN SDG 2: Zero Hunger</b></div></html>");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subTitleLabel.setForeground(new Color(220, 245, 225));

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(subTitleLabel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ---------------- 2. MAIN CONTENT ----------------
        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
        centerContainer.setBackground(BG_COLOR);
        centerContainer.setBorder(new EmptyBorder(0, 20, 0, 20));

        // --- FORM CARD ---
        JPanel formCard = new JPanel(new GridLayout(4, 2, 10, 10));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        formCard.add(createStyledLabel("Food Name:"));
        nameField = createStyledTextField();
        formCard.add(nameField);

        formCard.add(createStyledLabel("Servings Count:"));
        servingsField = createStyledTextField();
        formCard.add(servingsField);

        formCard.add(createStyledLabel("Donor Name:"));
        donorField = createStyledTextField();
        donorField.setText(userName); // Pre-fill with logged-in user name
        formCard.add(donorField);

        addButton = createStyledButton("+ Add Food Batch", PRIMARY_COLOR, Color.WHITE);
        formCard.add(new JLabel(""));
        formCard.add(addButton);

        if ("Restaurant".equals(userType)) {
            centerContainer.add(formCard);
            centerContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        // --- TABLE CARD ---
        String[] columnNames = {"ID", "Food Name", "Servings", "Donor", "Status"};
        tableModel = new DefaultTableModel(null, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        foodTable = new JTable(tableModel);
        styleTable(foodTable);

        JScrollPane scrollPane = new JScrollPane(foodTable);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1));

        centerContainer.add(scrollPane);
        add(centerContainer, BorderLayout.CENTER);

        // ---------------- 3. BOTTOM BUTTONS ----------------
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomPanel.setBackground(BG_COLOR);
        bottomPanel.setBorder(new EmptyBorder(0, 20, 15, 20));

        refreshButton = createStyledButton("Refresh", new Color(108, 117, 125), Color.WHITE);
        claimButton = createStyledButton("Claim Food", ACCENT_BLUE, Color.WHITE);
        mapButton = createStyledButton("📍 View Location", MAP_ORANGE, Color.WHITE);
        deleteButton = createStyledButton("Delete Batch", DANGER_COLOR, Color.WHITE);

        bottomPanel.add(refreshButton);
        if ("NGO".equals(userType)) {
            bottomPanel.add(claimButton);
            bottomPanel.add(mapButton);
        } else {
            bottomPanel.add(deleteButton);
        }

        add(bottomPanel, BorderLayout.SOUTH);

        // ---------------- 4. LISTENERS ----------------
        refreshButton.addActionListener(e -> loadDataFromDatabase());
        addButton.addActionListener(e -> addFoodBatch());
        claimButton.addActionListener(e -> claimFoodBatch());
        mapButton.addActionListener(e -> openMapForSelectedBatch());
        deleteButton.addActionListener(e -> deleteFoodBatch());

        loadDataFromDatabase();
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_DARK);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 210), 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(232, 245, 233));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(new Color(230, 230, 230));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(240, 242, 245));
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(100, 35));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void loadDataFromDatabase() {
        tableModel.setRowCount(0);
        String sql;
        if ("Restaurant".equals(userType)) {
            sql = "SELECT * FROM food_batches WHERE restaurant_id = ?";
        } else {
            sql = "SELECT * FROM food_batches";
        }

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if ("Restaurant".equals(userType)) {
                stmt.setInt(1, currentUserId);
            }
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("food_name");
                int servings = rs.getInt("servings");
                String donor = rs.getString("donor_name");
                boolean isClaimed = rs.getBoolean("is_claimed");
                String status = isClaimed ? "Claimed" : "Available";

                tableModel.addRow(new Object[]{id, name, servings, donor, status});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load data from database!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addFoodBatch() {
        String name = nameField.getText().trim();
        String servingsText = servingsField.getText().trim();
        String donor = donorField.getText().trim();

        if (name.isEmpty() || servingsText.isEmpty() || donor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int servings = Integer.parseInt(servingsText);
            if (servings <= 0) {
                JOptionPane.showMessageDialog(this, "Servings must be > 0!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (DatabaseHelper.addFoodBatch(name, servings, donor, currentUserId)) {
                JOptionPane.showMessageDialog(this, "Food Batch Added Successfully!");
                nameField.setText("");
                servingsField.setText("");
                loadDataFromDatabase();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid number for servings!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void claimFoodBatch() {
        int selectedRow = foodTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to claim!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int currentServings = (int) tableModel.getValueAt(selectedRow, 2);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 4);

        if ("Claimed".equals(currentStatus) || currentServings <= 0) {
            JOptionPane.showMessageDialog(this, "Batch is already fully claimed!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Enter servings to claim (Available: " + currentServings + "):");
        if (input == null) return;

        try {
            int claimQuantity = Integer.parseInt(input.trim());
            if (claimQuantity <= 0 || claimQuantity > currentServings) {
                JOptionPane.showMessageDialog(this, "Invalid quantity entered!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int remaining = currentServings - claimQuantity;
            boolean fullyClaimed = (remaining == 0);

            String sql = "UPDATE food_batches SET servings = ?, is_claimed = ? WHERE id = ?";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, remaining);
                stmt.setBoolean(2, fullyClaimed);
                stmt.setInt(3, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Claimed " + claimQuantity + " serving(s)!");
                loadDataFromDatabase();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openMapForSelectedBatch() {
        int selectedRow = foodTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a food batch to view location!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int batchId = (int) tableModel.getValueAt(selectedRow, 0);
        String address = DatabaseHelper.getRestaurantAddressForBatch(batchId);

        if (address == null || address.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Address not found for this restaurant.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8.toString());
            String mapsUrl = "https://www.google.com/maps/search/?api=1&query=" + encodedAddress;

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(mapsUrl));
            } else {
                JOptionPane.showMessageDialog(this, "Opening default browser is not supported on your OS.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to open Google Maps: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteFoodBatch() {
        int selectedRow = foodTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete this batch?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM food_batches WHERE id = ?";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
                loadDataFromDatabase();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}