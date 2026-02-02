/*
 * IssueBookForm.java
 * Enhanced Issue Book form with date spinners for easy date selection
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
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;

/**
 * Enhanced Issue Book form with date spinners.
 * 
 * @author ruhama
 */
public class IssueBookForm extends JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(IssueBookForm.class.getName());

    private JTextField bookIdField;
    private JTextField bookNameField;
    private JTextField studentIdField;
    private JSpinner issueDateSpinner;
    private JSpinner dueDateSpinner;

    public IssueBookForm() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Issue Book - Library Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.X_AXIS));

        JLabel titleLabel = new JLabel("📤 Issue Book");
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
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Book ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(createLabel("Book ID:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        bookIdField = createTextField();
        bookIdField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                autoFillBookName();
            }
        });
        formPanel.add(bookIdField, gbc);

        // Book Name (auto-filled)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(createLabel("Book Name:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        bookNameField = createTextField();
        bookNameField.setEditable(false);
        bookNameField.setBackground(new Color(245, 245, 245));
        formPanel.add(bookNameField, gbc);

        // Student ID
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(createLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        studentIdField = createTextField();
        formPanel.add(studentIdField, gbc);

        // Issue Date (Spinner)
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(createLabel("Issue Date:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        issueDateSpinner = createDateSpinner();
        formPanel.add(issueDateSpinner, gbc);

        // Due Date (Spinner)
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(createLabel("Due Date:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        // Set default due date to 14 days from now
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14);
        dueDateSpinner = createDateSpinner();
        dueDateSpinner.setValue(cal.getTime());
        formPanel.add(dueDateSpinner, gbc);

        // Issue Button
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(25, 10, 10, 10);
        JButton issueBtn = createButton("📤 Issue Book", Color.BLACK);
        issueBtn.addActionListener(e -> issueBook());
        formPanel.add(issueBtn, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Footer with hint
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(Color.WHITE);
        JLabel hintLabel = new JLabel("💡 Tip: Enter Book ID and it will auto-fill the book name");
        hintLabel.setFont(new Font("Inter", Font.ITALIC, 12));
        hintLabel.setForeground(Color.GRAY);
        footerPanel.add(hintLabel);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter Black", Font.PLAIN, 16));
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

    private JSpinner createDateSpinner() {
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        spinner.setFont(new Font("Inter", Font.PLAIN, 14));
        spinner.setPreferredSize(new Dimension(250, 38));
        return spinner;
    }

    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Inter Black", Font.PLAIN, 16));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(15, 30, 15, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void autoFillBookName() {
        String bookId = bookIdField.getText().trim();
        if (bookId.isEmpty())
            return;

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null)
            return;

        try {
            PreparedStatement pst = conn.prepareStatement("SELECT name, status FROM book WHERE id = ?");
            pst.setString(1, bookId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                bookNameField.setText(rs.getString("name"));
                String status = rs.getString("status");
                if (!"Available".equalsIgnoreCase(status)) {
                    bookNameField.setForeground(Color.RED);
                    bookNameField.setText(rs.getString("name") + " (ALREADY ISSUED)");
                } else {
                    bookNameField.setForeground(Color.BLACK);
                }
            } else {
                bookNameField.setText("Book not found");
                bookNameField.setForeground(Color.RED);
            }
            rs.close();
            pst.close();
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.SEVERE, "Error fetching book", e);
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private void issueBook() {
        String bookId = bookIdField.getText().trim();
        String studentId = studentIdField.getText().trim();
        Date issueDate = (Date) issueDateSpinner.getValue();
        Date dueDate = (Date) dueDateSpinner.getValue();

        if (bookId.isEmpty() || studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Book ID and Student ID are required");
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String issueDateStr = sdf.format(issueDate);
        String dueDateStr = sdf.format(dueDate);

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
            return;
        }

        try {
            // Check book availability
            PreparedStatement checkPst = conn.prepareStatement("SELECT name, status FROM book WHERE id=?");
            checkPst.setString(1, bookId);
            ResultSet rs = checkPst.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Book not found");
                return;
            }

            if (!"Available".equalsIgnoreCase(rs.getString("status"))) {
                JOptionPane.showMessageDialog(this, "Book is already issued");
                return;
            }

            String bookName = rs.getString("name");
            rs.close();
            checkPst.close();

            // Check student exists
            PreparedStatement studentPst = conn.prepareStatement("SELECT name FROM student WHERE student_id=?");
            studentPst.setString(1, studentId);
            ResultSet studentRs = studentPst.executeQuery();

            if (!studentRs.next()) {
                JOptionPane.showMessageDialog(this, "Student not found! Please register first.");
                return;
            }
            String studentName = studentRs.getString("name");
            studentRs.close();
            studentPst.close();

            // Insert into issue table
            PreparedStatement issuePst = conn.prepareStatement(
                    "INSERT INTO issue (book_id, book_name, student_id, issue_date, due_date) VALUES (?, ?, ?, ?, ?)");
            issuePst.setString(1, bookId);
            issuePst.setString(2, bookName);
            issuePst.setString(3, studentId);
            issuePst.setString(4, issueDateStr);
            issuePst.setString(5, dueDateStr);
            issuePst.executeUpdate();
            issuePst.close();

            // Insert into issue_history
            PreparedStatement historyPst = conn.prepareStatement(
                    "INSERT INTO issue_history (book_id, book_name, student_id, student_name, issue_date, due_date, status) VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')");
            historyPst.setString(1, bookId);
            historyPst.setString(2, bookName);
            historyPst.setString(3, studentId);
            historyPst.setString(4, studentName);
            historyPst.setString(5, issueDateStr);
            historyPst.setString(6, dueDateStr);
            historyPst.executeUpdate();
            historyPst.close();

            // Update book status
            PreparedStatement updatePst = conn.prepareStatement("UPDATE book SET status='Issued' WHERE id=?");
            updatePst.setString(1, bookId);
            updatePst.executeUpdate();
            updatePst.close();

            JOptionPane.showMessageDialog(this, "✅ Book issued successfully to " + studentName +
                    "\n\nDue Date: " + dueDateStr);
            clearFields();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private void clearFields() {
        bookIdField.setText("");
        bookNameField.setText("");
        studentIdField.setText("");
        issueDateSpinner.setValue(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14);
        dueDateSpinner.setValue(cal.getTime());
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
        java.awt.EventQueue.invokeLater(() -> new IssueBookForm().setVisible(true));
    }
}
