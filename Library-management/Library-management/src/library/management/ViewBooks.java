/*
 * ViewBooks.java
 * Book catalog browser with search and filter functionality
 */
package library.management;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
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
import javax.swing.JComboBox;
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
 * View and manage all books in the library.
 * 
 * @author ruhama
 */
public class ViewBooks extends JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(ViewBooks.class.getName());

    private JTable booksTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private TableRowSorter<DefaultTableModel> sorter;

    public ViewBooks() {
        initComponents();
        loadBooks();
    }

    private void initComponents() {
        setTitle("View Books - Library Management");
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

        JLabel titleLabel = new JLabel("📚 Book Catalog");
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

        // Search and Filter Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        searchPanel.add(searchLabel);

        searchField = new JTextField(25);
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

        JLabel filterLabel = new JLabel("Status:");
        filterLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        searchPanel.add(filterLabel);

        statusFilter = new JComboBox<>(new String[] { "All", "Available", "Issued" });
        statusFilter.setFont(new Font("Inter", Font.PLAIN, 14));
        statusFilter.addActionListener(e -> filterTable());
        searchPanel.add(statusFilter);

        JButton refreshBtn = createButton("🔄 Refresh", new Color(52, 152, 219));
        refreshBtn.addActionListener(e -> loadBooks());
        searchPanel.add(refreshBtn);

        // Table
        String[] columns = { "Book ID", "Book Name", "Publisher", "Price", "Year", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        booksTable = new JTable(tableModel);
        booksTable.setFont(new Font("Inter", Font.PLAIN, 13));
        booksTable.setRowHeight(35);
        booksTable.getTableHeader().setFont(new Font("Inter Black", Font.BOLD, 13));
        booksTable.getTableHeader().setBackground(Color.BLACK);
        booksTable.getTableHeader().setForeground(Color.WHITE);
        booksTable.setGridColor(new Color(230, 230, 230));
        booksTable.setSelectionBackground(new Color(52, 152, 219));
        booksTable.setSelectionForeground(Color.WHITE);

        sorter = new TableRowSorter<>(tableModel);
        booksTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // Action Buttons Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionPanel.setBackground(Color.WHITE);

        JButton deleteBtn = createButton("🗑️ Delete Selected", new Color(231, 76, 60));
        deleteBtn.addActionListener(e -> deleteSelectedBook());
        actionPanel.add(deleteBtn);

        JButton editBtn = createButton("✏️ Edit Selected", new Color(241, 196, 15));
        editBtn.addActionListener(e -> editSelectedBook());
        actionPanel.add(editBtn);

        // Center panel to hold search and table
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

    private void loadBooks() {
        tableModel.setRowCount(0);
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
            return;
        }

        try {
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM book ORDER BY id");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Object[] row = {
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("publisher"),
                        rs.getDouble("price"),
                        rs.getInt("year"),
                        rs.getString("status")
                };
                tableModel.addRow(row);
            }
            rs.close();
            pst.close();
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.SEVERE, "Error loading books", e);
            JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase();
        String status = (String) statusFilter.getSelectedItem();

        if (searchText.isEmpty() && "All".equals(status)) {
            sorter.setRowFilter(null);
            return;
        }

        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                // Status filter
                if (!"All".equals(status)) {
                    String rowStatus = entry.getStringValue(5);
                    if (!status.equalsIgnoreCase(rowStatus)) {
                        return false;
                    }
                }

                // Search filter
                if (!searchText.isEmpty()) {
                    for (int i = 0; i < entry.getValueCount(); i++) {
                        if (entry.getStringValue(i).toLowerCase().contains(searchText)) {
                            return true;
                        }
                    }
                    return false;
                }

                return true;
            }
        });
    }

    private void deleteSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete");
            return;
        }

        int modelRow = booksTable.convertRowIndexToModel(selectedRow);
        String bookId = (String) tableModel.getValueAt(modelRow, 0);
        String bookName = (String) tableModel.getValueAt(modelRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete book: " + bookName + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION)
            return;

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null)
            return;

        try {
            PreparedStatement pst = conn.prepareStatement("DELETE FROM book WHERE id = ?");
            pst.setString(1, bookId);
            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Book deleted successfully");
                loadBooks();
            }
            pst.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting book: " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private void editSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book to edit");
            return;
        }

        int modelRow = booksTable.convertRowIndexToModel(selectedRow);
        String bookId = (String) tableModel.getValueAt(modelRow, 0);
        String bookName = (String) tableModel.getValueAt(modelRow, 1);
        String publisher = (String) tableModel.getValueAt(modelRow, 2);

        // Simple edit dialog
        String newName = JOptionPane.showInputDialog(this, "Enter new book name:", bookName);
        if (newName == null || newName.trim().isEmpty())
            return;

        String newPublisher = JOptionPane.showInputDialog(this, "Enter new publisher:", publisher);
        if (newPublisher == null || newPublisher.trim().isEmpty())
            return;

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null)
            return;

        try {
            PreparedStatement pst = conn.prepareStatement(
                    "UPDATE book SET name = ?, publisher = ? WHERE id = ?");
            pst.setString(1, newName);
            pst.setString(2, newPublisher);
            pst.setString(3, bookId);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Book updated successfully");
                loadBooks();
            }
            pst.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating book: " + e.getMessage());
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
        java.awt.EventQueue.invokeLater(() -> new ViewBooks().setVisible(true));
    }
}
