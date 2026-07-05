package com.library.gui;

import com.library.exception.DuplicateRecordException;
import com.library.exception.InvalidInputException;
import com.library.exception.RecordNotFoundException;
import com.library.model.Member;
import com.library.service.MemberService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * MemberPanel - GUI panel for library member management.
 * Provides fields, buttons, and a table for CRUD + search operations.
 */
public class MemberPanel extends JPanel {

    private final MemberService memberService;

    // Form fields
    private JTextField txtMemberId, txtName, txtEmail, txtPhone;

    // Table
    private JTable table;
    private DefaultTableModel tableModel;

    // Buttons
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnViewAll;
    private JTextField txtSearch;

    public MemberPanel(MemberService memberService) {
        this.memberService = memberService;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(18, 18, 35));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);

        loadAllMembers();
    }

    // -------------------------------------------------------------------------
    //  FORM PANEL
    // -------------------------------------------------------------------------
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(28, 28, 50));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(60, 180, 160)),
            "Member Details", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13), new Color(100, 230, 200)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; panel.add(label("Member ID:"), gbc);
        gbc.gridx = 1; txtMemberId = field(); panel.add(txtMemberId, gbc);
        gbc.gridx = 2; panel.add(label("Name:"), gbc);
        gbc.gridx = 3; txtName = field(); panel.add(txtName, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; panel.add(label("Email:"), gbc);
        gbc.gridx = 1; txtEmail = field(); panel.add(txtEmail, gbc);
        gbc.gridx = 2; panel.add(label("Phone:"), gbc);
        gbc.gridx = 3; txtPhone = field(); panel.add(txtPhone, gbc);

        // Row 2 – Search bar
        gbc.gridx = 0; gbc.gridy = 2; panel.add(label("Search:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        txtSearch = field(); txtSearch.setToolTipText("Search by name, email, phone, or ID");
        panel.add(txtSearch, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 3; btnSearch = button("Search", new Color(80, 200, 180));
        panel.add(btnSearch, gbc);

        // Row 3 – Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        btnPanel.setBackground(new Color(28, 28, 50));
        btnAdd     = button("Add Member",    new Color(100, 200, 100));
        btnUpdate  = button("Update Member", new Color(100, 150, 255));
        btnDelete  = button("Delete Member", new Color(220, 80,  80));
        btnClear   = button("Clear",         new Color(140, 140, 160));
        btnViewAll = button("View All",      new Color(200, 160, 50));
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete);
        btnPanel.add(btnClear); btnPanel.add(btnViewAll);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        panel.add(btnPanel, gbc);

        // Wire events
        btnAdd.addActionListener(e -> addMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchMembers());
        btnViewAll.addActionListener(e -> loadAllMembers());
        txtSearch.addActionListener(e -> searchMembers());

        return panel;
    }

    // -------------------------------------------------------------------------
    //  TABLE PANEL
    // -------------------------------------------------------------------------
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(18, 18, 35));

        String[] columns = {"Member ID", "Name", "Email", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { populateFormFromTable(); }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(22, 22, 42));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(40, 80, 80)));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // -------------------------------------------------------------------------
    //  ACTIONS
    // -------------------------------------------------------------------------
    private void addMember() {
        try {
            Member member = buildMemberFromForm();
            memberService.addMember(member);
            showSuccess("Member registered successfully!");
            clearForm();
            loadAllMembers();
        } catch (InvalidInputException | DuplicateRecordException e) {
            showError(e.getMessage());
        }
    }

    private void updateMember() {
        try {
            Member member = buildMemberFromForm();
            memberService.updateMember(member);
            showSuccess("Member updated successfully!");
            clearForm();
            loadAllMembers();
        } catch (InvalidInputException | RecordNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void deleteMember() {
        String id = txtMemberId.getText().trim();
        if (id.isEmpty()) { showError("Enter a Member ID to delete."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete member '" + id + "'?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            memberService.deleteMember(id);
            showSuccess("Member deleted successfully.");
            clearForm();
            loadAllMembers();
        } catch (RecordNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void searchMembers() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) { loadAllMembers(); return; }
        List<Member> results = memberService.search(kw);
        populateTable(results);
    }

    private void loadAllMembers() {
        populateTable(memberService.getAllMembers());
    }

    private void clearForm() {
        txtMemberId.setText(""); txtName.setText("");
        txtEmail.setText(""); txtPhone.setText("");
        txtSearch.setText("");
        table.clearSelection();
    }

    private void populateFormFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtMemberId.setText(tableModel.getValueAt(row, 0).toString());
        txtName.setText(tableModel.getValueAt(row, 1).toString());
        txtEmail.setText(tableModel.getValueAt(row, 2).toString());
        txtPhone.setText(tableModel.getValueAt(row, 3).toString());
    }

    private void populateTable(List<Member> members) {
        tableModel.setRowCount(0);
        for (Member m : members) {
            tableModel.addRow(new Object[]{
                m.getMemberId(), m.getName(), m.getEmail(), m.getPhone()
            });
        }
    }

    private Member buildMemberFromForm() {
        return new Member(
            txtMemberId.getText().trim(),
            txtName.getText().trim(),
            txtEmail.getText().trim(),
            txtPhone.getText().trim()
        );
    }

    // -------------------------------------------------------------------------
    //  HELPERS (style)
    // -------------------------------------------------------------------------
    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(150, 230, 210));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private JTextField field() {
        JTextField tf = new JTextField(14);
        tf.setBackground(new Color(30, 45, 45));
        tf.setForeground(new Color(200, 240, 230));
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 140, 130)),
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
        btn.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        btn.addMouseListener(new MouseAdapter() {
            final Color orig = color;
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(orig.brighter()); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(orig); }
        });
        return btn;
    }

    private void styleTable(JTable tbl) {
        tbl.setBackground(new Color(20, 38, 38));
        tbl.setForeground(new Color(200, 240, 230));
        tbl.setGridColor(new Color(30, 80, 70));
        tbl.setSelectionBackground(new Color(40, 140, 120));
        tbl.setSelectionForeground(Color.WHITE);
        tbl.setRowHeight(26);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        JTableHeader header = tbl.getTableHeader();
        header.setBackground(new Color(20, 70, 65));
        header.setForeground(new Color(150, 240, 220));
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    setBackground(r % 2 == 0 ? new Color(20, 38, 38) : new Color(25, 48, 46));
                    setForeground(new Color(200, 240, 230));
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
