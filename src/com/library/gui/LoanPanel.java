package com.library.gui;

import com.library.exception.BookNotAvailableException;
import com.library.exception.InvalidInputException;
import com.library.exception.RecordNotFoundException;
import com.library.model.Loan;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * LoanPanel - GUI panel for loan management.
 * Allows issuing books, returning books, viewing and searching loan records.
 */
public class LoanPanel extends JPanel {

    private final LoanService loanService;
    private final BookService bookService;
    private final MemberService memberService;

    // Form fields
    private JTextField txtBookId, txtMemberId, txtLoanId, txtSearch;

    // Status label for loan info
    private JLabel lblStatus;

    // Table
    private JTable table;
    private DefaultTableModel tableModel;

    // Buttons
    private JButton btnIssue, btnReturn, btnSearchLoan, btnViewAll, btnViewActive;

    public LoanPanel(LoanService loanService, BookService bookService,
                     MemberService memberService) {
        this.loanService   = loanService;
        this.bookService   = bookService;
        this.memberService = memberService;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(18, 25, 35));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);

        loadAllLoans();
    }

    // -------------------------------------------------------------------------
    //  FORM PANEL
    // -------------------------------------------------------------------------
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(25, 30, 50));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(220, 160, 50)),
            "Loan Details", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13), new Color(255, 200, 80)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; panel.add(label("Book ID:"), gbc);
        gbc.gridx = 1; txtBookId = field(); panel.add(txtBookId, gbc);
        gbc.gridx = 2; panel.add(label("Member ID:"), gbc);
        gbc.gridx = 3; txtMemberId = field(); panel.add(txtMemberId, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; panel.add(label("Loan ID (Return):"), gbc);
        gbc.gridx = 1; txtLoanId = field(); panel.add(txtLoanId, gbc);
        gbc.gridx = 2; panel.add(label("Search Loans:"), gbc);
        gbc.gridx = 3; txtSearch = field(); panel.add(txtSearch, gbc);

        // Row 2 – Status label
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(new Color(180, 200, 255));
        panel.add(lblStatus, gbc);
        gbc.gridwidth = 1;

        // Row 3 – Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        btnPanel.setBackground(new Color(25, 30, 50));
        btnIssue      = button("Issue Book",      new Color(80,  180, 100));
        btnReturn     = button("Return Book",     new Color(80,  150, 220));
        btnSearchLoan = button("Search Loan",     new Color(200, 140, 50));
        btnViewAll    = button("View All Loans",  new Color(130, 100, 200));
        btnViewActive = button("Active Loans",    new Color(200, 80,  100));
        btnPanel.add(btnIssue); btnPanel.add(btnReturn);
        btnPanel.add(btnSearchLoan); btnPanel.add(btnViewAll); btnPanel.add(btnViewActive);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        panel.add(btnPanel, gbc);

        // Wire events
        btnIssue.addActionListener(e -> issueBook());
        btnReturn.addActionListener(e -> returnBook());
        btnSearchLoan.addActionListener(e -> searchLoans());
        btnViewAll.addActionListener(e -> loadAllLoans());
        btnViewActive.addActionListener(e -> loadActiveLoans());
        txtSearch.addActionListener(e -> searchLoans());

        return panel;
    }

    // -------------------------------------------------------------------------
    //  TABLE PANEL
    // -------------------------------------------------------------------------
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(18, 25, 35));

        String[] columns = {"Loan ID", "Book ID", "Member ID", "Issue Date", "Return Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        // Click row to populate fields
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { populateFormFromTable(); }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(20, 25, 40));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(80, 60, 30)));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // -------------------------------------------------------------------------
    //  ACTIONS
    // -------------------------------------------------------------------------
    private void issueBook() {
        String bookId   = txtBookId.getText().trim();
        String memberId = txtMemberId.getText().trim();
        if (bookId.isEmpty() || memberId.isEmpty()) {
            showError("Please enter both Book ID and Member ID.");
            return;
        }
        try {
            Loan loan = loanService.issueBook(bookId, memberId,
                                              bookService, memberService);
            lblStatus.setText("✔ Loan created: " + loan.getLoanId()
                + " | Issued on " + loan.getIssueDate());
            lblStatus.setForeground(new Color(80, 220, 120));
            showSuccess("Book issued! Loan ID: " + loan.getLoanId());
            clearForm();
            loadAllLoans();
        } catch (RecordNotFoundException | BookNotAvailableException
                 | InvalidInputException e) {
            showError(e.getMessage());
        }
    }

    private void returnBook() {
        String loanId = txtLoanId.getText().trim();
        if (loanId.isEmpty()) {
            showError("Please enter a Loan ID to return.");
            return;
        }
        try {
            loanService.returnBook(loanId, bookService);
            lblStatus.setText("✔ Loan " + loanId + " returned successfully.");
            lblStatus.setForeground(new Color(80, 180, 255));
            showSuccess("Book returned for Loan ID: " + loanId);
            clearForm();
            loadAllLoans();
        } catch (RecordNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void searchLoans() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) { loadAllLoans(); return; }
        List<Loan> results = loanService.search(kw);
        populateTable(results);
    }

    private void loadAllLoans() {
        populateTable(loanService.getAllLoans());
    }

    private void loadActiveLoans() {
        populateTable(loanService.getActiveLoans());
    }

    private void clearForm() {
        txtBookId.setText(""); txtMemberId.setText("");
        txtLoanId.setText(""); txtSearch.setText("");
        table.clearSelection();
    }

    private void populateFormFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtLoanId.setText(tableModel.getValueAt(row, 0).toString());
        txtBookId.setText(tableModel.getValueAt(row, 1).toString());
        txtMemberId.setText(tableModel.getValueAt(row, 2).toString());
    }

    private void populateTable(List<Loan> loans) {
        tableModel.setRowCount(0);
        for (Loan l : loans) {
            tableModel.addRow(new Object[]{
                l.getLoanId(), l.getBookId(), l.getMemberId(),
                l.getIssueDate(), l.getReturnDate(), l.getStatus().name()
            });
        }
    }

    // -------------------------------------------------------------------------
    //  HELPERS
    // -------------------------------------------------------------------------
    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(255, 210, 100));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private JTextField field() {
        JTextField tf = new JTextField(14);
        tf.setBackground(new Color(35, 38, 55));
        tf.setForeground(new Color(255, 230, 170));
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(140, 100, 30)),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return tf;
    }

    private JButton button(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        btn.addMouseListener(new MouseAdapter() {
            final Color orig = color;
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(orig.brighter()); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(orig); }
        });
        return btn;
    }

    private void styleTable(JTable tbl) {
        tbl.setBackground(new Color(20, 25, 40));
        tbl.setForeground(new Color(255, 230, 170));
        tbl.setGridColor(new Color(70, 55, 20));
        tbl.setSelectionBackground(new Color(140, 100, 30));
        tbl.setSelectionForeground(Color.WHITE);
        tbl.setRowHeight(26);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        JTableHeader header = tbl.getTableHeader();
        header.setBackground(new Color(60, 45, 10));
        header.setForeground(new Color(255, 210, 80));
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    setBackground(r % 2 == 0 ? new Color(20, 25, 40) : new Color(28, 32, 50));
                    setForeground(new Color(255, 230, 170));
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
