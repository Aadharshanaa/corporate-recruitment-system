import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminDashboard extends JFrame {
    public AdminDashboard() {
        setTitle("Admin Dashboard - Recruitment");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridLayout(1, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JPanel left = new JPanel(new GridLayout(5,1,8,8));
        JButton btnAddJob = new JButton("Add New Job");
        JButton btnViewJobs = new JButton("View All Jobs");
        JButton btnViewApps = new JButton("View Applications");
        JButton btnRefresh = new JButton("Refresh (reload UI)");
        JButton btnLogout = new JButton("Logout");

        left.add(btnAddJob);
        left.add(btnViewJobs);
        left.add(btnViewApps);
        left.add(btnRefresh);
        left.add(btnLogout);

        p.add(left);
        JPanel right = new JPanel(new BorderLayout());
        JLabel lbl = new JLabel("<html><h2>Welcome, Admin</h2><p>Use the options to manage job postings and applications.</p></html>");
        right.add(lbl, BorderLayout.NORTH);
        p.add(right);

        add(p);

        btnAddJob.addActionListener(e -> {
            new AddJob().setVisible(true);
        });

        btnViewJobs.addActionListener(e -> {
            new ViewJobs().setVisible(true);
        });

        btnViewApps.addActionListener(e -> {
            new ViewApplications().setVisible(true);
        });

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });

        btnRefresh.addActionListener(e -> {
            // simple refresh: reopen dashboard
            dispose();
            new AdminDashboard().setVisible(true);
        });
    }
}
