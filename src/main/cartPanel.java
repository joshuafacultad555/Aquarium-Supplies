/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package main;
import main.Main; // Replace 'main' with your actual package name if it's different
// 1. SQL Database Imports
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// 2. Swing UI & Table Imports
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// 3. Event & Utility Imports
import java.awt.event.*;
import javax.swing.SwingUtilities;

/**
 *
 * @author USER
 */
public class cartPanel extends javax.swing.JPanel {
   public Main parent; // Add this at the top of the class
    public Main mainFrame;
private static final String DB_URL = "jdbc:mysql://localhost:3306/aquariumsupplies?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "qwe123!@#";

    /**
     * Creates new form cartPanel
     */
    public cartPanel(Main frame) {
    this.parent = frame; // Now it knows who its parent is!
    initComponents();
}
        
    public void performCheckout(String user) {
    // 1. Get all items currently in the cart for this user
    String getCartSql = "SELECT fish_id, quantity FROM cart WHERE username = ?";
    String insertInvSql = "INSERT INTO user_inventory (username, fish_id) VALUES (?, ?)";
    String updateStockSql = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE id = ?";
    String clearCartSql = "DELETE FROM cart WHERE username = ?";

    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
        con.setAutoCommit(false); // Start a transaction so if one fails, none happen

        try (PreparedStatement pstGet = con.prepareStatement(getCartSql)) {
            pstGet.setString(1, user);
            ResultSet rs = pstGet.executeQuery();

            while (rs.next()) {
                int fishId = rs.getInt("fish_id");
                int qty = rs.getInt("quantity");

                // Move to Inventory (looping for each quantity)
                try (PreparedStatement pstInv = con.prepareStatement(insertInvSql)) {
                    for (int i = 0; i < qty; i++) {
                        pstInv.setString(1, user);
                        pstInv.setInt(2, fishId);
                        pstInv.executeUpdate();
                    }
                }

                // Reduce Stock
                try (PreparedStatement pstStock = con.prepareStatement(updateStockSql)) {
                    pstStock.setInt(1, qty);
                    pstStock.setInt(2, fishId);
                    pstStock.executeUpdate();
                }
            }

            // Finally, Clear the Cart
            try (PreparedStatement pstClear = con.prepareStatement(clearCartSql)) {
                pstClear.setString(1, user);
                pstClear.executeUpdate();
            }

            con.commit(); // Save all changes
            JOptionPane.showMessageDialog(this, "Success! Your fish are now in your collection.");
            
            // Refresh the table so it shows empty
            loadCartItems(user);

        } catch (SQLException e) {
            con.rollback(); // Undo everything if there's an error
            JOptionPane.showMessageDialog(this, "Checkout Failed: " + e.getMessage());
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
    public void removeItemFromCart(String user) {
    int selectedRow = jTable1.getSelectedRow();
    
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select an item to remove.");
        return;
    }

    // Assuming Fish Name is Column 0. We'll find the ID based on the name.
    String fishName = jTable1.getValueAt(selectedRow, 0).toString();

    String sql = "DELETE FROM cart WHERE username = ? AND fish_id = " +
                 "(SELECT id FROM products WHERE name = ? LIMIT 1) LIMIT 1";

    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
         PreparedStatement pst = con.prepareStatement(sql)) {
        
        pst.setString(1, user);
        pst.setString(2, fishName);
        
        int deleted = pst.executeUpdate();
        if (deleted > 0) {
            JOptionPane.showMessageDialog(this, fishName + " removed from cart.");
            loadCartItems(user); // Refresh the table
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
    public void loadCartItems(String user) {
    DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
    model.setRowCount(0); // Clear old list
    model.setColumnIdentifiers(new String[]{"Fish Name", "Price", "Qty"});

String sql = "SELECT p.name, p.price, c.quantity FROM products p " +
             "JOIN cart c ON p.id = c.fish_id WHERE c.username = ?";

    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
         PreparedStatement pst = con.prepareStatement(sql)) {
        
        pst.setString(1, user);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("name"),
                "$" + rs.getDouble("price"),
                rs.getInt("quantity")
                    
            });
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
    if (model.getRowCount() == 0) {
        // Show a message or a label saying "Cart is Empty"
        System.out.println("No items found for " + user);
}
    }    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnConfirmPurchase = new javax.swing.JButton();
        btnRemove = new javax.swing.JButton();
        btnBacktoShop = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setLayout(null);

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
        jScrollPane1.setViewportView(jTable1);

        add(jScrollPane1);
        jScrollPane1.setBounds(50, 50, 375, 248);

        btnConfirmPurchase.setText("Confirm Purchase");
        btnConfirmPurchase.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmPurchaseActionPerformed(evt);
            }
        });
        add(btnConfirmPurchase);
        btnConfirmPurchase.setBounds(50, 320, 150, 23);

        btnRemove.setText("Remove");
        btnRemove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveActionPerformed(evt);
            }
        });
        add(btnRemove);
        btnRemove.setBounds(240, 320, 75, 23);

        btnBacktoShop.setText("Back to Shop");
        btnBacktoShop.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBacktoShopActionPerformed(evt);
            }
        });
        add(btnBacktoShop);
        btnBacktoShop.setBounds(380, 320, 110, 23);

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/Moving Amazon Sticker by tracheotommy.gif"))); // NOI18N
        jLabel1.setText("jLabel1");
        add(jLabel1);
        jLabel1.setBounds(100, -20, 480, 390);
    }// </editor-fold>//GEN-END:initComponents
   
    
    private void btnConfirmPurchaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmPurchaseActionPerformed
    if (mainFrame == null) {
        mainFrame = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    }
    
    if (mainFrame != null) {
        // Capture the user once
        String user = mainFrame.getCurrentUser(); 
        
        // 1. First, process the database changes
        performCheckout(user); 
        
        // 2. NOW, update the dashboard with the new inventory values
        mainFrame.userDash.refreshDashboardStats(user); 
        
        System.out.println("Checkout and Refresh complete for: " + user);
    }
    }//GEN-LAST:event_btnConfirmPurchaseActionPerformed

    private void btnRemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveActionPerformed
    Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    if (parent != null) {
        // Use your public getter to pass the username
        removeItemFromCart(parent.getCurrentUser());
        
        // Bonus: Tell the dashboard to update its "Items in Cart" count
// FIX: Use the new name and pass the username
parent.userDash.refreshDashboardStats(parent.getCurrentUser());    } // TODO add your handling code here:
    }//GEN-LAST:event_btnRemoveActionPerformed

    private void btnBacktoShopActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBacktoShopActionPerformed
    // 1. Find the Main window that is holding this panel
    Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    
    if (parent != null) {
        // 2. Use your navigateTo method to switch back to the shop
        // Ensure "shopCard" matches the name you used in Main.java
        parent.navigateTo("shopCard"); 
    } else {
        System.out.println("Error: Parent frame not found.");
    }
  // TODO add your handling code here:
    }//GEN-LAST:event_btnBacktoShopActionPerformed
private void confirmPurchase(String user) {
    String copySql = "INSERT INTO user_collection (username, product_name, product_price, quantity) " +
                     "SELECT username, product_name, product_price, quantity FROM cart WHERE username = ?";
    String deleteSql = "DELETE FROM cart WHERE username = ?";

    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
        con.setAutoCommit(false); // Start a transaction

        try (PreparedStatement pstCopy = con.prepareStatement(copySql);
             PreparedStatement pstDelete = con.prepareStatement(deleteSql)) {
            
            // Step 1: Copy to Collection
            pstCopy.setString(1, user);
            pstCopy.executeUpdate();

            // Step 2: Clear the Cart
            pstDelete.setString(1, user);
            pstDelete.executeUpdate();

            con.commit(); // Save changes
            JOptionPane.showMessageDialog(this, "Purchase successful! Items added to your collection.");
            
            // Step 3: Refresh UI
            loadCartItems(user); 
            if (mainFrame != null) {
                mainFrame.userDash.refreshDashboardStats(user);
            }
        } catch (SQLException e) {
            con.rollback(); // Undo if something fails
            throw e;
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBacktoShop;
    private javax.swing.JButton btnConfirmPurchase;
    private javax.swing.JButton btnRemove;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
