/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package main;
import java.sql.*;
import java.awt.*;
import javax.swing.*;

/**
 *
 * @author USER
 */

public class shopPanel extends javax.swing.JPanel {
    private String currentLoggedInUser;
private Main mainFrame; // To refresh the dashboard stats
      private static final String DB_URL = "jdbc:mysql://localhost:3306/aquariumsupplies?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "qwe123!@#";

private JPanel createFishCard(int id, String name, double price, String desc) {
    JPanel card = new JPanel();
    card.setLayout(null); // Use null for the inside of the card to match your style
    card.setPreferredSize(new Dimension(180, 220));
    card.setBackground(new Color(247, 232, 195)); // Your signature Cream color
    card.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(0, 102, 102), 2));

    // Name Label
    JLabel lblName = new JLabel(name);
    lblName.setBounds(10, 10, 160, 20);
    lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
    card.add(lblName);

    // Price Label
    JLabel lblPrice = new JLabel("$" + String.format("%.2f", price));
    lblPrice.setBounds(10, 35, 160, 20);
    lblPrice.setForeground(new Color(0, 153, 51));
    card.add(lblPrice);

    // Add to Cart Button
    JButton btnAdd = new JButton("Add to Cart");
    btnAdd.setBounds(30, 180, 120, 30);
btnAdd.addActionListener(e -> addToCart(id, name, price));
card.add(btnAdd);

    return card;
}
public shopPanel() {
    initComponents();
    setupShopNavigation(); // Add this line!
    loadProducts(); // Your existing method to load fish
}
private void setupNavButtons() {
    // 1. Back to Dashboard Button
    JButton btnBack = new JButton("← Back");
    btnBack.setBounds(10, 10, 100, 30);
    btnBack.setBackground(new Color(0, 102, 102));
    btnBack.setForeground(Color.WHITE);
    
    btnBack.addActionListener(e -> {
        Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
        if (parent != null) parent.navigateTo("homeCard");
    });

    // 2. Go to Cart Button
    JButton btnViewCart = new JButton("🛒 View Cart");
    btnViewCart.setBounds(120, 10, 130, 30);
    btnViewCart.setBackground(new Color(0, 102, 102));
    btnViewCart.setForeground(Color.WHITE);
    
    btnViewCart.addActionListener(e -> {
        Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
        if (parent != null) parent.navigateTo("cartCard"); // Use the name you gave cartPanel in Main.java
    });

    this.add(btnBack);
    this.add(btnViewCart);
}
private void setupShopNavigation() {
    // 1. Back to Dashboard Button
    JButton btnBack = new JButton("← Back to Home");
    btnBack.setBounds(10, 10, 150, 30);
    btnBack.setBackground(new Color(0, 102, 102));
    btnBack.setForeground(Color.WHITE);
    btnBack.setFocusPainted(false);
    
    btnBack.addActionListener(e -> {
        Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
        if (parent != null) {
            parent.navigateTo("homeCard");
        }
    });

    // 2. View Cart Button
    JButton btnGoToCart = new JButton("🛒 View Cart");
    btnGoToCart.setBounds(170, 10, 150, 30);
    btnGoToCart.setBackground(new Color(0, 102, 102));
    btnGoToCart.setForeground(Color.WHITE);
    btnGoToCart.setFocusPainted(false);

    btnGoToCart.addActionListener(e -> {
        Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
        if (parent != null) {
            parent.navigateTo("cartCard"); 
            // This refreshes the cart table so it's not empty when you arrive
            parent.cartPan.loadCartItems(parent.getCurrentUser());
        }
    });

    this.add(btnBack);
    this.add(btnGoToCart);
}
private void addToCart(int id, String name, double price) {
    // 4 Parameters: username, product_name, product_price, quantity, fish_id
    // Note: I added "quantity" as a fixed '1' in the SQL to match your pst.set counts
    if (currentLoggedInUser == null || currentLoggedInUser.isEmpty()) {
        // Try to get it from parent if local variable is empty
        if (parent != null) currentLoggedInUser = parent.getCurrentUser();
    }
    String query = "INSERT INTO cart (username, product_name, product_price, quantity, fish_id) VALUES (?, ?, ?, 1, ?)";
    
    if (mainFrame == null) {
        mainFrame = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    }

    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
         PreparedStatement pst = con.prepareStatement(query)) {
        
        pst.setString(1, currentLoggedInUser); 
        pst.setString(2, name);   
        pst.setDouble(3, price);  
        pst.setInt(4, id); // Matches the 4th '?'
        
        pst.executeUpdate();
        JOptionPane.showMessageDialog(this, "Added " + name + " to cart!");
        
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }
}
public shopPanel(String user, Main frame) {
    this.currentLoggedInUser = user;
    this.parent = frame; // THIS IS CRITICAL - It connects the shop to Main
    this.mainFrame = frame;
    initComponents();
    // Set a gap in your GridLayout so fish aren't touching
    jScrollPane1.setBounds(50, 50, 980, 450);
    pnlGridContainer.setLayout(new java.awt.GridLayout(0, 3, 10, 10)); 
    loadProducts();
}

public void loadProducts() {
    pnlGridContainer.removeAll();
    String sql = "SELECT * FROM products";
    
    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
         PreparedStatement pst = con.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {
        
        while (rs.next()) {
            // Use the exact column names from your database screenshot
            int id = rs.getInt("id");
            String name = rs.getString("name");
            double price = rs.getDouble("price");
            int stock = rs.getInt("stock_quantity");
            String desc = rs.getString("description");

            pnlGridContainer.add(createFishCard(id, name, price, desc));
        }
    } catch (Exception e) {
        System.err.println("Shop Error: " + e.getMessage());
        e.printStackTrace();
    }
    
    pnlGridContainer.revalidate();
    pnlGridContainer.repaint();
}
// 1. Add the Button Variable at the bottom with the others
private javax.swing.JButton btnBack;

// 2. Create the method to setup the button
private void setupBackButton() {
    btnBack = new javax.swing.JButton("← Back to Dashboard");
    
    // Manual positioning for null layout
    btnBack.setBounds(10, 10, 180, 30);
    btnBack.setBackground(new java.awt.Color(0, 102, 102));
    btnBack.setForeground(java.awt.Color.WHITE);
    btnBack.setFocusPainted(false);

    btnBack.addActionListener(e -> {
        // We find the parent window
        Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
        if (parent != null) {
            // We call the public method you just created in Main!
            // Double check that "homeCard" is the name you used in Main.java
            parent.navigateTo("homeCard"); 
        }
    });

    this.add(btnBack);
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
        pnlGridContainer = new javax.swing.JPanel();
        pnlNav = new javax.swing.JPanel();
        btnCart = new javax.swing.JButton();
        btnReturn = new javax.swing.JButton();
        btnViewUserDashboard = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlGridContainer.setLayout(new java.awt.GridLayout(1, 0));
        jScrollPane1.setViewportView(pnlGridContainer);

        add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 50, 460, 240));

        btnCart.setText("Cart");
        btnCart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCartActionPerformed(evt);
            }
        });
        pnlNav.add(btnCart);

        btnReturn.setText("Return Home");
        btnReturn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnReturnMouseClicked(evt);
            }
        });
        btnReturn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReturnActionPerformed(evt);
            }
        });
        pnlNav.add(btnReturn);

        btnViewUserDashboard.setText("View User Dashboard");
        btnViewUserDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewUserDashboardActionPerformed(evt);
            }
        });
        pnlNav.add(btnViewUserDashboard);

        add(pnlNav, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 0, 270, 70));
    }// </editor-fold>//GEN-END:initComponents
public Main parent; // This tells the panel that 'parent' is a Main frame
    private void btnReturnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReturnActionPerformed
    // Safety net: try to find the parent if it's currently null
    if (parent == null) {
        parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    }

    if (parent != null) {
        parent.navigateTo("dashboard");
    } else {
        System.out.println("Debug: Parent is STILL null after attempt.");
    }
 
    }//GEN-LAST:event_btnReturnActionPerformed

    private void btnCartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCartActionPerformed
    // 1. If parent is null, try to find it via the window
    if (this.parent == null) {
        this.parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    }

    // 2. Check if BOTH the parent and the cartPan inside it exist
    if (this.parent != null && this.parent.cartPan != null) {
        // Use currentLoggedInUser which we set in the constructor
        this.parent.cartPan.loadCartItems(currentLoggedInUser);
        this.parent.navigateTo("cartCard");
    } else {
        javax.swing.JOptionPane.showMessageDialog(this, 
            "Error: Cart system not initialized in Main Frame.");
    }
    }//GEN-LAST:event_btnCartActionPerformed

    private void btnViewUserDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewUserDashboardActionPerformed
    // 1. Get the Main parent frame
    Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    
    if (parent != null) {
        // 2. Pass the current user to refresh the dashboard stats
        // This ensures the Donut Chart and Cart Count are updated
        if (parent.userDash != null) {
            parent.userDash.refreshDashboardStats(parent.getCurrentUser());
        }
        
        // 3. Switch to the Dashboard view
        parent.navigateTo("dashboardCard"); 
    }
      // TODO add your handling code here:
    }//GEN-LAST:event_btnViewUserDashboardActionPerformed

    private void btnReturnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnReturnMouseClicked
Main mainFrame = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    mainFrame.showHomeCard();         // TODO add your handling code here:
    }//GEN-LAST:event_btnReturnMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCart;
    private javax.swing.JButton btnReturn;
    private javax.swing.JButton btnViewUserDashboard;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnlGridContainer;
    private javax.swing.JPanel pnlNav;
    // End of variables declaration//GEN-END:variables
}
