/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
// testing recovery
package main;

import main.profilePanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JViewport;
import main.shopPanel;
import main.inventoryPanel;


/**
 *
 * @author USER
 */
public class Main extends javax.swing.JFrame {
    public UserCollectionPanel collectionPan;
   public userDashboard userDash; // <--- ADD THIS LINE HERE
   public cartPanel cartPan; // <--- Add this so shopPanel can find it!
public shopPanel shopPan;
private DialogueManager dialogueManager = new DialogueManager();
class DialogueLine {
    String characterName;
    String text;
    String imagePath;

    public DialogueLine(String name, String text, String path) {
        this.characterName = name;
        this.text = text;
        this.imagePath = path;
    }
}
private javax.swing.JLabel lblDialogueBG;
private javax.swing.JViewport fishWindow; // Add this line here
private javax.swing.JPanel pnlDialogue; // The dialogue box panel
private javax.swing.JTextArea txtDialogueArea; // The text area for typing
private javax.swing.JLabel lblNameTag;
private javax.swing.JLabel lblPortrait;
    private inventoryPanel invPanel;
    private String currentUser;
    private String currentRole;
    private String loggedInUser;
    private String userRole;
 private profilePanel profilePanelInstance;
    private CardLayout cardLayout;
    private JPanel contentPane;
    private String loggedInUsername; // Assuming you have this
    // Somewhere in the variables declaration at the bottom
private main.UserAdminPanel userAdminPanel1;
    
    // --- MAKE SURE THIS LINE IS HERE ---
    public UserAdminPanel adminPan;
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/aquariumsupplies?allowPublicKeyRetrieval=true&useSSL=false"; // Replace
    private static final String DB_USERNAME = "root";       // Replace
    private static final String DB_PASSWORD = "qwe123!@#";
    private final String LoggedInUsername;
    


    /**
     * Creates new form NewJFrame
     */
    public class DialogueManager {
    private List<DialogueLine> currentScene = new ArrayList<>();
    private int currentLineIndex = 0;

    // This is triggered when you click the Question Mark
    public void loadHelpScene() {
        currentScene.clear();
        currentLineIndex = 0;
        
        // Add as many lines as you want!
        currentScene.add(new DialogueLine("Gold Fish", 
            "Glub! Welcome to the Aquarium Inventory System!.", 
            "/image/8iGEz7d8T-ezgif.com-rotate.gif"));
            
        currentScene.add(new DialogueLine("Sneaky Crab", 
            "Click 'Go To Inventory' to manage your stock. Only Admins can delete items!", 
            "/image/2019-sneaky-crab-animation.gif"));
            
        currentScene.add(new DialogueLine("Wizard Shrimp", 
            "And don't forget to check your profile to update your bio!", 
            "/image/shrimp-magic-ezgif.com-gif-maker.gif"));
    }

    // This fetches the next line when the user clicks the dialogue box
    public DialogueLine getNextLine() {
        if (currentLineIndex < currentScene.size()) {
            return currentScene.get(currentLineIndex++);
        }
        return null; // Signals the end of the conversation
    }
}
    public void showHomeCard() {
    if (cardLayout != null) {
        cardLayout.show(getContentPane(), "card4");
    }
    }
    public void showCard(String cardName) {
    cardLayout.show(getContentPane(), cardName);
}
    

   public void navigateTo(String cardName) {
    // 1. ADDED: Security check for the Admin Panel
    if (cardName.equals("adminCard")) {
        // If the role isn't Admin, block them
        if (!"Admin".equalsIgnoreCase(this.userRole)) {
            javax.swing.JOptionPane.showMessageDialog(this, "Access Denied: Admins Only.");
            return; // Stop right here
        }
        // Load the users from the database into the table
        if (adminPan != null) {
            adminPan.loadAllUsers(); 
        }
    }

    // 2. EXISTING: Check for Dashboard
    if (cardName.equals("dashboard")) {
        if (userDash != null) {
            userDash.refreshDashboardStats(this.currentUser); 
        }
    }
    
    // 3. EXISTING: Check for Collection
  
    // 4. Finally, show the card
    cardLayout.show(getContentPane(), cardName);
}
public String getCurrentUser() {
    return this.currentUser;
} 
    public Main(String username, String role) {
    // 1. Initial Data Setup
    this.currentUser = username;
    this.currentRole = role;
    this.LoggedInUsername = username;
    this.loggedInUser = username;
    this.userRole = role;
    this.userRole = role; // Store the role locally
    // 2. Set Look and Feel
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {
        e.printStackTrace();
    }
    

    // 3. Initialize UI (ONLY CALL THIS ONCE)
    initComponents();
    
    
    
   // 1. Initialize the panel
    userAdminPanel1 = new main.UserAdminPanel();
    
    // 2. Add it to your layout (use 'adminCard' to match your navigateTo logic)
    getContentPane().add(userAdminPanel1, "adminCard");
    
    // 3. IMPORTANT: Tell the panel who its parent is
    // ----------------------------    
    this.cardLayout = (CardLayout) getContentPane().getLayout();
    // --- NOW put your custom listeners here ---
    lblHelp.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            lblHelp.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/d2xcd68-76fdf1a0-282c-4df8-9d9e-7bcbe3b5e964.gif")));
            lblHelp.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent evt) {
            lblHelp.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/d2xcd3j-64166fe4-f8d0-4316-a440-6208cbe0180d-ezgif.com-resize.gif")));
        }

        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            pnlDialogue.setVisible(true);
            dialogueManager.loadHelpScene();
            showNextLine(); 
        }
    });
    
    
    // PASTE THIS IN YOUR CONSTRUCTOR (The public Main(...) section)
jLabel17.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseClicked(java.awt.event.MouseEvent evt) {
        // This calls the code you just fixed!
        Object[] options = {"Inventory", "Shop"};
        int n = javax.swing.JOptionPane.showOptionDialog(null,
            "Where would you like to go?", "Box Portal",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]);

        if (n == javax.swing.JOptionPane.YES_OPTION) {
            cardLayout.show(getContentPane(), "inventoryCard");
        } else {
            cardLayout.show(getContentPane(), "shopCard");
        }
        if ("Admin".equalsIgnoreCase(userRole)) {
        // If they are an Admin, take them to the User Management Panel
        navigateTo("adminCard"); 
    } else {
        // If they are a regular User, take them to the Inventory/Dashboard
        navigateTo("inventoryCard"); 
    }
    }
});

    
   // --- INSIDE THE MAIN CONSTRUCTOR ---


// --- INSIDE THE MAIN CONSTRUCTOR (Add this part) ---
// 1. First, create the Cart Panel object
// Inside the Main constructor
// Inside Main.java after a successful login
// Inside Main.java
userAdminPanel1 = new UserAdminPanel(); // Create the panel
getContentPane().add(userAdminPanel1, "adminCard"); // Add it to the deck with a name
this.userDash = new userDashboard(username); 
getContentPane().add(this.userDash, "dashboardCard");
this.userDash = new userDashboard(LoggedInUsername); // Pass the actual username here
getContentPane().add(this.userDash, "dashboardCard");

this.cartPan = new cartPanel(this); 

// 2. Add it to the window's layout so it has an ID
getContentPane().add(this.cartPan, "cartCard");

// 3. Now initialize the shop (it can now "see" the cart we just made)
this.shopPan = new shopPanel(LoggedInUsername, this);
getContentPane().add(this.shopPan, "shopCard");

// 4. Initialize the Shop Panel
shopPan = new shopPanel(username, this); 
getContentPane().add(shopPan, "shopCard"); // This registers the ID for the portal to find
// 3. Initialize the inventory panel
invPanel = new inventoryPanel();
    invPanel.setInventoryPermissions(role);
    getContentPane().add(invPanel, "inventoryCard");

    profilePanelInstance = new profilePanel(username);
    profilePanelInstance.setPermissions(role);
    getContentPane().add(profilePanelInstance, "profile");

    // 5. Setup Dialogue System
    setupManualLayout(); 
    
    // 6. Window Settings
    setSize(1080, 581); 
    setMinimumSize(new java.awt.Dimension(1080, 581));
    this.setLocationRelativeTo(null);
    
    // 7. Show the Home Screen
    cardLayout.show(getContentPane(), "card4");
    
    // Load data after everything is ready
    SwingUtilities.invokeLater(() -> loadUserProfile()); 
}

    Color navcolor = new Color  (0,204,255);
    Color headcolor = new Color (242, 245, 2);
    
  private void showNextLine() {
     if (isTyping) return; 
    DialogueLine line = dialogueManager.getNextLine();
    
    if (line != null) {
        // 1. Update the Name Tag
        lblNameTag.setText(line.characterName);
        
        // 2. LOAD DYNAMIC IMAGE (Fixes the "stuck on fish" issue)
        // Use line.imagePath instead of a hardcoded string!
        java.net.URL imgURL = getClass().getResource(line.imagePath); 
        
        if (imgURL != null) {
            lblPortrait.setIcon(new javax.swing.ImageIcon(imgURL));
            lblPortrait.setOpaque(false); 
            fishWindow.setViewPosition(new java.awt.Point(0, 0));
        }
        
        // 3. Start the typing animation
        animateDialogue(line.text, txtDialogueArea);
        
        // 4. Ensure the panel is visible and at the front
        pnlDialogue.setVisible(true);
        mainHomePanel.setComponentZOrder(pnlDialogue, 0);
        mainHomePanel.repaint();
        
    } else {
        // No more lines: Hide the cream box
        pnlDialogue.setVisible(false);
    }
}
  
  
private boolean isTyping = false; 
public void animateDialogue(String fullText, javax.swing.JTextArea textArea) {
    isTyping = true; // Set the lock
    textArea.setText(""); 
    
    javax.swing.Timer timer = new javax.swing.Timer(30, null);
    timer.addActionListener(new java.awt.event.ActionListener() {
        private int charIndex = 0;
        @Override
        public void actionPerformed(java.awt.event.ActionEvent e) {
            if (charIndex < fullText.length()) {
                textArea.append(String.valueOf(fullText.charAt(charIndex)));
                charIndex++;
            } else {
                timer.stop();
                isTyping = false; // Release the lock when finished
            }
        }
    });
    timer.start();
}
    
     private void loadUserProfile() {
        Connection con = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            String sql = "SELECT profile_picture, bio, theme_preference, gender, age, phone_number, address FROM users WHERE username = ?";
            stmt = con.prepareStatement(sql);
            stmt.setString(1, LoggedInUsername);
            rs = stmt.executeQuery();

            if (rs.next()) {
                String profilePicture = rs.getString("profile_picture");
                String bio = rs.getString("bio");
                String themePreference = rs.getString("theme_preference");
                String gender = rs.getString("gender");
                int age = rs.getInt("age");
                String phoneNumber = rs.getString("phone_number");
                String address = rs.getString("address");

                
                if (profilePicture != null && !profilePicture.isEmpty()) {
                File profileFile = new File(profilePicture);
                profilePanelInstance.getJFileChooser().setSelectedFile(profileFile);
    }
                profilePanelInstance.getjTextArea1().setText(bio);
                profilePanelInstance.getThemeComboBox().setSelectedItem(themePreference);
                profilePanelInstance.getGenderComboBox().setSelectedItem(gender);
                profilePanelInstance.getAgeTextField().setText(String.valueOf(age));
                profilePanelInstance.getNumberTextField().setText(phoneNumber);
                profilePanelInstance.getAddressTextField().setText(address);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading profile: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (con != null) con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
     }
        private void logout() {
        // Display a confirmation dialog
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            // Close the Main form and open the Login form
            Login loginForm = new Login();
            loginForm.setVisible(true);
            this.dispose();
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

        mainHomePanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        showProfileButton = new javax.swing.JButton();
        btnGoToInventory = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        LogoutButton = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lblHelp = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        lblBackground = new javax.swing.JLabel();
        profileCard = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new java.awt.CardLayout());

        mainHomePanel.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI Light", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 0));
        jLabel1.setText("Login");
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel1MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel1MouseExited(evt);
            }
        });
        mainHomePanel.add(jLabel1);
        jLabel1.setBounds(160, 40, 59, 32);

        jLabel18.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/FlowerPowerPinkSticker-ezgif.com-resize.gif"))); // NOI18N
        jLabel18.setText("jLabel18");
        mainHomePanel.add(jLabel18);
        jLabel18.setBounds(290, 30, 80, 80);

        showProfileButton.setFont(new java.awt.Font("Tempus Sans ITC", 1, 18)); // NOI18N
        showProfileButton.setText("Show Profile");
        showProfileButton.setBorder(null);
        showProfileButton.setBorderPainted(false);
        showProfileButton.setContentAreaFilled(false);
        showProfileButton.setFocusPainted(false);
        showProfileButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showProfileButtonActionPerformed(evt);
            }
        });
        mainHomePanel.add(showProfileButton);
        showProfileButton.setBounds(910, 30, 140, 105);

        btnGoToInventory.setFont(new java.awt.Font("Tempus Sans ITC", 1, 23)); // NOI18N
        btnGoToInventory.setText("Go To Inventory");
        btnGoToInventory.setBorderPainted(false);
        btnGoToInventory.setContentAreaFilled(false);
        btnGoToInventory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGoToInventory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGoToInventoryActionPerformed(evt);
            }
        });
        mainHomePanel.add(btnGoToInventory);
        btnGoToInventory.setBounds(340, 400, 210, 38);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 22)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 0));
        jLabel2.setText("Register");
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel2MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel2MouseExited(evt);
            }
        });
        mainHomePanel.add(jLabel2);
        jLabel2.setBounds(140, 80, 90, 30);

        LogoutButton.setText("Logout");
        LogoutButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                LogoutButtonActionPerformed(evt);
            }
        });
        mainHomePanel.add(LogoutButton);
        LogoutButton.setBounds(1010, 190, 72, 23);

        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/FlowersSpringSticker-ezgif.com-resize.gif"))); // NOI18N
        jLabel19.setText("jLabel19");
        mainHomePanel.add(jLabel19);
        jLabel19.setBounds(70, 390, 200, 200);

        jLabel12.setFont(new java.awt.Font("Segoe UI Historic", 1, 24)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 51, 0));
        jLabel12.setText("Aquarium");
        mainHomePanel.add(jLabel12);
        jLabel12.setBounds(10, 10, 110, 40);

        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/ns5wyc5l53931.gif"))); // NOI18N
        jLabel11.setText("jLabel11");
        mainHomePanel.add(jLabel11);
        jLabel11.setBounds(0, 80, 230, 400);

        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/5575474-cranes-origami-scales-waves-sea-ocean-abstract-geometric-japanese-asian-pettern-aqua-blue-turquoise-r-by-ekaterinap.jpg"))); // NOI18N
        jLabel14.setText("jLabel14");
        mainHomePanel.add(jLabel14);
        jLabel14.setBounds(290, 30, 80, 90);
        jLabel15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/Tribal.jpg"))); // NOI18N
        jLabel15.setText("jLabel15");
        mainHomePanel.add(jLabel15);
        jLabel15.setBounds(280, 150, 100, 110);

        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/8iGEz7d8T-ezgif.com-resize.gif"))); // NOI18N
        jLabel16.setText("jLabel16");
        mainHomePanel.add(jLabel16);
        jLabel16.setBounds(660, 20, 300, 200);

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/2019-sneaky-crab-animation.gif"))); // NOI18N
        jLabel8.setText("jLabel8");
        mainHomePanel.add(jLabel8);
        jLabel8.setBounds(280, 430, 160, 120);

        lblHelp.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/d2xcd3j-64166fe4-f8d0-4316-a440-6208cbe0180d-ezgif.com-resize.gif"))); // NOI18N
        lblHelp.setText("jLabel10");
        lblHelp.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lblHelpMouseEntered(evt);
            }
        });
        mainHomePanel.add(lblHelp);
        lblHelp.setBounds(890, 240, 140, 160);

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/output-onlinegiftools.gif"))); // NOI18N
        jLabel9.setText("jLabel9");
        mainHomePanel.add(jLabel9);
        jLabel9.setBounds(860, 330, 220, 220);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 255, 204));
        jLabel13.setText("Equipments");
        mainHomePanel.add(jLabel13);
        jLabel13.setBounds(40, 40, 94, 25);

        jPanel5.setBackground(new java.awt.Color(255, 51, 0));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );

        mainHomePanel.add(jPanel5);
        jPanel5.setBounds(270, 0, 10, 30);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/Tribal.jpg"))); // NOI18N
        jLabel6.setText("jLabel6");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        mainHomePanel.add(jPanel1);
        jPanel1.setBounds(220, 0, 20, 550);

        jPanel2.setBackground(new java.awt.Color(255, 255, 0));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 980, Short.MAX_VALUE)
        );

        mainHomePanel.add(jPanel2);
        jPanel2.setBounds(270, 260, 0, 980);

        jPanel3.setBackground(new java.awt.Color(0, 204, 204));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 120, Short.MAX_VALUE)
        );

        mainHomePanel.add(jPanel3);
        jPanel3.setBounds(270, 150, 10, 120);

        jPanel4.setBackground(new java.awt.Color(204, 0, 204));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 80, Short.MAX_VALUE)
        );

        mainHomePanel.add(jPanel4);
        jPanel4.setBounds(270, 420, 10, 80);

        jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/giphy3-ezgif.com-resize.gif"))); // NOI18N
        jLabel17.setText("jLabel17");
        jLabel17.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseClicked(java.awt.event.MouseEvent evt) {
        Object[] options = {"Inventory", "Shop"};
        int n = javax.swing.JOptionPane.showOptionDialog(null,
            "Where would you like to go?", "Box Portal",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]);

        if (n == javax.swing.JOptionPane.YES_OPTION) {
            navigateTo("inventoryCard"); // Use navigateTo for consistency
        } else if (n == javax.swing.JOptionPane.NO_OPTION) {
            navigateTo("shopCard"); // This will now stay on the Shop!
        }
        // REMOVED: The if("Admin".equalsIgnoreCase(userRole)) block that was overriding the choice
    }
});
        mainHomePanel.add(jLabel17);
        jLabel17.setBounds(250, 240, 430, 350);

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/retro-70s-zig-zag-chevrons-pattern-vintage-seamless-design-photo-photos-big.jpg"))); // NOI18N
        jLabel7.setText("jLabel7");
        mainHomePanel.add(jLabel7);
        jLabel7.setBounds(230, 0, 40, 550);

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/5575474-cranes-origami-scales-waves-sea-ocean-abstract-geometric-japanese-asian-pettern-aqua-blue-turquoise-r-by-ekaterinap.jpg"))); // NOI18N
        jLabel3.setText("jLabel3");
        mainHomePanel.add(jLabel3);
        jLabel3.setBounds(-150, -20, 430, 530);

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/5575474-cranes-origami-scales-waves-sea-ocean-abstract-geometric-japanese-asian-pettern-aqua-blue-turquoise-r-by-ekaterinap.jpg"))); // NOI18N
        jLabel5.setText("jLabel5");
        mainHomePanel.add(jLabel5);
        jLabel5.setBounds(0, 490, 220, 60);

        lblBackground.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/661980c1f6ed5448d6825d5920048bbb.gif"))); // NOI18N
        lblBackground.setText("jLabel4");
        mainHomePanel.add(lblBackground);
        lblBackground.setBounds(280, -10, 800, 560);

        getContentPane().add(mainHomePanel, "card4");

        javax.swing.GroupLayout profileCardLayout = new javax.swing.GroupLayout(profileCard);
        profileCard.setLayout(profileCardLayout);
        profileCardLayout.setHorizontalGroup(
            profileCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1080, Short.MAX_VALUE)
        );
        profileCardLayout.setVerticalGroup(
            profileCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 560, Short.MAX_VALUE)
        );

        getContentPane().add(profileCard, "card5");

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
Login log = new Login();
log.setVisible(true);
this.dispose();
    }//GEN-LAST:event_jLabel1MouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
Register log = new Register();
log.setVisible(true);
this.dispose();// TODO add your handling code here:        // TODO add your handling code here:
    }//GEN-LAST:event_jLabel2MouseClicked

    private void jLabel1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseEntered
         jLabel1.setForeground(navcolor);
    }//GEN-LAST:event_jLabel1MouseEntered

    private void jLabel1MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseExited
        jLabel1.setForeground(headcolor);
    }//GEN-LAST:event_jLabel1MouseExited

    private void jLabel2MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseEntered
        jLabel2.setForeground(navcolor);
    }//GEN-LAST:event_jLabel2MouseEntered

    private void jLabel2MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseExited
        jLabel2.setForeground(headcolor);
    }//GEN-LAST:event_jLabel2MouseExited

    private void LogoutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LogoutButtonActionPerformed
  logout();        // TODO add your handling code here:
    }//GEN-LAST:event_LogoutButtonActionPerformed

    private void showProfileButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showProfileButtonActionPerformed
       // 1. Check if the user has Admin privileges
    if ("Admin".equalsIgnoreCase(userRole)) {
        Object[] options = {"View Profile", "Admin Panel", "Cancel"};
        
        int n = javax.swing.JOptionPane.showOptionDialog(this,
            "Welcome, Admin! Which section would you like to access?", 
            "Profile Portal",
            javax.swing.JOptionPane.YES_NO_CANCEL_OPTION, 
            javax.swing.JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]);

        if (n == 0) {
            // View Profile
            cardLayout.show(getContentPane(), "profile"); 
        } else if (n == 1) {
            // Go to Admin Panel
            navigateTo("adminCard");
        }
        // If n == 2 or the dialog is closed, nothing happens (remains on home)
        
    } else {
        // 2. REGULAR USER: Take them straight to their profile without asking
        cardLayout.show(getContentPane(), "profile"); 
    }
    }
    private void btnGoToInventoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGoToInventoryActionPerformed
    System.out.println("Portal button clicked.");
        if ("Admin".equalsIgnoreCase(userRole)) {
        Object[] options = {"Inventory", "Shop", "Admin Panel"};
        
        // 2. Use Main.this so the dialog knows where to pop up
        int n = javax.swing.JOptionPane.showOptionDialog(Main.this,
            "Welcome, Admin! Where would you like to go?", "Portal",
            javax.swing.JOptionPane.YES_NO_CANCEL_OPTION, 
            javax.swing.JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]);

        if (n == 0) navigateTo("inventoryCard");
        else if (n == 1) navigateTo("shopCard"); // THIS is the Shop trigger
        else if (n == 2) navigateTo("adminCard");
        
     } else {

      // --- REGULAR USER VIEW: Updated Logic ---
Object[] options = {"Inventory", "Shop"};

int n = javax.swing.JOptionPane.showOptionDialog(this,
    "Where would you like to go?", "Portal",
    javax.swing.JOptionPane.DEFAULT_OPTION, // Use default to avoid Yes/No confusion
    javax.swing.JOptionPane.QUESTION_MESSAGE,
    null, options, options[0]);

if (n == 0) {
    navigateTo("inventoryCard");
} else if (n == 1) {
    navigateTo("shopCard");
} 
    }
    }

    private void lblHelpMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblHelpMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_lblHelpMouseEntered

    /**
     * @param args the command line arguments
     */
    // Inside Main.java

private void startFadeOut(javax.swing.JWindow window) {
    javax.swing.Timer fadeTimer = new javax.swing.Timer(50, new java.awt.event.ActionListener() {
        private float opacity = 1.0f;
        @Override
        public void actionPerformed(java.awt.event.ActionEvent e) {
            opacity -= 0.05f;
            if (opacity <= 0.0f) {
                ((javax.swing.Timer)e.getSource()).stop();
                window.dispose();
                setVisible(true); // Reveal your main 1080x581 Aquarium
            } else {
                window.setOpacity(opacity);
            }
        }
    });
    fadeTimer.start();
}

    private void setupManualLayout() {
    // 1. INITIALIZE ALL COMPONENTS ONCE
    pnlDialogue = new javax.swing.JPanel();
    lblDialogueBG = new javax.swing.JLabel();
    fishWindow = new javax.swing.JViewport();
    lblPortrait = new javax.swing.JLabel();
    lblNameTag = new javax.swing.JLabel("Guide Fish");
    txtDialogueArea = new javax.swing.JTextArea();

    // 2. CONFIGURE THE MAIN DIALOGUE PANEL
    pnlDialogue.setLayout(null);
    pnlDialogue.setOpaque(false);
    pnlDialogue.setBounds(280, 400, 800, 150); 
    pnlDialogue.setBackground(new Color(247, 232, 195)); // Bright Cyan
    pnlDialogue.setOpaque(true); // MUST be true to show the color!
    pnlDialogue.setVisible(false);

    // 3. CONFIGURE THE VIEWPORT AND PORTRAIT
    fishWindow.setBounds(15, 10, 130, 130); 
    fishWindow.setOpaque(false);
    lblPortrait.setSize(130, 130);
    lblPortrait.setOpaque(false);
    fishWindow.setView(lblPortrait);
    
    // 6. ADD EVERYTHING TO THE PANEL (ORDER MATTERS)
    pnlDialogue.add(lblNameTag);
    pnlDialogue.add(txtDialogueArea);
    pnlDialogue.add(fishWindow);
    pnlDialogue.add(lblDialogueBG); // The "Floor" image added last


    // 4. CONFIGURE THE TEXT ELEMENTS
    lblNameTag.setFont(new java.awt.Font("Segoe UI", 1, 14));
    lblNameTag.setForeground(Color.BLACK);
    lblNameTag.setBounds(170, 15, 200, 20);
    
    javax.swing.JLabel lblNext = new javax.swing.JLabel("▼"); // A small down arrow
lblNext.setFont(new java.awt.Font("Segoe UI", 1, 14));
lblNext.setForeground(new Color(100, 100, 100)); // Subtle grey
lblNext.setBounds(770, 120, 20, 20); // Positioned at the bottom-right corner
pnlDialogue.add(lblNext);


javax.swing.Timer moveTimer = new javax.swing.Timer(100, new java.awt.event.ActionListener() {
    private int deltaY = 1;
    private int count = 0;

    @Override
    public void actionPerformed(java.awt.event.ActionEvent e) {
        if (pnlDialogue.isVisible()) {
            // Get current bounds and shift slightly
            java.awt.Rectangle r = lblNext.getBounds();
            lblNext.setBounds(r.x, r.y + deltaY, r.width, r.height);
            
            count++;
            if (count >= 5) { // Reverse direction every 5 ticks
                deltaY *= -1;
                count = 0;
            }
        }
    }
});
moveTimer.start();



  
    txtDialogueArea.setBounds(170, 45, 580, 90);
    txtDialogueArea.setOpaque(false); 
    txtDialogueArea.setForeground(Color.BLACK);
    txtDialogueArea.setEditable(false);
    txtDialogueArea.setLineWrap(true);
    txtDialogueArea.setWrapStyleWord(true);
    txtDialogueArea.setFont(new java.awt.Font("Segoe UI", 0, 16));

    // 8. ADD DIALOGUE PANEL TO THE MAIN HOME PANEL
    mainHomePanel.add(pnlDialogue);
    mainHomePanel.setComponentZOrder(pnlDialogue, 0); // Put dialogue in absolute front

    // 9. SINGLE MOUSE LISTENER
    java.awt.event.MouseAdapter continueAction = new java.awt.event.MouseAdapter() {
    @Override
    public void mouseClicked(java.awt.event.MouseEvent evt) {
        showNextLine();
        mainHomePanel.repaint();
    }
};

// 2. Apply it to BOTH the panel and the text area
pnlDialogue.addMouseListener(continueAction);
txtDialogueArea.addMouseListener(continueAction);

// 3. Make it obvious it's clickable by changing the cursor
pnlDialogue.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
txtDialogueArea.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

    // IMPORTANT: Add the dialogue panel to your main background panel
    mainHomePanel.add(pnlDialogue);
    
    // Set Z-Order: Bring dialogue to the very front so it's not hidden by the GIF
    mainHomePanel.setComponentZOrder(pnlDialogue, 0);

    mainHomePanel.setLayout(null); // Keep your pixel coordinates perfect

    mainHomePanel.add(showProfileButton);

    mainHomePanel.add(jLabel13);

    mainHomePanel.add(LogoutButton);

    mainHomePanel.add(jLabel12);

    mainHomePanel.add(jLabel11);


    mainHomePanel.add(jLabel14);


    mainHomePanel.add(jLabel15);

    mainHomePanel.add(jLabel1);

    
    mainHomePanel.add(jLabel2);

    mainHomePanel.add(jPanel5);

    mainHomePanel.add(jPanel1);

    mainHomePanel.add(jPanel2);

    mainHomePanel.add(jPanel3);

    mainHomePanel.add(jPanel4);

    mainHomePanel.add(jLabel7);

    mainHomePanel.add(jLabel3);

    mainHomePanel.add(jLabel5);

    mainHomePanel.add(lblBackground);
}
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
               Main myApp = new Main("", ""); 
            myApp.setVisible(false);      // Keep the main window hidden first
            myApp.startAnimatedIntro();   // Start the animation!
            }
        });
    }
    public void startAnimatedIntro() {
    javax.swing.JWindow intro = new javax.swing.JWindow();
    intro.setAlwaysOnTop(true); // <--- Add this
    intro.setLayout(new java.awt.BorderLayout());
    intro.setBackground(new java.awt.Color(0, 0, 0, 0)); // Allows transparency

    // 1. The Intro GIF
    javax.swing.JLabel background = new javax.swing.JLabel(
        new javax.swing.ImageIcon(getClass().getResource("/image/Water River Sticker by Yog Joshi Art.gif"))
    );
    intro.add(background, java.awt.BorderLayout.CENTER);

    // 2. The Loading Bar (The "Water Tank")
    javax.swing.JProgressBar loadingBar = new javax.swing.JProgressBar(0, 100);
    loadingBar.setPreferredSize(new java.awt.Dimension(intro.getWidth(), 20));
    loadingBar.setForeground(new java.awt.Color(0, 153, 255)); // Deep ocean blue
    loadingBar.setBackground(new java.awt.Color(204, 255, 255)); // Light water color
    loadingBar.setBorderPainted(false);
    loadingBar.setStringPainted(true);
    loadingBar.setString("Filling the tank...");
    intro.add(loadingBar, java.awt.BorderLayout.SOUTH);

    intro.pack();
    intro.setLocationRelativeTo(null);
    intro.setVisible(true);
    intro.toFront(); // <--- Add this

    // 3. Timer to fill the loading bar
    javax.swing.Timer progressTimer = new javax.swing.Timer(40, new java.awt.event.ActionListener() {
        private int progress = 0;
        @Override
        public void actionPerformed(java.awt.event.ActionEvent e) {
            progress += 1;
            loadingBar.setValue(progress);
            if (progress >= 100) {
                ((javax.swing.Timer)e.getSource()).stop();
                startFadeOut(intro); // Call the fade logic
            }
        }
    });
    progressTimer.start();
}
    public String getLoggedInUsername() {
    // This should return the variable you use to store 
    // the name of the user who just logged in.
    return this.LoggedInUsername; 
}
    
    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton LogoutButton;
    private javax.swing.JButton btnGoToInventory;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JLabel lblBackground;
    private javax.swing.JLabel lblHelp;
    private javax.swing.JPanel mainHomePanel;
    private javax.swing.JPanel profileCard;
    private javax.swing.JButton showProfileButton;
    // End of variables declaration//GEN-END:variables
}
