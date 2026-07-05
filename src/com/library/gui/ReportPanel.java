package com.library.gui;

import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * ReportPanel - GUI panel for library statistics and reports.
 * Displays total books, available books, issued books, total members,
 * active loans, and returned loans.
 */
public class ReportPanel extends JPanel {

    private final BookService   bookService;
    private final MemberService memberService;
    private final LoanService   loanService;

    // Stat labels
    private JLabel valTotalBooks, valAvailBooks, valIssuedBooks;
    private JLabel valTotalMembers, valActiveLoans, valReturnedLoans;

    // Buttons
    private JButton btnGenerate, btnRefresh;

    // Report text area
    private JTextArea txtReport;

    public ReportPanel(BookService bookService, MemberService memberService,
                       LoanService loanService) {
        this.bookService   = bookService;
        this.memberService = memberService;
        this.loanService   = loanService;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(18, 18, 30));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(buildStatsPanel(),  BorderLayout.NORTH);
        add(buildReportArea(),  BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        generateReport();
    }

    // -------------------------------------------------------------------------
    //  STATS CARDS PANEL
    // -------------------------------------------------------------------------
    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 16, 16));
        panel.setBackground(new Color(18, 18, 30));

        valTotalBooks    = new JLabel("0");
        valAvailBooks    = new JLabel("0");
        valIssuedBooks   = new JLabel("0");
        valTotalMembers  = new JLabel("0");
        valActiveLoans   = new JLabel("0");
        valReturnedLoans = new JLabel("0");

        panel.add(card("Total Books",       valTotalBooks,    new Color(80,  60, 200)));
        panel.add(card("Available Books",   valAvailBooks,    new Color(40, 160, 100)));
        panel.add(card("Issued Books",      valIssuedBooks,   new Color(200, 80,  60)));
        panel.add(card("Total Members",     valTotalMembers,  new Color(60, 140, 200)));
        panel.add(card("Active Loans",      valActiveLoans,   new Color(200, 140, 30)));
        panel.add(card("Returned Loans",    valReturnedLoans, new Color(100, 180, 100)));

        return panel;
    }

    private JPanel card(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(new Color(28, 28, 50));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 2),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLbl.setForeground(new Color(200, 200, 230));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(accent);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // -------------------------------------------------------------------------
    //  REPORT TEXT AREA
    // -------------------------------------------------------------------------
    private JScrollPane buildReportArea() {
        txtReport = new JTextArea();
        txtReport.setEditable(false);
        txtReport.setBackground(new Color(22, 22, 42));
        txtReport.setForeground(new Color(200, 200, 255));
        txtReport.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtReport.setMargin(new Insets(10, 12, 10, 12));
        txtReport.setBorder(null);

        JScrollPane scroll = new JScrollPane(txtReport);
        scroll.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 50, 130)),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        scroll.getViewport().setBackground(new Color(22, 22, 42));
        return scroll;
    }

    // -------------------------------------------------------------------------
    //  BUTTONS
    // -------------------------------------------------------------------------
    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6));
        panel.setBackground(new Color(18, 18, 30));

        btnGenerate = button("Generate Report", new Color(100, 80, 220));
        btnRefresh  = button("Refresh",         new Color(60, 140, 200));

        btnGenerate.addActionListener(e -> generateReport());
        btnRefresh.addActionListener(e -> generateReport());

        panel.add(btnGenerate);
        panel.add(btnRefresh);
        return panel;
    }

    // -------------------------------------------------------------------------
    //  REPORT GENERATION
    // -------------------------------------------------------------------------
    public void generateReport() {
        // Update stat values
        long totalBooks    = bookService.countTotal();
        long availBooks    = bookService.countAvailable();
        long issuedBooks   = bookService.countIssued();
        long totalMembers  = memberService.countTotal();
        long activeLoans   = loanService.countActiveLoans();
        long returnedLoans = loanService.countReturnedLoans();

        valTotalBooks.setText(String.valueOf(totalBooks));
        valAvailBooks.setText(String.valueOf(availBooks));
        valIssuedBooks.setText(String.valueOf(issuedBooks));
        valTotalMembers.setText(String.valueOf(totalMembers));
        valActiveLoans.setText(String.valueOf(activeLoans));
        valReturnedLoans.setText(String.valueOf(returnedLoans));

        // Build text report
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(60)).append("\n");
        sb.append("          LIBRARY MANAGEMENT SYSTEM – REPORT\n");
        sb.append("=".repeat(60)).append("\n\n");
        sb.append(String.format("  %-30s %d%n", "Total Books:",         totalBooks));
        sb.append(String.format("  %-30s %d%n", "Available Books:",     availBooks));
        sb.append(String.format("  %-30s %d%n", "Currently Issued:",    issuedBooks));
        sb.append(String.format("  %-30s %d%n", "Total Members:",       totalMembers));
        sb.append(String.format("  %-30s %d%n", "Active Loans:",        activeLoans));
        sb.append(String.format("  %-30s %d%n", "Returned Loans:",      returnedLoans));
        sb.append("\n").append("-".repeat(60)).append("\n");
        sb.append("  Active Loans List:\n");
        sb.append("-".repeat(60)).append("\n");

        loanService.getActiveLoans().forEach(l ->
            sb.append(String.format("  Loan: %-8s Book: %-8s Member: %-8s Issued: %s%n",
                l.getLoanId(), l.getBookId(), l.getMemberId(), l.getIssueDate()))
        );

        if (loanService.getActiveLoans().isEmpty()) {
            sb.append("  (No active loans)\n");
        }

        sb.append("\n").append("=".repeat(60)).append("\n");
        txtReport.setText(sb.toString());
        txtReport.setCaretPosition(0);
    }

    // -------------------------------------------------------------------------
    //  HELPERS
    // -------------------------------------------------------------------------
    private JButton button(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));
        btn.addMouseListener(new MouseAdapter() {
            final Color orig = color;
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(orig.brighter()); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(orig); }
        });
        return btn;
    }
}
