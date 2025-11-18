import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginPage extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginPage() {
        setTitle("Recruitment System - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10,10));
        JPanel fields = new JPanel(new GridLayout(3,2,8,8));
        fields.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        fields.add(new JLabel("Username:"));
        txtUser = new JTextField();
        fields.add(txtUser);

        fields.add(new JLabel("Password:"));
        txtPass = new JPasswordField();
        fields.add(txtPass);

        JButton btnLogin = new JButton("Admin Login");
        JButton btnCandidate = new JButton("Candidate Register / Apply");
        fields.add(btnLogin);
        fields.add(btnCandidate);

        panel.add(fields, BorderLayout.CENTER);
        add(panel);

        btnLogin.addActionListener(e -> adminLogin());
        btnCandidate.addActionListener(e -> {
            dispose();
            new CandidateRegistration().setVisible(true);
        });
        setVisible(true);
    }

    private void adminLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password.");
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM admin WHERE username=? AND password=?")) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login successful.");
                dispose();
                new AdminDashboard().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }
}
