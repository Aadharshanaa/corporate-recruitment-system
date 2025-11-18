import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class CandidateRegistration extends JFrame {
    private JTextField txtName, txtEmail, txtContact, txtQual, txtSkills;
    private JComboBox<JobItem> jobCombo;

    public CandidateRegistration() {
        setTitle("Candidate Register & Apply");
        setSize(550, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel p = new JPanel(new BorderLayout(8,8));
        JPanel form = new JPanel(new GridLayout(6,2,8,8));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        form.add(new JLabel("Name:"));
        txtName = new JTextField(); form.add(txtName);

        form.add(new JLabel("Email:"));
        txtEmail = new JTextField(); form.add(txtEmail);

        form.add(new JLabel("Contact:"));
        txtContact = new JTextField(); form.add(txtContact);

        form.add(new JLabel("Qualification:"));
        txtQual = new JTextField(); form.add(txtQual);

        form.add(new JLabel("Skills:"));
        txtSkills = new JTextField(); form.add(txtSkills);

        form.add(new JLabel("Apply For Job:"));
        jobCombo = new JComboBox<>();
        form.add(jobCombo);

        p.add(form, BorderLayout.CENTER);

        JButton btnRegister = new JButton("Register & Apply");
        JButton btnBack = new JButton("Back to Login");
        JPanel foot = new JPanel();
        foot.add(btnRegister);
        foot.add(btnBack);
        p.add(foot, BorderLayout.SOUTH);

        add(p);
        loadJobs();

        btnRegister.addActionListener(e -> registerAndApply());
        btnBack.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
        setVisible(true);
    }

    private void loadJobs() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT job_id, title FROM job_postings")) {
            jobCombo.removeAllItems();
            while (rs.next()) {
                jobCombo.addItem(new JobItem(rs.getInt("job_id"), rs.getString("title")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load jobs: " + ex.getMessage());
        }
    }

    private void registerAndApply() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String contact = txtContact.getText().trim();
        String qual = txtQual.getText().trim();
        String skills = txtSkills.getText().trim();
        JobItem job = (JobItem) jobCombo.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || job == null) {
            JOptionPane.showMessageDialog(this, "Name, Email and Job are required.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            // insert candidate or get existing candidate id by email
            int candidateId = -1;
            String selectSql = "SELECT candidate_id FROM candidates WHERE email=?";
            try (PreparedStatement ps1 = con.prepareStatement(selectSql)) {
                ps1.setString(1, email);
                ResultSet rs = ps1.executeQuery();
                if (rs.next()) {
                    candidateId = rs.getInt("candidate_id");
                }
            }

            if (candidateId == -1) {
                String insertCand = "INSERT INTO candidates (name,email,contact,qualification,skills) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps2 = con.prepareStatement(insertCand, Statement.RETURN_GENERATED_KEYS)) {
                    ps2.setString(1, name);
                    ps2.setString(2, email);
                    ps2.setString(3, contact);
                    ps2.setString(4, qual);
                    ps2.setString(5, skills);
                    ps2.executeUpdate();
                    ResultSet gk = ps2.getGeneratedKeys();
                    if (gk.next()) candidateId = gk.getInt(1);
                }
            }

            // apply
            String applySql = "INSERT INTO applications (candidate_id, job_id, status) VALUES (?,?, 'Applied')";
            try (PreparedStatement ps3 = con.prepareStatement(applySql)) {
                ps3.setInt(1, candidateId);
                ps3.setInt(2, job.id);
                ps3.executeUpdate();
            }

            con.commit();
            JOptionPane.showMessageDialog(this, "Applied successfully for: " + job.title);
            // clear
            txtName.setText(""); txtEmail.setText(""); txtContact.setText(""); txtQual.setText(""); txtSkills.setText("");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }

    // small helper class for job combo
    static class JobItem {
        int id;
        String title;
        JobItem(int id, String title) { this.id = id; this.title = title; }
        public String toString() { return title + " (ID:" + id + ")"; }
    }
}
