/*
 * IssueHistory.java
 * Transaction history log showing all book issues and returns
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * View all issue/return transactions with filtering.
 * 
 * @author ruhama
 */
public class IssueHistory extends JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(IssueHistory.class.getName());

    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private TableRowSorter<DefaultTableModel> sorter;

    public IssueHistory() {
        initComponents();
        loadHistory();
    }

    private void initComponents() {
        setTitle("Issue History - Library Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.X_AXIS));

        JLabel titleLabel = new JLabel("📋 Issue History");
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

        searchField = new JTextField(20);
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

        statusFilter = new JComboBox<>(new String[] { "All", "ACTIVE", "RETURNED" });
        statusFilter.setFont(new Font("Inter", Font.PLAIN, 14));
        statusFilter.addActionListener(e -> filterTable());
        searchPanel.add(statusFilter);

        JButton refreshBtn = createButton("🔄 Refresh", new Color(52, 152, 219));
        refreshBtn.addActionListener(e -> loadHistory());
        searchPanel.add(refreshBtn);

        // Table
        String[] columns = { "ID", "Book ID", "Book Name", "Student ID", "Student Name",
                "Issue Date", "Due Date", "Return Date", "Fine (ETB)", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("Inter", Font.PLAIN, 12));
        historyTable.setRowHeight(32);
        historyTable.getTableHeader().setFont(new Font("Inter Black", Font.BOLD, 12));
        historyTable.getTableHeader().setBackground(Color.BLACK);
        historyTable.getTableHeader().setForeground(Color.WHITE);
        historyTable.setGridColor(new Color(230, 230, 230));
        historyTable.setSelectionBackground(new Color(230, 126, 34));
        historyTable.setSelectionForeground(Color.WHITE);

        // Color status column
        historyTable.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value != null ? value.toString() : "";
                if (!isSelected) {
                    if ("ACTIVE".equals(status)) {
                        setBackground(new Color(230, 126, 34));
                        setForeground(Color.WHITE);
                    } else if ("RETURNED".equals(status)) {
                        setBackground(new Color(46, 204, 113));
                        setForeground(Color.WHITE);
                    } else {
                        setBackground(Color.WHITE);
                        setForeground(Color.BLACK);
                    }
                }
                setHorizontalAlignment(CENTER);
                return this;
            }
        });

        sorter = new TableRowSorter<>(tableModel);
        historyTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // Summary Panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        summaryPanel.setBackground(new Color(245, 245, 245));
        summaryPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(summaryPanel, BorderLayout.SOUTH);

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

    private void loadHistory() {
        tableModel.setRowCount(0);
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
            return;
        }

        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT * FROM issue_history ORDER BY issue_date DESC, id DESC");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("id"),
                        rs.getString("book_id"),
                        rs.getString("book_name"),
                        rs.getString("student_id"),
                        rs.getString("student_name"),
                        rs.getString("issue_date"),
                        rs.getString("due_date"),
                        rs.getString("return_date") != null ? rs.getString("return_date") : "-",
                        rs.getDouble("fine_amount"),
                        rs.getString("status")
                };
                tableModel.addRow(row);
            }
            rs.close();
            pst.close();
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.SEVERE, "Error loading history", e);
            JOptionPane.showMessageDialog(this, "Error loading history: " + e.getMessage());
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
                // Status filter (column 9)
                if (!"All".equals(status)) {
                    String rowStatus = entry.getStringValue(9);
                    if (!status.equals(rowStatus)) {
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
        java.awt.EventQueue.invokeLater(() -> new IssueHistory().setVisible(true));
    }
}
