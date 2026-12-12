package ui;

import dao.UserDAO;
import model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private UserDAO userDAO;

    public LoginForm() {
        userDAO = new UserDAO();

        // 1. Basic Window Setup
        setTitle("Login");
        setSize(300, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        
        // 2. Dead-Simple Grid (3 Rows, 2 Columns)
        setLayout(new GridLayout(3, 2, 5, 5));

        // Row 1
        add(new JLabel(" Username:"));
        txtUsername = new JTextField();
        add(txtUsername);

        // Row 2
        add(new JLabel(" Password:"));
        txtPassword = new JPasswordField();
        add(txtPassword);

        // Row 3
        add(new JLabel("")); 
        btnLogin = new JButton("Sign In");
        add(btnLogin);

        // 3. Click Action
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }

        try {
            User user = userDAO.login(username, password);

            if (user != null) {
                // Success: Close login window
                this.dispose();
                
                // Extract role string and numeric user ID from your User object model
                // Note: If your model getters are named slightly differently (like getId() or getRole().name()), match them here.
                String role = user.getRole().toString(); 
                int userId = user.getUserId(); 
                
                // Open the main dashboard passing the routing parameters
                new MainDashboardFrame(user).setVisible(true);
            } else {
                // Fail: Show simple popup
                JOptionPane.showMessageDialog(this, "Wrong password or username!");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error!");
        }
    }
}