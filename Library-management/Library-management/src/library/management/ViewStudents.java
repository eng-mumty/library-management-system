/*
 * ViewStudents.java
 * Student records browser with search functionality
 */
package library.management;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * View and manage all registered students.
 * 
 * @author ruhama
 */
public class ViewStudents extends JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(ViewStudents.class.getName());

    private JTable studentsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> sorter;

    public ViewStudents() {
        initComponents();
        loadStudents();
    }

    private void initComponents() {
        setTitle("View Students - Library Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.X_AXIS));

        JLabel titleLabel = new JLabel("👥 Students Directory");
        titleLabel.setFont(new Font("Inter Black", Font.BOLD, 28));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createHorizontalGlue());

        JLabel backBtn = new JLabel(new javax.swing.ImageIcon(getClass().getResource("/img/close-icon.png")));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose();
            }
        });
        headerPanel.add(backBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        searchPanel.add(searchLabel);

        searchField = new JTextField(30);
        searchField.setFont(new Font("Inter", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                new EmptyBorder(8, 10, 8, 10)));
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                filterTable();
            }
        });
        searchPanel.add(searchField);

        JButton refreshBtn = createButton("🔄 Refresh", new Color(52, 152, 219));
        refreshBtn.addActionListener(e -> loadStudents());
        searchPanel.add(refreshBtn);

        // Table
        String[] columns = { "Student ID", "Name", "Year", "Semester", "Course", "Branch" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentsTable = new JTable(tableModel);
        studentsTable.setFont(new Font("Inter", Font.PLAIN, 13));
        studentsTable.setRowHeight(35);
        studentsTable.getTableHeader().setFont(new Font("Inter Black", Font.BOLD, 13));
        studentsTable.getTableHeader().setBackground(Color.BLACK);
        studentsTable.getTableHeader().setForeground(Color.WHITE);
        studentsTable.setGridColor(new Color(230, 230, 230));
        studentsTable.setSelectionBackground(new Color(155, 89, 182));
        studentsTable.setSelectionForeground(Color.WHITE);

        sorter = new TableRowSorter<>(tableModel);
        studentsTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // Action Buttons Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionPanel.setBackground(Color.WHITE);

        JButton deleteBtn = createButton("🗑️ Delete Selected", new Color(231, 76, 60));
        deleteBtn.addActionListener(e -> deleteSelectedStudent());
        actionPanel.add(deleteBtn);

        JButton viewHistoryBtn = createButton("📋 View Borrowing History", new Color(46, 204, 113));
        viewHistoryBtn.addActionListener(e -> viewBorrowingHistory());
        actionPanel.add(viewHistoryBtn);

        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(actionPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Inter Black", Font.PLAIN, 13));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void loadStudents() {
        tableModel.setRowCount(0);
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
            return;
        }

        try {
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM student ORDER BY student_id");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Object[] row = {
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getInt("year"),
                        rs.getInt("semester"),
                        rs.getString("course"),
                        rs.getString("branch")
                };
                tableModel.addRow(row);
            }
            rs.close();
            pst.close();
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.SEVERE, "Error loading students", e);
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase();

        if (searchText.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }

        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                for (int i = 0; i < entry.getValueCount(); i++) {
                    if (entry.getStringValue(i).toLowerCase().contains(searchText)) {
                        return true;
                    }
                }
                return false;
            }
        });
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete");
            return;
        }

        int modelRow = studentsTable.convertRowIndexToModel(selectedRow);
        String studentId = (String) tableModel.getValueAt(modelRow, 0);
        String studentName = (String) tableModel.getValueAt(modelRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student: " + studentName + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION)
            return;

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null)
            return;

        try {
            PreparedStatement pst = conn.prepareStatement("DELETE FROM student WHERE student_id = ?");
            pst.setString(1, studentId);
            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully");
                loadStudents();
            }
            pst.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting student: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private void viewBorrowingHistory() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student to view history");
            return;
        }

        int modelRow = studentsTable.convertRowIndexToModel(selectedRow);
        String studentId = (String) tableModel.getValueAt(modelRow, 0);
        String studentName = (String) tableModel.getValueAt(modelRow, 1);

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null)
            return;

        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT book_id, book_name, issue_date, due_date, return_date, status " +
                            "FROM issue_history WHERE student_id = ? ORDER BY issue_date DESC");
            pst.setString(1, studentId);
            ResultSet rs = pst.executeQuery();

            StringBuilder history = new StringBuilder();
            history.append("Borrowing History for: ").append(studentName).append("\n\n");

            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                history.append("📖 ").append(rs.getString("book_name"))
                        .append(" (ID: ").append(rs.getString("book_id")).append(")\n")
                        .append("   Issued: ").append(rs.getString("issue_date"))
                        .append(" | Due: ").append(rs.getString("due_date"));

                String status = rs.getString("status");
                if ("RETURNED".equals(status)) {
                    history.append(" | Returned: ").append(rs.getString("return_date"));
                } else {
                    history.append(" | Status: ACTIVE");
                }
                history.append("\n\n");
            }

            if (!hasRecords) {
                history.append("No borrowing records found.");
            }

            JOptionPane.showMessageDialog(this, history.toString(),
                    "Borrowing History", JOptionPane.INFORMATION_MESSAGE);

            rs.close();
            pst.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching history: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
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
        java.awt.EventQueue.invokeLater(() -> new ViewStudents().setVisible(true));
    }
}
