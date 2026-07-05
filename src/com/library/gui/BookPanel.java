package com.library.gui;

import com.library.exception.DuplicateRecordException;
import com.library.exception.InvalidInputException;
import com.library.exception.RecordNotFoundException;
import com.library.model.Book;
import com.library.service.BookService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * BookPanel - GUI panel for book management.
 * Provides fields, buttons, and a table for CRUD + search operations.
 */
public class BookPanel extends JPanel {

    private final BookService bookService;

    // Form fields
    private JTextField txtBookId, txtTitle, txtAuthor, txtCategory, txtISBN;
    private JCheckBox chkAvailable;

    // Table
    private JTable table;
    private DefaultTableModel tableModel;

    // Buttons
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnViewAll;
    private JTextField txtSearch;

    public BookPanel(BookService bookService) {
        this.bookService = bookService;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(18, 18, 35));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);

        loadAllBooks();
    }

    // -------------------------------------------------------------------------
    //  FORM PANEL
    // -------------------------------------------------------------------------
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(28, 28, 50));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 80, 220)),
            "Book Details", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13), new Color(180, 160, 255)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; panel.add(label("Book ID:"), gbc);
        gbc.gridx = 1; txtBookId = field(); panel.add(txtBookId, gbc);
        gbc.gridx = 2; panel.add(label("Title:"), gbc);
        gbc.gridx = 3; txtTitle = field(); panel.add(txtTitle, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; panel.add(label("Author:"), gbc);
        gbc.gridx = 1; txtAuthor = field(); panel.add(txtAuthor, gbc);
        gbc.gridx = 2; panel.add(label("Category:"), gbc);
        gbc.gridx = 3; txtCategory = field(); panel.add(txtCategory, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2; panel.add(label("ISBN:"), gbc);
        gbc.gridx = 1; txtISBN = field(); panel.add(txtISBN, gbc);
        gbc.gridx = 2; panel.add(label("Available:"), gbc);
        gbc.gridx = 3;
        chkAvailable = new JCheckBox("Yes");
        chkAvailable.setSelected(true);
        chkAvailable.setBackground(new Color(28, 28, 50));
        chkAvailable.setForeground(new Color(200, 200, 255));
        chkAvailable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(chkAvailable, gbc);

        // Row 3 – Search bar
        gbc.gridx = 0; gbc.gridy = 3; panel.add(label("Search:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        txtSearch = field(); txtSearch.setToolTipText("Search by title, author, category, or ID");
        panel.add(txtSearch, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 3; btnSearch = button("Search", new Color(80, 200, 180));
        panel.add(btnSearch, gbc);

        // Row 4 – Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        btnPanel.setBackground(new Color(28, 28, 50));
        btnAdd     = button("Add Book",    new Color(100, 200, 100));
        btnUpdate  = button("Update Book", new Color(100, 150, 255));
        btnDelete  = button("Delete Book", new Color(220, 80,  80));
        btnClear   = button("Clear",       new Color(140, 140, 160));
        btnViewAll = button("View All",    new Color(200, 160, 50));
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete);
        btnPanel.add(btnClear); btnPanel.add(btnViewAll);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        panel.add(btnPanel, gbc);

        // Wire events
        btnAdd.addActionListener(e -> addBook());
        btnUpdate.addActionListener(e -> updateBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchBooks());
        btnViewAll.addActionListener(e -> loadAllBooks());
        txtSearch.addActionListener(e -> searchBooks());

        return panel;
    }

    // -------------------------------------------------------------------------
    //  TABLE PANEL
    // -------------------------------------------------------------------------
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(18, 18, 35));

        String[] columns = {"Book ID", "Title", "Author", "Category", "ISBN", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        // Click row to populate form
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { populateFormFromTable(); }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(22, 22, 42));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 100)));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // -------------------------------------------------------------------------
    //  ACTIONS
    // -------------------------------------------------------------------------
    private void addBook() {
        try {
            Book book = buildBookFromForm();
            bookService.addBook(book);
            showSuccess("Book added successfully!");
            clearForm();
            loadAllBooks();
        } catch (InvalidInputException | DuplicateRecordException e) {
            showError(e.getMessage());
        }
    }

    private void updateBook() {
        try {
            Book book = buildBookFromForm();
            bookService.updateBook(book);
            showSuccess("Book updated successfully!");
            clearForm();
            loadAllBooks();
        } catch (InvalidInputException | RecordNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void deleteBook() {
        String id = txtBookId.getText().trim();
        if (id.isEmpty()) { showError("Enter a Book ID to delete."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete book '" + id + "'?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            bookService.deleteBook(id);
            showSuccess("Book deleted successfully.");
            clearForm();
            loadAllBooks();
        } catch (RecordNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void searchBooks() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) { loadAllBooks(); return; }
        List<Book> results = bookService.search(kw);
        populateTable(results);
    }

    private void loadAllBooks() {
        populateTable(bookService.getAllBooks());
    }

    private void clearForm() {
        txtBookId.setText(""); txtTitle.setText(""); txtAuthor.setText("");
        txtCategory.setText(""); txtISBN.setText(""); txtSearch.setText("");
        chkAvailable.setSelected(true);
        table.clearSelection();
    }

    private void populateFormFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtBookId.setText(tableModel.getValueAt(row, 0).toString());
        txtTitle.setText(tableModel.getValueAt(row, 1).toString());
        txtAuthor.setText(tableModel.getValueAt(row, 2).toString());
        txtCategory.setText(tableModel.getValueAt(row, 3).toString());
        txtISBN.setText(tableModel.getValueAt(row, 4).toString());
        chkAvailable.setSelected(tableModel.getValueAt(row, 5).toString().equals("Yes"));
    }

    private void populateTable(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                b.getBookId(), b.getTitle(), b.getAuthor(),
                b.getCategory(), b.getIsbn(),
                b.isAvailable() ? "Yes" : "No"
            });
        }
    }

    private Book buildBookFromForm() throws InvalidInputException {
        return new Book(
            txtBookId.getText().trim(),
            txtTitle.getText().trim(),
            txtAuthor.getText().trim(),
            txtCategory.getText().trim(),
            txtISBN.getText().trim(),
            chkAvailable.isSelected()
        );
    }

    // -------------------------------------------------------------------------
    //  HELPERS
    // -------------------------------------------------------------------------
    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(200, 190, 255));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private JTextField field() {
        JTextField tf = new JTextField(14);
        tf.setBackground(new Color(38, 38, 62));
        tf.setForeground(new Color(230, 230, 255));
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 70, 160)),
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
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(orig.brighter());
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(orig);
            }
        });
        return btn;
    }

    private void styleTable(JTable tbl) {
        tbl.setBackground(new Color(22, 22, 42));
        tbl.setForeground(new Color(220, 220, 255));
        tbl.setGridColor(new Color(50, 50, 80));
        tbl.setSelectionBackground(new Color(80, 60, 180));
        tbl.setSelectionForeground(Color.WHITE);
        tbl.setRowHeight(26);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        JTableHeader header = tbl.getTableHeader();
        header.setBackground(new Color(50, 40, 100));
        header.setForeground(new Color(200, 180, 255));
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        // Alternate row colours
        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    setBackground(r % 2 == 0
                        ? new Color(22, 22, 42)
                        : new Color(30, 28, 55));
                    setForeground(new Color(220, 220, 255));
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
