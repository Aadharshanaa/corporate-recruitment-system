import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AddJob extends JFrame {
    private JTextField txtTitle, txtSkills, txtVacancies;
    private JTextArea txtDesc;

    public AddJob() {
        setTitle("Add Job Posting");
        setSize(500,400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10,10));
        JPanel form = new JPanel(new GridLayout(4,2,8,8));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        form.add(new JLabel("Title:"));
        txtTitle = new JTextField();
        form.add(txtTitle);

        form.add(new JLabel("Vacancies:"));
        txtVacancies = new JTextField("1");
        form.add(txtVacancies);

        form.add(new JLabel("Skills Required:"));
        txtSkills = new JTextField();
        form.add(txtSkills);

        form.add(new JLabel("Description:"));
        txtDesc = new JTextArea(4, 20);
        JScrollPane sp = new JScrollPane(txtDesc);
        // add description separately
        panel.add(form, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);

        JButton btnSubmit = new JButton("Submit");
        JButton btnClose = new JButton("Close");
        JPanel foot = new JPanel();
        foot.add(btnSubmit);
        foot.add(btnClose);
        panel.add(foot, BorderLayout.SOUTH);

        btnSubmit.addActionListener(e -> saveJob());
        btnClose.addActionListener(e -> dispose());

        add(panel);
    }

    private void saveJob() {
        String title = txtTitle.getText().trim();
        String desc = txtDesc.getText().trim();
        String skills = txtSkills.getText().trim();
        int vac = 1;
        try {
            vac = Integer.parseInt(txtVacancies.getText().trim());
        } catch (NumberFormatException ex) { vac = 1; }

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title required.");
            return;
        }

        String sql = "INSERT INTO job_postings (title, description, skills_required, vacancies) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, desc);
            ps.setString(3, skills);
            ps.setInt(4, vac);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Job added successfully.");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }
}
