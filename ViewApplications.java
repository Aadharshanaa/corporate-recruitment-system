import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewApplications extends JFrame {
    private JTable table;
    private DefaultTableModel model;

    public ViewApplications() {
        setTitle("View Applications");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(new String[]{"App ID", "Candidate", "Email", "Job", "Status"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadApplications());
        add(btnRefresh, BorderLayout.SOUTH);

        loadApplications();
    }

    private void loadApplications() {
        model.setRowCount(0);
        String sql = "SELECT a.app_id, c.name, c.email, j.title, a.status " +
                     "FROM applications a " +
                     "JOIN candidates c ON a.candidate_id = c.candidate_id " +
                     "JOIN job_postings j ON a.job_id = j.job_id " +
                     "ORDER BY a.app_id DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5)
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }
}
