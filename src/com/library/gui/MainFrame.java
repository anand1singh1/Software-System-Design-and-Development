package com.library.gui;

import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.storage.FileManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * MainFrame - The main application window.
 * Uses a JTabbedPane to present Books, Members, Loans, and Reports sections.
 * Demonstrates the Presentation Layer of the layered architecture.
 */
public class MainFrame extends JFrame {

    private BookService   bookService;
    private MemberService memberService;
    private LoanService   loanService;

    private JTabbedPane tabbedPane;
    private ReportPanel reportPanel;

    public MainFrame() {
        super("Library Management System – CSY2094");
        initServices();
        initUI();
    }

    // -------------------------------------------------------------------------
    //  INITIALISE SERVICES
    // -------------------------------------------------------------------------
    private void initServices() {
        FileManager fm = new FileManager();
        fm.ensureDataDirectory();
        bookService   = new BookService(fm);
        memberService = new MemberService(fm);
        loanService   = new LoanService(fm, bookService);
    }

    // -------------------------------------------------------------------------
    //  BUILD UI
    // -------------------------------------------------------------------------
    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // Set dark UI defaults
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Root panel
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(12, 12, 25));
        setContentPane(root);

        // Header banner
        root.add(buildHeader(), BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setBackground(new Color(20, 20, 40));
        tabbedPane.setForeground(new Color(200, 200, 255));
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Create panels
        BookPanel   bookPanel   = new BookPanel(bookService);
        MemberPanel memberPanel = new MemberPanel(memberService);
        LoanPanel   loanPanel   = new LoanPanel(loanService, bookService, memberService);
        reportPanel             = new ReportPanel(bookService, memberService, loanService);

        tabbedPane.addTab("📚  Books",   null, bookPanel,   "Manage book records");
        tabbedPane.addTab("👤  Members", null, memberPanel, "Manage library members");
        tabbedPane.addTab("📋  Loans",   null, loanPanel,   "Issue and return books");
        tabbedPane.addTab("📊  Reports", null, reportPanel, "View library statistics");

        // Style tabs and refresh report when switching to Reports tab
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 3) {
                reportPanel.generateReport();
            }
        });

        // Tab colours via custom UI
        customiseTabUI();

        root.add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        root.add(buildStatusBar(), BorderLayout.SOUTH);
    }

    // -------------------------------------------------------------------------
    //  HEADER BANNER
    // -------------------------------------------------------------------------
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 20, 70));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("  📖  Library Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(200, 180, 255));

        JLabel subtitle = new JLabel("CSY2094 – Practical Skills Assessment #2  |  Java Swing + File Persistence");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(140, 130, 200));
        subtitle.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(title,    BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);

        return header;
    }

    // -------------------------------------------------------------------------
    //  STATUS BAR
    // -------------------------------------------------------------------------
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(20, 15, 50));
        bar.setBorder(new EmptyBorder(5, 12, 5, 12));

        JLabel status = new JLabel(
            "Data stored in: data/books.txt | data/members.txt | data/loans.txt");
        status.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        status.setForeground(new Color(120, 110, 180));

        JLabel dev = new JLabel("Sidhant Chaurasiya – 2026");
        dev.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        dev.setForeground(new Color(100, 90, 160));

        bar.add(status, BorderLayout.WEST);
        bar.add(dev,    BorderLayout.EAST);
        return bar;
    }

    // -------------------------------------------------------------------------
    //  CUSTOM TAB LOOK
    // -------------------------------------------------------------------------
    private void customiseTabUI() {
        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement,
                    int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g;
                if (isSelected) {
                    g2.setColor(new Color(60, 40, 140));
                } else {
                    g2.setColor(new Color(25, 20, 55));
                }
                g2.fillRect(x, y, w, h);
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement,
                    int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                g.setColor(isSelected ? new Color(120, 90, 240) : new Color(50, 40, 100));
                g.drawRect(x, y, w - 1, h - 1);
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                g.setColor(new Color(40, 30, 90));
                int x = tabPane.getX();
                int y = tabPane.getY();
                int w = tabPane.getWidth();
                int h = tabPane.getHeight();
                g.drawRect(x, y, w - 1, h - 1);
            }
        });
    }

    // -------------------------------------------------------------------------
    //  MAIN ENTRY POINT
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        // Run on Event Dispatch Thread (Swing requirement)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
