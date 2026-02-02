/*
 * Dashboard.java
 * Main dashboard showing library statistics and quick actions
 */
package library.management;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Dashboard with library statistics and quick access buttons.
 * 
 * @author ruhama
 */
public class Dashboard extends JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(Dashboard.class.getName());

    // Stat labels
    private JLabel totalBooksLabel;
    private JLabel totalStudentsLabel;
    private JLabel issuedBooksLabel;
    private JLabel availableBooksLabel;

    public Dashboard() {
        initComponents();
        loadStatistics();
    }

    private void initComponents() {
        setTitle("Library Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Main panel with white background
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.X_AXIS));

        JLabel titleLabel = new JLabel("📚 Library Dashboard");
        titleLabel.setFont(new Font("Inter Black", Font.BOLD, 32));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createHorizontalGlue());

        JButton logoutBtn = createButton("Logout", new Color(255, 0, 51));
        logoutBtn.addActionListener(e -> {
            new SignIn().setVisible(true);
            dispose();
        });
        headerPanel.add(logoutBtn);

        mainPanel.add(headerPanel);
        mainPanel.add(Box.createVerticalStrut(30));

        // Statistics Cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        totalBooksLabel = new JLabel("0", SwingConstants.CENTER);
        totalStudentsLabel = new JLabel("0", SwingConstants.CENTER);
        issuedBooksLabel = new JLabel("0", SwingConstants.CENTER);
        availableBooksLabel = new JLabel("0", SwingConstants.CENTER);

        statsPanel.add(createStatCard("📖 Total Books", totalBooksLabel, new Color(52, 152, 219)));
        statsPanel.add(createStatCard("👥 Students", totalStudentsLabel, new Color(155, 89, 182)));
        statsPanel.add(createStatCard("📤 Issued", issuedBooksLabel, new Color(230, 126, 34)));
        statsPanel.add(createStatCard("✅ Available", availableBooksLabel, new Color(46, 204, 113)));

        mainPanel.add(statsPanel);
        mainPanel.add(Box.createVerticalStrut(40));

        // Quick Actions Section
        JLabel actionsTitle = new JLabel("Quick Actions");
        actionsTitle.setFont(new Font("Inter Black", Font.BOLD, 20));
        actionsTitle.setAlignmentX(LEFT_ALIGNMENT);
        mainPanel.add(actionsTitle);
        mainPanel.add(Box.createVerticalStrut(15));

        // Action Buttons Grid
        JPanel actionsPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        actionsPanel.setBackground(Color.WHITE);
        actionsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JButton addBookBtn = createActionButton("➕ Add Book");
        addBookBtn.addActionListener(e -> {
            new AddBook().setVisible(true);
        });

        JButton registerBtn = createActionButton("📝 Register Student");
        registerBtn.addActionListener(e -> {
            new Registration().setVisible(true);
        });

        JButton issueBtn = createActionButton("📤 Issue Book");
        issueBtn.addActionListener(e -> {
            new IssueBookForm().setVisible(true);
        });

        JButton returnBtn = createActionButton("📥 Return Book");
        returnBtn.addActionListener(e -> {
            new ReturnBookForm().setVisible(true);
        });

        JButton viewBooksBtn = createActionButton("📚 View Books");
        viewBooksBtn.addActionListener(e -> {
            new ViewBooks().setVisible(true);
        });

        JButton viewStudentsBtn = createActionButton("👥 View Students");
        viewStudentsBtn.addActionListener(e -> {
            new ViewStudents().setVisible(true);
        });

        JButton historyBtn = createActionButton("📋 Issue History");
        historyBtn.addActionListener(e -> {
            new IssueHistory().setVisible(true);
        });

        JButton refreshBtn = createActionButton("🔄 Refresh Stats");
        refreshBtn.addActionListener(e -> loadStatistics());

        actionsPanel.add(addBookBtn);
        actionsPanel.add(registerBtn);
        actionsPanel.add(issueBtn);
        actionsPanel.add(returnBtn);
        actionsPanel.add(viewBooksBtn);
        actionsPanel.add(viewStudentsBtn);
        actionsPanel.add(historyBtn);
        actionsPanel.add(refreshBtn);

        mainPanel.add(actionsPanel);

        add(mainPanel);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                new EmptyBorder(15, 20, 15, 20)));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Inter", Font.PLAIN, 14));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setAlignmentX(CENTER_ALIGNMENT);

        valueLabel.setFont(new Font("Inter Black", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(CENTER_ALIGNMENT);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(valueLabel);

        return card;
    }

    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Inter Black", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.BLACK);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Inter Black", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(15, 20, 15, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(50, 50, 50));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.BLACK);
            }
        });

        return button;
    }

    private void loadStatistics() {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null)
            return;

        try {
            // Total books
            PreparedStatement pst = conn.prepareStatement("SELECT COUNT(*) FROM book");
            ResultSet rs = pst.executeQuery();
            if (rs.next())
                totalBooksLabel.setText(String.valueOf(rs.getInt(1)));

            // Total students
            pst = conn.prepareStatement("SELECT COUNT(*) FROM student");
            rs = pst.executeQuery();
            if (rs.next())
                totalStudentsLabel.setText(String.valueOf(rs.getInt(1)));

            // Issued books
            pst = conn.prepareStatement("SELECT COUNT(*) FROM book WHERE status = 'Issued'");
            rs = pst.executeQuery();
            if (rs.next())
                issuedBooksLabel.setText(String.valueOf(rs.getInt(1)));

            // Available books
            pst = conn.prepareStatement("SELECT COUNT(*) FROM book WHERE status = 'Available'");
            rs = pst.executeQuery();
            if (rs.next())
                availableBooksLabel.setText(String.valueOf(rs.getInt(1)));

            rs.close();
            pst.close();
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.SEVERE, "Error loading statistics", e);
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

        java.awt.EventQueue.invokeLater(() -> new Dashboard().setVisible(true));
    }
}
