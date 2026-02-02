/*
 * ReturnBookForm.java
 * Enhanced Return Book form with auto-lookup and fine calculation
 */
package library.management;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Enhanced Return Book form with auto-lookup and fine display.
 * 
 * @author ruhama
 */
public class ReturnBookForm extends JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(ReturnBookForm.class.getName());

    private JTextField bookIdField;
    private JTextField studentIdField;
    private JLabel bookNameLabel;
    private JLabel studentNameLabel;
    private JLabel issueDateLabel;
    private JLabel dueDateLabel;
    private JLabel fineLabel;
    private JButton returnBtn;

    private String currentBookId;
    private String currentStudentId;
    private double calculatedFine = 0.0;

    public ReturnBookForm() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Return Book - Library Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 620);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.X_AXIS));

        JLabel titleLabel = new JLabel("📥 Return Book");
        titleLabel.setFont(new Font("Inter Black", Font.BOLD, 28));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createHorizontalGlue());

        JLabel closeBtn = new JLabel(new javax.swing.ImageIcon(getClass().getResource("/img/close-icon.png")));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose();
            }
        });
        headerPanel.add(closeBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 2),
                new EmptyBorder(30, 40, 30, 40)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Book ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(createLabel("Book ID:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        bookIdField = createTextField();
        formPanel.add(bookIdField, gbc);

        // Student ID
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(createLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        studentIdField = createTextField();
        formPanel.add(studentIdField, gbc);

        // Lookup Button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JButton lookupBtn = createButton("🔍 Lookup Issue Record", new Color(52, 152, 219));
        lookupBtn.addActionListener(e -> lookupIssueRecord());
        formPanel.add(lookupBtn, gbc);

        // Separator
        gbc.gridy = 3;
        gbc.insets = new Insets(20, 10, 10, 10);
        JLabel detailsLabel = new JLabel("📋 Issue Details:");
        detailsLabel.setFont(new Font("Inter Black", Font.BOLD, 16));
        formPanel.add(detailsLabel, gbc);

        // Book Name (display)
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 10, 8, 10);
        formPanel.add(createLabel("Book:"), gbc);
        gbc.gridx = 1;
        bookNameLabel = createInfoLabel("-");
        formPanel.add(bookNameLabel, gbc);

        // Student Name (display)
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(createLabel("Student:"), gbc);
        gbc.gridx = 1;
        studentNameLabel = createInfoLabel("-");
        formPanel.add(studentNameLabel, gbc);

        // Issue Date (display)
        gbc.gridx = 0;
        gbc.gridy = 6;
        formPanel.add(createLabel("Issue Date:"), gbc);
        gbc.gridx = 1;
        issueDateLabel = createInfoLabel("-");
        formPanel.add(issueDateLabel, gbc);

        // Due Date (display)
        gbc.gridx = 0;
        gbc.gridy = 7;
        formPanel.add(createLabel("Due Date:"), gbc);
        gbc.gridx = 1;
        dueDateLabel = createInfoLabel("-");
        formPanel.add(dueDateLabel, gbc);

        // Fine (display)
        gbc.gridx = 0;
        gbc.gridy = 8;
        formPanel.add(createLabel("Fine:"), gbc);
        gbc.gridx = 1;
        fineLabel = createInfoLabel("-");
        fineLabel.setFont(new Font("Inter Black", Font.BOLD, 16));
        formPanel.add(fineLabel, gbc);

        // Return Button
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(25, 10, 10, 10);
        returnBtn = createButton("📥 Return Book", Color.BLACK);
        returnBtn.setEnabled(false);
        returnBtn.addActionListener(e -> returnBook());
        formPanel.add(returnBtn, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(Color.WHITE);
        JLabel hintLabel = new JLabel("💡 Tip: Click 'Lookup' to find the issue record and see fine amount");
        hintLabel.setFont(new Font("Inter", Font.ITALIC, 12));
        hintLabel.setForeground(Color.GRAY);
        footerPanel.add(hintLabel);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter Black", Font.PLAIN, 14));
        return label;
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.PLAIN, 14));
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Inter", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(250, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                new EmptyBorder(8, 10, 8, 10)));
        return field;
    }

    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Inter Black", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 25, 12, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void lookupIssueRecord() {
        String bookId = bookIdField.getText().trim();
        String studentId = studentIdField.getText().trim();

        if (bookId.isEmpty() || studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Book ID and Student ID");
            return;
        }

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
            return;
        }

        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT i.book_name, i.issue_date, i.due_date, s.name as student_name " +
                            "FROM issue i JOIN student s ON i.student_id = s.student_id " +
                            "WHERE i.book_id = ? AND i.student_id = ?");
            pst.setString(1, bookId);
            pst.setString(2, studentId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                currentBookId = bookId;
                currentStudentId = studentId;

                bookNameLabel.setText(rs.getString("book_name"));
                studentNameLabel.setText(rs.getString("student_name"));
                issueDateLabel.setText(rs.getString("issue_date"));

                String dueDateStr = rs.getString("due_date");
                dueDateLabel.setText(dueDateStr);

                // Calculate fine
                LocalDate today = LocalDate.now();
                LocalDate dueDate = LocalDate.parse(dueDateStr);

                if (today.isAfter(dueDate)) {
                    long overdueDays = ChronoUnit.DAYS.between(dueDate, today);
                    calculatedFine = overdueDays * 5.0;
                    fineLabel.setText("⚠️ " + calculatedFine + " ETB (" + overdueDays + " days overdue)");
                    fineLabel.setForeground(new Color(231, 76, 60));
                } else {
                    calculatedFine = 0.0;
                    fineLabel.setText("✓ No fine (returned on time)");
                    fineLabel.setForeground(new Color(46, 204, 113));
                }

                returnBtn.setEnabled(true);

            } else {
                JOptionPane.showMessageDialog(this, "No active issue record found for this book and student");
                resetDetails();
            }

            rs.close();
            pst.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private void returnBook() {
        if (currentBookId == null || currentStudentId == null) {
            JOptionPane.showMessageDialog(this, "Please lookup the issue record first");
            return;
        }

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
            return;
        }

        try {
            // Delete from issue table
            PreparedStatement deletePst = conn.prepareStatement(
                    "DELETE FROM issue WHERE book_id=? AND student_id=?");
            deletePst.setString(1, currentBookId);
            deletePst.setString(2, currentStudentId);
            deletePst.executeUpdate();
            deletePst.close();

            // Update book status
            PreparedStatement updatePst = conn.prepareStatement(
                    "UPDATE book SET status='Available' WHERE id=?");
            updatePst.setString(1, currentBookId);
            updatePst.executeUpdate();
            updatePst.close();

            // Update issue_history
            PreparedStatement historyPst = conn.prepareStatement(
                    "UPDATE issue_history SET return_date=CURDATE(), fine_amount=?, status='RETURNED' " +
                            "WHERE book_id=? AND student_id=? AND status='ACTIVE'");
            historyPst.setDouble(1, calculatedFine);
            historyPst.setString(2, currentBookId);
            historyPst.setString(3, currentStudentId);
            historyPst.executeUpdate();
            historyPst.close();

            String message = "✅ Book returned successfully!";
            if (calculatedFine > 0) {
                message += "\n\n⚠️ Fine to collect: " + calculatedFine + " ETB";
            }
            JOptionPane.showMessageDialog(this, message);

            clearForm();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private void resetDetails() {
        bookNameLabel.setText("-");
        studentNameLabel.setText("-");
        issueDateLabel.setText("-");
        dueDateLabel.setText("-");
        fineLabel.setText("-");
        fineLabel.setForeground(Color.BLACK);
        returnBtn.setEnabled(false);
        currentBookId = null;
        currentStudentId = null;
        calculatedFine = 0.0;
    }

    private void clearForm() {
        bookIdField.setText("");
        studentIdField.setText("");
        resetDetails();
    }

    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new ReturnBookForm().setVisible(true));
    }
}
