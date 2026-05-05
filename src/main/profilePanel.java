/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package main;
import java.io.File;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.DefaultComboBoxModel;

// Database (SQL) Tools
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;


/**
 *
 * @author USER
 */
public class profilePanel extends javax.swing.JPanel {
    // Manually type these right here:
    private static final String DB_URL = "jdbc:mysql://localhost:3306/aquariumsupplies?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "qwe123!@#";
    private javax.swing.JButton backButton;
    
    // User Info
    private String LoggedInUsername;
    private DefaultTableModel tableModel;
    private String gender;
    private String address;
    
    // File Handling
    private File f;
    private JFileChooser jFileChooser; 

    // Table Handling (The "Brain" and "Body" of your list)
    private javax.swing.JTable masterTable;
    private javax.swing.JScrollPane tableScrollPane;
    
     public profilePanel(String username) {
    this.LoggedInUsername = username;
    initComponents(); // NetBeans generated code

    // Initialize the Table Model with the 7 columns we want
    String[] columnNames = {"User", "Gender", "Address", "Item", "Price", "Payment", "Date"};
    tableModel = new DefaultTableModel(columnNames, 0);
    jTable1.setModel(tableModel);

    populateThemeComboBox();
    populateGenderComboBox();
    loadUserData();   
    loadMasterlist(); // Now this will work because tableModel is ready
}
private void loadUserData() {
   // Change the start of your SQL string to include t.id
String sql = "SELECT t.id, u.username, u.gender, u.address, t.item_name, t.price, t.payment_type, t.transaction_date " +
             "FROM transactions t LEFT JOIN users u ON t.username = u.username WHERE t.username = ?";
   
try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
        PreparedStatement stmt = con.prepareStatement(sql);
        stmt.setString(1, LoggedInUsername);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            // Fill the text components
            jTextArea1.setText(rs.getString("bio"));
            ageTextField.setText(String.valueOf(rs.getInt("age")));
            numberTextField.setText(rs.getString("phone_number"));
            addressTextField.setText(rs.getString("address"));
            
            // Set the dropdowns
            themeComboBox.setSelectedItem(rs.getString("theme_preference"));
            genderComboBox.setSelectedItem(rs.getString("gender"));

            // Handle the Profile Picture Preview
            String path = rs.getString("profile_picture");
            if (path != null && !path.isEmpty()) {
                ImageIcon icon = new ImageIcon(path);
                // Resize image to fit your label
                java.awt.Image img = icon.getImage().getScaledInstance(profilepictureLabel.getWidth(), profilepictureLabel.getHeight(), java.awt.Image.SCALE_SMOOTH);
                profilepictureLabel.setIcon(new ImageIcon(img));
                profilepictureLabel.setText(""); // Clear the "Choose Profile Picture" text
            }
        }
    } catch (SQLException e) {
        System.out.println("Error loading profile: " + e.getMessage());
    }
}
public void setPermissions(String role) {
    // If the user is NOT an admin, hide the sensitive buttons
    if (role != null && role.equalsIgnoreCase("Admin")) {
        btnDelete.setVisible(true);
        btnShowUsers.setVisible(true);
    } else {
        btnDelete.setVisible(false);
        btnShowUsers.setVisible(false);
    }
}
private void populateThemeComboBox() {
        DefaultComboBoxModel<String> themeModel = new DefaultComboBoxModel<>(new String[]{"Metal", "System", "Motif", "GTK"});
        themeComboBox.setModel(themeModel);
    }

    private void populateGenderComboBox() {
        DefaultComboBoxModel<String> genderModel = new DefaultComboBoxModel<>(new String[]{"Male", "Female", "Other"});
        genderComboBox.setModel(genderModel);
    }
    private void calculateTotal() {
    double total = 0;
    for (int i = 0; i < tableModel.getRowCount(); i++) {
        // Column 2 is "Price" based on your {"ID", "Item Name", "Price", "Date"} array
        total += (double) tableModel.getValueAt(i, 2); 
    }
    // Update a label (e.g., totalLabel) to show the sum
    // totalLabel.setText("Total Spent: $" + String.format("%.2f", total));
    System.out.println("Current Total for " + LoggedInUsername + ": " + total);
}

   public void loadMasterlist() {
   // 1. Clear the table so we don't double the data
    tableModel.setRowCount(0);
    
    // 2. This SQL gets EVERYTHING from the transactions table
    String sql = "SELECT username, item_name, price, payment_type, transaction_date FROM transactions";
    
    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
        PreparedStatement stmt = con.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            // 3. Add each row found in the database to your UI table
            tableModel.addRow(new Object[]{
                rs.getString("username"),
                "N/A", // Placeholder for Gender
                "N/A", // Placeholder for Address
                rs.getString("item_name"),
                rs.getDouble("price"),
                rs.getString("payment_type"),
                rs.getTimestamp("transaction_date")
            });
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage());
    }
}
    /**
     * This method is called from private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {
        // ********************************************************************
        //Implement the save button action here:
        String profilePicture = JFileChooser.getText();
        String bio = jTextArea1.getText();
        String themePreference = (String) themeComboBox.getSelectedItem();
        String gender = (String) genderComboBox.getSelectedItem();
        String ageText = ageTextField.getText();
        String phoneNumber = numberTextField.getText();
        String address = addressTextField.getText();

        // Validate age (optional)
        int age = 0;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid age format.");
            return; // Stop the save operation
        }

        Connection con = null;
        PreparedStatement stmt = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            String sql = "UPDATE users SET profile_picture = ?, bio = ?, theme_preference = ?, gender = ?, age = ?, phone_number = ?, address = ? WHERE username = ?";
            stmt = con.prepareStatement(sql);
            stmt.setString(1, profilePicture);
            stmt.setString(2, bio);
            stmt.setString(3, themePreference);
            stmt.setString(4, gender);
            stmt.setInt(5, age);
            stmt.setString(6, phoneNumber);
            stmt.setString(7, address);
            stmt.setString(8, LoggedInUsername);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Profile updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Profile update failed.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) {
                    stmt.close();
                }
                if (con != null) {
                    con.close();
                } within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jFileChooser1 = new javax.swing.JFileChooser();
        jPanel1 = new javax.swing.JPanel();
        ageLabel1 = new javax.swing.JLabel();
        bioTextArea = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        profilepictureLabel = new javax.swing.JLabel();
        bioLabel = new javax.swing.JLabel();
        genderLabel = new javax.swing.JLabel();
        addressLabel = new javax.swing.JLabel();
        addressTextField = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        themeLabel = new javax.swing.JLabel();
        themeComboBox = new javax.swing.JComboBox<>();
        numberLabel = new javax.swing.JLabel();
        numberTextField = new javax.swing.JTextField();
        ageTextField = new javax.swing.JTextField();
        jFileChooser2 = new javax.swing.JFileChooser();
        genderComboBox = new javax.swing.JComboBox<>();
        saveButton = new javax.swing.JButton();
        backButton1 = new javax.swing.JButton();
        searchField = new javax.swing.JTextField();
        searchLabel = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnAdd = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnShowUsers = new javax.swing.JButton();
        showTransactions = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        ageLabel1.setText("Age");
        jPanel1.add(ageLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 50, -1, -1));

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        bioTextArea.setViewportView(jTextArea1);

        jPanel1.add(bioTextArea, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 140, -1, -1));

        profilepictureLabel.setText("Choose Profile Picture");
        jPanel1.add(profilepictureLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, -1, -1));

        bioLabel.setText("Bio");
        jPanel1.add(bioLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 10, -1, -1));

        genderLabel.setText("Gender");
        jPanel1.add(genderLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 110, -1, -1));

        addressLabel.setText("Address");
        jPanel1.add(addressLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 40, -1, -1));

        addressTextField.setText("Address");
        addressTextField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addressTextFieldActionPerformed(evt);
            }
        });
        jPanel1.add(addressTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 100, -1, -1));
        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 140, -1, -1));

        themeLabel.setText("Preferred Theme");
        jPanel1.add(themeLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 240, -1, -1));

        themeComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        themeComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                themeComboBoxActionPerformed(evt);
            }
        });
        jPanel1.add(themeComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 230, -1, -1));

        numberLabel.setText("Number");
        jPanel1.add(numberLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 80, -1, -1));

        numberTextField.setText("Number");
        numberTextField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                numberTextFieldActionPerformed(evt);
            }
        });
        jPanel1.add(numberTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 80, -1, -1));

        ageTextField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ageTextFieldActionPerformed(evt);
            }
        });
        jPanel1.add(ageTextField, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 50, -1, -1));
        jPanel1.add(jFileChooser2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 140, 110, 90));

        genderComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel1.add(genderComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 120, -1, -1));

        saveButton.setText("Save");
        saveButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saveButtonActionPerformed(evt);
            }
        });
        jPanel1.add(saveButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 240, -1, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 360, -1));

        backButton1.setText("Back");
        backButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backButton1ActionPerformed(evt);
            }
        });
        add(backButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 280, -1, -1));

        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchFieldKeyReleased(evt);
            }
        });
        add(searchField, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 10, 140, -1));

        searchLabel.setText("Search User");
        add(searchLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 10, -1, -1));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 30, 460, -1));

        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 270, -1, -1));

        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 270, -1, -1));

        btnShowUsers.setText("Show Registered Users");
        btnShowUsers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnShowUsersActionPerformed(evt);
            }
        });
        add(btnShowUsers, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 250, -1, -1));

        showTransactions.setText("Show Transactions");
        showTransactions.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showTransactionsActionPerformed(evt);
            }
        });
        add(showTransactions, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 190, -1, -1));
    }// </editor-fold>//GEN-END:initComponents

    private void backButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButton1ActionPerformed
    java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
    
    if (win instanceof Main) {
        Main parent = (Main) win;
        
        // This removes the current Collection panel and puts the Admin panel back
        parent.getContentPane().removeAll();
        
        // IMPORTANT: Replace 'UserAdminPanel' with the exact name of your admin panel class
        parent.getContentPane().add(new UserAdminPanel()); 
        
        parent.getContentPane().revalidate();
        parent.getContentPane().repaint();
    }

    }//GEN-LAST:event_backButton1ActionPerformed
 
    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
     // 1. Ask for the Username of the person ordering
    String targetUser = JOptionPane.showInputDialog(null, "Enter Username of the Orderer:");
    if (targetUser == null || targetUser.trim().isEmpty()) return;

    // 2. Ask for the Item Name
    String itemName = JOptionPane.showInputDialog(null, "Enter Item Name:");
    if (itemName == null || itemName.trim().isEmpty()) return;
    
    // 3. Ask for the Price
    String priceStr = JOptionPane.showInputDialog(null, "Enter Price:");
    if (priceStr == null || priceStr.trim().isEmpty()) return;

    try {
        double price = Double.parseDouble(priceStr);
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            // We use targetUser here instead of LoggedInUsername
            String sql = "INSERT INTO transactions (username, item_name, price, payment_type) VALUES (?, ?, ?, 'Cash')";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, targetUser); 
            stmt.setString(2, itemName); 
            stmt.setDouble(3, price);
            
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Transaction Added for " + targetUser + "!");
                loadMasterlist(); // Refresh the table
            }
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(null, "Invalid price format!");
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage());
    }
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
                                          
    // 1. Get the specific row the user clicked
    int selectedRow = jTable1.getSelectedRow();

    // 2. If no row is selected, stop here
    if (selectedRow == -1) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please click a row in the table first!");
        return;
    }

    // 3. Get the Item Name AND the Date (or ID) from that specific row
    // This helps the database find the EXACT unique record
    String itemName = jTable1.getValueAt(selectedRow, 3).toString();
    String transDate = jTable1.getValueAt(selectedRow, 6).toString(); // Assuming Date is Column 6

    int confirm = javax.swing.JOptionPane.showConfirmDialog(this, 
        "Are you sure you want to delete this specific order of " + itemName + "?");

    if (confirm == javax.swing.JOptionPane.YES_OPTION) {
        try {
            java.sql.Connection con = java.sql.DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            
            // 4. The SQL 'LIMIT 1' ensures only one row is deleted even if data matches
            String sql = "DELETE FROM transactions WHERE item_name = ? AND transaction_date = ? LIMIT 1";
            
            java.sql.PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, itemName);
            stmt.setString(2, transDate);

            int deleted = stmt.executeUpdate();
            con.close();

            if (deleted > 0) {
                // 5. Remove the row from the UI immediately
                ((javax.swing.table.DefaultTableModel)jTable1.getModel()).removeRow(selectedRow);
                javax.swing.JOptionPane.showMessageDialog(this, "Row deleted successfully!");
            }
            
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    }
    private void btnShowUsersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowUsersActionPerformed
// 1. Change the Table Headers for Users
    searchField.setVisible(true);   // Make search bar appear
    searchLabel.setVisible(true);   // Make the "Search:" text appear
    
    // ... your existing code to load the users into the table ...

    String[] columns = {"Username", "Gender", "Address", "Age"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    jTable1.setModel(model);

    // 2. Fetch User Data
    String sql = "SELECT username, gender, address, age FROM users";
    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
        PreparedStatement stmt = con.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("username"),
                rs.getString("gender"),
                rs.getString("address"),
                rs.getInt("age")
            });
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnShowUsersActionPerformed

    private void showTransactionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showTransactionsActionPerformed
// 1. HIDE THE SEARCH BAR COMPONENTS
    if (searchField != null) searchField.setVisible(false);
    if (searchLabel != null) searchLabel.setVisible(false);
    if (searchField != null) searchField.setText(""); // Clear old search text

    // 2. SET THE TABLE HEADERS FOR TRANSACTIONS
    String[] columns = {"Username", "Gender", "Address", "Item Name", "Price", "Payment", "Date"};
    javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0);
    jTable1.setModel(model);

    // 3. FETCH DATA FROM DATABASE
    // We use a LEFT JOIN to get Gender and Address from the users table automatically
    String sql = "SELECT t.username, u.gender, u.address, t.item_name, t.price, t.payment_type, t.transaction_date " +
                 "FROM transactions t " +
                 "LEFT JOIN users u ON t.username = u.username";

    try (java.sql.Connection con = java.sql.DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
        java.sql.PreparedStatement stmt = con.prepareStatement(sql);
        java.sql.ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("username"),
                rs.getString("gender") == null ? "N/A" : rs.getString("gender"),
                rs.getString("address") == null ? "N/A" : rs.getString("address"),
                rs.getString("item_name"),
                rs.getDouble("price"),
                rs.getString("payment_type"),
                rs.getTimestamp("transaction_date")
            });
        }
    } catch (java.sql.SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
    }
    }//GEN-LAST:event_showTransactionsActionPerformed

    private void searchFieldKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchFieldKeyReleased
String searchText = searchField.getText();
    
    // 1. Prepare the Table Model (matching your Registered Users columns)
    String[] columns = {"Username", "Gender", "Address", "Age"};
    DefaultTableModel model = new DefaultTableModel(columns, 0);
    jTable1.setModel(model);

    // 2. Search Database using 'LIKE' for partial matches
    String sql = "SELECT username, gender, address, age FROM users WHERE username LIKE ?";
    
    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
        PreparedStatement stmt = con.prepareStatement(sql);
        // The % signs allow it to find the text anywhere in the name
        stmt.setString(1, "%" + searchText + "%"); 
        
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("username"),
                rs.getString("gender"),
                rs.getString("address"),
                rs.getInt("age")
            });
        }
    } catch (SQLException e) {
        System.out.println("Search Error: " + e.getMessage());
    }        // TODO add your handling code here:
    }//GEN-LAST:event_searchFieldKeyReleased

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveButtonActionPerformed
        String bio = jTextArea1.getText();
        String theme = (String) themeComboBox.getSelectedItem();
        String gender = (String) genderComboBox.getSelectedItem();
        String address = addressTextField.getText();
        String phone = numberTextField.getText();
        int age = 0;
        try { age = Integer.parseInt(ageTextField.getText()); } catch (Exception e) { }

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            String sql = "UPDATE users SET bio=?, theme_preference=?, gender=?, age=?, phone_number=?, address=? WHERE username=?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, bio); stmt.setString(2, theme); stmt.setString(3, gender);
            stmt.setInt(4, age); stmt.setString(5, phone); stmt.setString(6, address);
            stmt.setString(7, LoggedInUsername);
            if (stmt.executeUpdate() > 0) JOptionPane.showMessageDialog(null, "Profile Saved!");
        } catch (SQLException e) { JOptionPane.showMessageDialog(null, "Error: " + e.getMessage()); }
    }//GEN-LAST:event_saveButtonActionPerformed

    private void ageTextFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ageTextFieldActionPerformed

    }//GEN-LAST:event_ageTextFieldActionPerformed

    private void addressTextFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addressTextFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_addressTextFieldActionPerformed

    private void numberTextFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_numberTextFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_numberTextFieldActionPerformed

    private void themeComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_themeComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_themeComboBoxActionPerformed
// --- GETTER METHODS FOR MAIN.JAVA ---
    // Paste these at the bottom of profilePanel.java (above the last })
    public javax.swing.JComboBox<String> getThemeComboBox() {
        return themeComboBox;
    }
    public String getLoggedInUsername() {
        return LoggedInUsername;
    }

   public javax.swing.JFileChooser getJFileChooser() {
        return jFileChooser2; // Ensure this matches your variable name for the file chooser
    }

    public javax.swing.JTextArea getjTextArea1() {
        return jTextArea1;
    }

    public javax.swing.JComboBox<String> getGenderComboBox() {
        return genderComboBox;
    }

    public javax.swing.JTextField getAgeTextField() {
        return ageTextField;
    }

    public javax.swing.JTextField getNumberTextField() {
        return numberTextField;
    }

    public javax.swing.JTextField getAddressTextField() {
        return addressTextField;
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel addressLabel;
    private javax.swing.JTextField addressTextField;
    private javax.swing.JLabel ageLabel1;
    private javax.swing.JTextField ageTextField;
    private javax.swing.JButton backButton1;
    private javax.swing.JLabel bioLabel;
    private javax.swing.JScrollPane bioTextArea;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnShowUsers;
    private javax.swing.JComboBox<String> genderComboBox;
    private javax.swing.JLabel genderLabel;
    private javax.swing.JFileChooser jFileChooser1;
    private javax.swing.JFileChooser jFileChooser2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JLabel numberLabel;
    private javax.swing.JTextField numberTextField;
    private javax.swing.JLabel profilepictureLabel;
    private javax.swing.JButton saveButton;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JButton showTransactions;
    private javax.swing.JComboBox<String> themeComboBox;
    private javax.swing.JLabel themeLabel;
    // End of variables declaration//GEN-END:variables
}