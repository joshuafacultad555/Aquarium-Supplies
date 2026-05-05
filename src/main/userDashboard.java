/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package main;

// 1. Database & SQL Imports (For the Table and Stats)
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp; // Specifically for the purchase date

// 2. UI & Table Imports
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// 3. Formatting & Utilities
import java.text.SimpleDateFormat;
/**
 *
 * @author USER
 */
public class userDashboard extends javax.swing.JPanel {
private String currentUser;
 private static final String DB_URL = "jdbc:mysql://localhost:3306/aquariumsupplies?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "qwe123!@#";
    private double currentTotalValue = 0;
private int currentCartCount = 0;
private final double BUDGET_LIMIT = 5000.0; // The max value for your chart

public userDashboard(String username) {
    this.currentUser = username;
    initComponents();
    // Make it transparent so your Main aquarium background shows through
    setOpaque(false); 
    
   // Finalize UI layout and load initial data
       // 1. REMOVE the old yellow panel created by NetBeans
    this.remove(jPanel1); 

    // 2. CREATE the new chart panel
    jPanel1 = new javax.swing.JPanel() {
        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            java.awt.Graphics2D g2d = (java.awt.Graphics2D) g;
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw Background Circle
            g2d.setColor(new java.awt.Color(240, 240, 240));
            g2d.fillOval(50, 50, 200, 200);

            // Calculate Angle for the Chart (Budget usage)
            double percent = Math.min(currentTotalValue / BUDGET_LIMIT, 1.0);
            int angle = (int) (percent * 360);

            // Draw Progress Arc
            g2d.setColor(new java.awt.Color(46, 204, 113)); // Professional Green
            g2d.fillArc(50, 50, 200, 200, 90, -angle);

            // Draw Center Hole (makes it a donut chart)
            g2d.setColor(new java.awt.Color(255, 204, 0)); // Match your yellow bg
            g2d.fillOval(75, 75, 150, 150);

            // Draw Text in the center
            g2d.setColor(java.awt.Color.BLACK);
            g2d.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
            String txt = (int)(percent * 100) + "%";
            g2d.drawString(txt, 130, 155);
        }
    };
    // Re-apply bounds since we re-created the panel
    jPanel1.setBounds(330, 70, 300, 300);
    jPanel1.setBackground(new java.awt.Color(255, 204, 0));
    add(jPanel1);
jScrollPane1.setBounds(20, 120, 350, 300);

    // ---------------------------

    refreshDashboardStats(username);
}
    
public void updateOwnedCount(String username) {
    String sql = "SELECT COUNT(*) FROM user_inventory WHERE username = ?";
    
    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
         PreparedStatement pst = con.prepareStatement(sql)) {
        
        pst.setString(1, username);
        ResultSet rs = pst.executeQuery();
        
        if (rs.next()) {
            int count = rs.getInt(1);
            // Changed from lblItemsOwned to lblFishCount to match your variables
            lblFishCount.setText("Items Owned: " + count); 
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
    // Initial update so it doesn't show "jLabel2" when it opens
   

// Keep an empty one just in case the NetBeans Design tab needs it to load
public userDashboard() {
    initComponents();
}

public void refreshDashboardStats(String username) {
    this.currentUser = username;
    jLabel1.setText("Welcome, " + username + "!");
    updateOwnedCount(username); 
    loadOwnedFishTable(username); // <--- Add this line here!

// Change the query inside refreshDashboardStats
String query = "SELECT COUNT(*), SUM(p.price) FROM products p " +
               "JOIN user_inventory ui ON p.id = ui.fish_id " +
               "WHERE ui.username = ?";    
    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
         PreparedStatement pst = con.prepareStatement(query)) {
        
        pst.setString(1, username);
        ResultSet rs = pst.executeQuery();
        
        if (rs.next()) {
            currentCartCount = rs.getInt(1);
            currentTotalValue = rs.getDouble(2); // This value feeds your chart
            
            lblCartCount.setText("Items in Cart: " + currentCartCount);
            lblTotalSpend.setText(String.format("Total in Cart: $%.2f", currentTotalValue));
        }
        
        // CRITICAL: This tells Java to redraw the donut chart with new data
        jPanel1.repaint(); 
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
public void loadOwnedFishTable(String user) {
    DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
    model.setRowCount(0);
    model.setColumnIdentifiers(new String[]{"Fish Name", "Date Acquired"});

    String sql = "SELECT p.name, ui.purchase_date FROM products p " +
                 "JOIN user_inventory ui ON p.id = ui.fish_id " +
                 "WHERE ui.username = ?";

    try (Connection con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
         PreparedStatement pst = con.prepareStatement(sql)) {
        
        pst.setString(1, user);
        ResultSet rs = pst.executeQuery();
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");

        while (rs.next()) {
            java.sql.Timestamp ts = rs.getTimestamp("purchase_date");
            String formattedDate = (ts != null) ? sdf.format(ts) : "N/A";

            model.addRow(new Object[]{
                rs.getString("name"),
                formattedDate
            });
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

    /**
     * Creates new form userDashboad
     */

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnBack = new javax.swing.JButton();
        lblCartCount = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        lblFishCount = new javax.swing.JLabel();
        lblTotalSpend = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();

        setLayout(null);

        jLabel1.setText("jLabel1");
        add(jLabel1);
        jLabel1.setBounds(140, 10, 180, 16);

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
        jScrollPane1.setBounds(10, 70, 380, 330);

        btnBack.setText("Back to Shop");
        btnBack.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnBackMouseClicked(evt);
            }
        });
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        add(btnBack);
        btnBack.setBounds(540, 30, 110, 23);

        lblCartCount.setText("Cart");
        add(lblCartCount);
        lblCartCount.setBounds(40, 40, 130, 30);

        jPanel1.setBackground(new java.awt.Color(255, 204, 0));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 450, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        add(jPanel1);
        jPanel1.setBounds(450, 80, 450, 300);

        lblFishCount.setText("Fish");
        add(lblFishCount);
        lblFishCount.setBounds(210, 50, 110, 16);

        lblTotalSpend.setText("jLabel2");
        add(lblTotalSpend);
        lblTotalSpend.setBounds(330, 50, 170, 16);

        jLabel3.setText("jLabel3");
        add(jLabel3);
        jLabel3.setBounds(410, 20, 37, 16);

        btnRefresh.setText("View My Purchase");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        add(btnRefresh);
        btnRefresh.setBounds(520, 0, 150, 23);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBackMouseClicked
 // Find the Main window that is holding this panel
    Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    if (parent != null) {
        parent.showHomeCard(); // This calls the method you already have in Main.java
    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnBackMouseClicked

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
    Main parent = (Main) javax.swing.SwingUtilities.getWindowAncestor(this);
    if (parent != null) {
        parent.navigateTo("shopCard"); // Goes back to the shop
    }
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
     // Call the refresh method using the current user
    if (currentUser != null) {
        refreshDashboardStats(currentUser);
        
        // Optional: Provide visual feedback that it worked
        System.out.println("Dashboard refreshed for: " + currentUser);
    } else {
        System.out.println("Error: No user logged in to refresh stats.");
    }
    }//GEN-LAST:event_btnRefreshActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblCartCount;
    private javax.swing.JLabel lblFishCount;
    private javax.swing.JLabel lblTotalSpend;
    // End of variables declaration//GEN-END:variables
}
