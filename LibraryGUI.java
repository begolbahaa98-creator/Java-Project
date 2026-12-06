import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * LibraryGUI - Improved Swing Application
 * Features:
 * - Clean modern UI with zero broken Unicode emoji boxes
 * - Live search and type/status filtering
 * - Live inventory statistics
 * - Full CRUD: Add, Edit (both Books & Magazines), Delete
 * - Borrow, Return, and Polymorphic Late Fee Calculator
 * - Automatic local persistence (library_data.dat)
 */
public class LibraryGUI extends JFrame {
    private static final String DATA_FILE = "library_data.dat";

    // Palette
    private static final Color HEADER_BG = new Color(30, 41, 59);
    private static final Color APP_BG = new Color(241, 245, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(203, 213, 225);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final Color GREEN_PRIMARY = new Color(22, 163, 74);
    private static final Color BLUE_PRIMARY = new Color(37, 99, 235);
    private static final Color INDIGO_PRIMARY = new Color(79, 70, 229);
    private static final Color AMBER_PRIMARY = new Color(217, 119, 6);
    private static final Color PURPLE_PRIMARY = new Color(126, 34, 206);
    private static final Color RED_PRIMARY = new Color(220, 38, 38);
    private static final Color SLATE_PRIMARY = new Color(71, 85, 105);

    private final LibraryManager libraryManager;
    private final NumberFormat currencyFormat;

    // UI Components
    private JList<LibraryItem> itemList;
    private DefaultListModel<LibraryItem> listModel;
    private JTextArea detailsArea;
    private JLabel statsLabel;
    private JLabel statusLabel;

    // Search & Filter
    private JTextField searchField;
    private JComboBox<String> typeFilterCombo;
    private JComboBox<String> statusFilterCombo;

    // Action Buttons
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnBorrow;
    private JButton btnReturn;
    private JButton btnCalculateFee;

    public LibraryGUI() {
        libraryManager = new LibraryManager();
        currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

        initializeUI();
        loadDataOrDefaults();
        refreshList();
    }

    private void initializeUI() {
        setTitle("Library Management System - OOP Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 700);
        setMinimumSize(new Dimension(860, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(APP_BG);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        // ===== TOP HEADER + SEARCH BAR =====
        JPanel topContainer = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout(15, 5));
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);
        JLabel titleLabel = new JLabel("Library Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("OOP Architecture: Abstraction, Inheritance, Encapsulation & Polymorphism");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(148, 163, 184));

        titleGroup.add(titleLabel);
        titleGroup.add(subtitleLabel);

        statsLabel = new JLabel("Total: 0  |  Available: 0  |  Borrowed: 0");
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statsLabel.setForeground(new Color(226, 232, 240));
        statsLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        headerPanel.add(titleGroup, BorderLayout.WEST);
        headerPanel.add(statsLabel, BorderLayout.EAST);

        // Search & Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterBar.setBackground(CARD_BG);
        filterBar.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchLbl.setForeground(TEXT_PRIMARY);

        searchField = new JTextField(22);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setToolTipText("Search by ID, Title, Author, ISBN/ISSN, Genre, or Borrower");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshList(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshList(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshList(); }
        });

        JLabel typeLbl = new JLabel("Type:");
        typeLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        typeFilterCombo = new JComboBox<>(new String[]{"All", "Book", "Magazine"});
        typeFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        typeFilterCombo.addActionListener(e -> refreshList());

        JLabel statusLbl = new JLabel("Status:");
        statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusFilterCombo = new JComboBox<>(new String[]{"All", "Available", "Borrowed"});
        statusFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusFilterCombo.addActionListener(e -> refreshList());

        JButton btnClearFilters = createButton("Clear Filters", SLATE_PRIMARY, e -> {
            searchField.setText("");
            typeFilterCombo.setSelectedIndex(0);
            statusFilterCombo.setSelectedIndex(0);
            refreshList();
        });

        filterBar.add(searchLbl);
        filterBar.add(searchField);
        filterBar.add(typeLbl);
        filterBar.add(typeFilterCombo);
        filterBar.add(statusLbl);
        filterBar.add(statusFilterCombo);
        filterBar.add(btnClearFilters);

        topContainer.add(headerPanel, BorderLayout.NORTH);
        topContainer.add(filterBar, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // ===== CENTER SPLIT PANE =====
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(500);
        splitPane.setResizeWeight(0.55);
        splitPane.setBorder(new EmptyBorder(12, 15, 8, 15));
        splitPane.setBackground(APP_BG);

        // Left: Item List
        JPanel listPanel = new JPanel(new BorderLayout(0, 6));
        listPanel.setBackground(CARD_BG);
        listPanel.setBorder(new CompoundBorder(
            new LineBorder(BORDER_COLOR, 1),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel listHeader = new JLabel("Library Catalog");
        listHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        listHeader.setForeground(TEXT_PRIMARY);
        listPanel.add(listHeader, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        itemList = new JList<>(listModel);
        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemList.setCellRenderer(new ItemListCellRenderer());
        itemList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showItemDetails();
                updateButtonStates();
            }
        });
        itemList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && itemList.getSelectedValue() != null) {
                    editSelectedItem();
                }
            }
        });

        JScrollPane listScrollPane = new JScrollPane(itemList);
        listScrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        listPanel.add(listScrollPane, BorderLayout.CENTER);

        // Right: Details Panel
        JPanel detailsPanel = new JPanel(new BorderLayout(0, 6));
        detailsPanel.setBackground(CARD_BG);
        detailsPanel.setBorder(new CompoundBorder(
            new LineBorder(BORDER_COLOR, 1),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel detailsHeader = new JLabel("Item Details & Polymorphism Inspector");
        detailsHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        detailsHeader.setForeground(TEXT_PRIMARY);
        detailsPanel.add(detailsHeader, BorderLayout.NORTH);

        detailsArea = new JTextArea();
        detailsArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setForeground(TEXT_PRIMARY);
        detailsArea.setBackground(new Color(248, 250, 252));
        detailsArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane detailsScrollPane = new JScrollPane(detailsArea);
        detailsScrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        detailsScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        detailsPanel.add(detailsScrollPane, BorderLayout.CENTER);

        splitPane.setLeftComponent(listPanel);
        splitPane.setRightComponent(detailsPanel);
        add(splitPane, BorderLayout.CENTER);

        // ===== BOTTOM PANEL: ACTION BUTTONS + STATUS BAR =====
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setBackground(APP_BG);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(new MatteBorder(1, 0, 1, 0, BORDER_COLOR));

        JButton btnAddBook = createButton("+ Add Book", GREEN_PRIMARY, e -> showAddBookDialog());
        JButton btnAddMagazine = createButton("+ Add Magazine", BLUE_PRIMARY, e -> showAddMagazineDialog());
        btnEdit = createButton("Edit Item", INDIGO_PRIMARY, e -> editSelectedItem());
        btnDelete = createButton("Delete Item", RED_PRIMARY, e -> deleteSelectedItem());
        btnBorrow = createButton("Borrow", AMBER_PRIMARY, e -> borrowSelectedItem());
        btnReturn = createButton("Return", PURPLE_PRIMARY, e -> returnSelectedItem());
        btnCalculateFee = createButton("Late Fee", new Color(185, 28, 28), e -> calculateLateFee());
        JButton btnReset = createButton("Reset Sample", SLATE_PRIMARY, e -> resetSampleData());

        buttonPanel.add(btnAddBook);
        buttonPanel.add(btnAddMagazine);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnBorrow);
        buttonPanel.add(btnReturn);
        buttonPanel.add(btnCalculateFee);
        buttonPanel.add(btnReset);

        statusLabel = new JLabel("  Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_MUTED);
        statusLabel.setBorder(new EmptyBorder(5, 12, 6, 12));

        bottomContainer.add(buttonPanel, BorderLayout.NORTH);
        bottomContainer.add(statusLabel, BorderLayout.SOUTH);
        add(bottomContainer, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bgColor, ActionListener listener) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill;
                if (!isEnabled()) {
                    fill = new Color(226, 232, 240);
                    setForeground(new Color(148, 163, 184));
                } else {
                    setForeground(Color.WHITE);
                    if (getModel().isPressed()) {
                        fill = bgColor.darker().darker();
                    } else if (getModel().isRollover()) {
                        fill = bgColor.darker();
                    } else {
                        fill = bgColor;
                    }
                }

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(listener);
        return button;
    }

    private void loadDataOrDefaults() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try {
                libraryManager.loadFromFile(file);
                setStatus("Loaded " + libraryManager.getTotalCount() + " items from " + DATA_FILE);
                return;
            } catch (Exception ex) {
                setStatus("Could not load saved data; loaded sample items instead.");
            }
        }
        loadSampleData();
    }

    private void saveDataQuietly() {
        try {
            libraryManager.saveToFile(new File(DATA_FILE));
        } catch (IOException ex) {
            setStatus("Warning: Failed to save data to " + DATA_FILE);
        }
    }

    private void loadSampleData() {
        libraryManager.clear();
        libraryManager.addItem(new Book("B001", "The Great Gatsby", "F. Scott Fitzgerald",
            "9780743273565", "Fiction", 180));
        libraryManager.addItem(new Book("B002", "To Kill a Mockingbird", "Harper Lee",
            "9780061120084", "Fiction", 281));
        libraryManager.addItem(new Book("B003", "1984", "George Orwell",
            "9780451524935", "Dystopian", 328));
        libraryManager.addItem(new Book("B004", "Clean Code", "Robert C. Martin",
            "9780132350884", "Programming", 464));

        libraryManager.addItem(new Magazine("M001", "National Geographic", "Various",
            "0027-9358", 285, "January 2024"));
        libraryManager.addItem(new Magazine("M002", "TIME", "Various",
            "0040-781X", 12, "March 2024"));
        libraryManager.addItem(new Magazine("M003", "Scientific American", "Various",
            "0036-8733", 45, "February 2024"));
    }

    private void refreshList() {
        LibraryItem previouslySelected = itemList.getSelectedValue();
        String query = searchField != null ? searchField.getText() : "";
        String typeFilter = typeFilterCombo != null ? (String) typeFilterCombo.getSelectedItem() : "All";
        String statusFilter = statusFilterCombo != null ? (String) statusFilterCombo.getSelectedItem() : "All";

        listModel.clear();
        List<LibraryItem> items = libraryManager.searchItems(query, typeFilter, statusFilter);
        for (LibraryItem item : items) {
            listModel.addElement(item);
        }

        if (previouslySelected != null) {
            for (int i = 0; i < listModel.size(); i++) {
                if (listModel.get(i).getItemId().equals(previouslySelected.getItemId())) {
                    itemList.setSelectedIndex(i);
                    break;
                }
            }
        }

        statsLabel.setText(String.format("Total: %d  |  Available: %d  |  Borrowed: %d",
            libraryManager.getTotalCount(),
            libraryManager.getAvailableCount(),
            libraryManager.getBorrowedCount()));

        if (itemList.getSelectedValue() == null) {
            showDefaultDetails();
        } else {
            showItemDetails();
        }
        updateButtonStates();
    }

    private void updateButtonStates() {
        LibraryItem selected = itemList.getSelectedValue();
        boolean hasSelection = (selected != null);
        btnEdit.setEnabled(hasSelection);
        btnDelete.setEnabled(hasSelection);
        btnCalculateFee.setEnabled(hasSelection);
        btnBorrow.setEnabled(hasSelection && !selected.isBorrowed());
        btnReturn.setEnabled(hasSelection && selected.isBorrowed());
    }

    private void showDefaultDetails() {
        detailsArea.setText(
            "Select an item from the catalog to view full details.\n\n" +
            "Tips:\n" +
            "  * Double-click any item to edit it (Books & Magazines).\n" +
            "  * Use the Search bar and dropdowns to filter in real time.\n" +
            "  * Changes are saved automatically to " + DATA_FILE + ".\n\n" +
            "OOP Concepts Demonstrated:\n" +
            "  - Abstraction:   LibraryItem abstract base class\n" +
            "  - Inheritance:   Book & Magazine extend LibraryItem\n" +
            "  - Encapsulation: Validated fields with getters/setters\n" +
            "  - Polymorphism:  Dynamic fee rates, loan limits & rendering"
        );
    }

    private void showItemDetails() {
        LibraryItem selected = itemList.getSelectedValue();
        if (selected == null) {
            showDefaultDetails();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append(selected.getDetails()).append("\n");
        sb.append("========================================\n\n");

        sb.append("Status:         ").append(selected.isBorrowed() ? "BORROWED" : "AVAILABLE").append("\n");
        if (selected.isBorrowed()) {
            sb.append("Borrowed By:    ").append(selected.getBorrowedBy()).append("\n");
            sb.append("Days Borrowed:  ").append(selected.getDaysBorrowed()).append("\n");
        }

        sb.append("\n--- Loan Policy (Polymorphic) ---\n");
        sb.append("Runtime Class:  ").append(selected.getClass().getSimpleName()).append("\n");
        sb.append("Max Loan Days:  ").append(selected.getMaxLoanDays()).append(" days\n");
        sb.append("Daily Late Fee: ").append(currencyFormat.format(selected.getDailyLateFee())).append("/day\n");
        sb.append("5 Days Late:    ").append(currencyFormat.format(selected.calculateLateFee(5))).append("\n");
        sb.append("10 Days Late:   ").append(currencyFormat.format(selected.calculateLateFee(10))).append("\n");

        detailsArea.setText(sb.toString());
        detailsArea.setCaretPosition(0);
    }

    private void showAddBookDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField tfId = new JTextField();
        JTextField tfTitle = new JTextField();
        JTextField tfAuthor = new JTextField();
        JTextField tfIsbn = new JTextField();
        JTextField tfGenre = new JTextField();
        JTextField tfPages = new JTextField();

        panel.add(new JLabel("Item ID:")); panel.add(tfId);
        panel.add(new JLabel("Title:")); panel.add(tfTitle);
        panel.add(new JLabel("Author:")); panel.add(tfAuthor);
        panel.add(new JLabel("ISBN:")); panel.add(tfIsbn);
        panel.add(new JLabel("Genre:")); panel.add(tfGenre);
        panel.add(new JLabel("Page Count:")); panel.add(tfPages);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Book",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String id = tfId.getText().trim();
                if (libraryManager.findItemById(id) != null) {
                    showError("Item ID '" + id + "' already exists!");
                    return;
                }
                int pages = Integer.parseInt(tfPages.getText().trim());
                Book book = new Book(id, tfTitle.getText(), tfAuthor.getText(),
                    tfIsbn.getText(), tfGenre.getText(), pages);
                libraryManager.addItem(book);
                saveDataQuietly();
                refreshList();
                setStatus("Added book: " + book.getTitle());
            } catch (NumberFormatException ex) {
                showError("Page count must be a valid integer.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void showAddMagazineDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField tfId = new JTextField();
        JTextField tfTitle = new JTextField();
        JTextField tfAuthor = new JTextField();
        JTextField tfIssn = new JTextField();
        JTextField tfIssue = new JTextField();
        JTextField tfPubDate = new JTextField();

        panel.add(new JLabel("Item ID:")); panel.add(tfId);
        panel.add(new JLabel("Title:")); panel.add(tfTitle);
        panel.add(new JLabel("Author / Editor:")); panel.add(tfAuthor);
        panel.add(new JLabel("ISSN:")); panel.add(tfIssn);
        panel.add(new JLabel("Issue Number:")); panel.add(tfIssue);
        panel.add(new JLabel("Publication Date:")); panel.add(tfPubDate);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Magazine",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String id = tfId.getText().trim();
                if (libraryManager.findItemById(id) != null) {
                    showError("Item ID '" + id + "' already exists!");
                    return;
                }
                int issue = Integer.parseInt(tfIssue.getText().trim());
                Magazine magazine = new Magazine(id, tfTitle.getText(), tfAuthor.getText(),
                    tfIssn.getText(), issue, tfPubDate.getText());
                libraryManager.addItem(magazine);
                saveDataQuietly();
                refreshList();
                setStatus("Added magazine: " + magazine.getTitle());
            } catch (NumberFormatException ex) {
                showError("Issue number must be a valid integer.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedItem() {
        LibraryItem selected = itemList.getSelectedValue();
        if (selected == null) {
            return;
        }

        if (selected instanceof Book) {
            editBook((Book) selected);
        } else if (selected instanceof Magazine) {
            editMagazine((Magazine) selected);
        }
    }

    private void editBook(Book book) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField tfId = new JTextField(book.getItemId());
        tfId.setEditable(false);
        tfId.setBackground(new Color(240, 240, 240));

        JTextField tfTitle = new JTextField(book.getTitle());
        JTextField tfAuthor = new JTextField(book.getAuthor());
        JTextField tfIsbn = new JTextField(book.getIsbn());
        JTextField tfGenre = new JTextField(book.getGenre());
        JTextField tfPages = new JTextField(String.valueOf(book.getPageCount()));

        panel.add(new JLabel("Item ID (read-only):")); panel.add(tfId);
        panel.add(new JLabel("Title:")); panel.add(tfTitle);
        panel.add(new JLabel("Author:")); panel.add(tfAuthor);
        panel.add(new JLabel("ISBN:")); panel.add(tfIsbn);
        panel.add(new JLabel("Genre:")); panel.add(tfGenre);
        panel.add(new JLabel("Page Count:")); panel.add(tfPages);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Book Details",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int pages = Integer.parseInt(tfPages.getText().trim());
                book.setTitle(tfTitle.getText());
                book.setAuthor(tfAuthor.getText());
                book.setIsbn(tfIsbn.getText());
                book.setGenre(tfGenre.getText());
                book.setPageCount(pages);

                saveDataQuietly();
                refreshList();
                setStatus("Updated book: " + book.getTitle());
            } catch (NumberFormatException ex) {
                showError("Page count must be a valid integer.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editMagazine(Magazine magazine) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField tfId = new JTextField(magazine.getItemId());
        tfId.setEditable(false);
        tfId.setBackground(new Color(240, 240, 240));

        JTextField tfTitle = new JTextField(magazine.getTitle());
        JTextField tfAuthor = new JTextField(magazine.getAuthor());
        JTextField tfIssn = new JTextField(magazine.getIssn());
        JTextField tfIssue = new JTextField(String.valueOf(magazine.getIssueNumber()));
        JTextField tfPubDate = new JTextField(magazine.getPublicationDate());

        panel.add(new JLabel("Item ID (read-only):")); panel.add(tfId);
        panel.add(new JLabel("Title:")); panel.add(tfTitle);
        panel.add(new JLabel("Author / Editor:")); panel.add(tfAuthor);
        panel.add(new JLabel("ISSN:")); panel.add(tfIssn);
        panel.add(new JLabel("Issue Number:")); panel.add(tfIssue);
        panel.add(new JLabel("Publication Date:")); panel.add(tfPubDate);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Magazine Details",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int issue = Integer.parseInt(tfIssue.getText().trim());
                magazine.setTitle(tfTitle.getText());
                magazine.setAuthor(tfAuthor.getText());
                magazine.setIssn(tfIssn.getText());
                magazine.setIssueNumber(issue);
                magazine.setPublicationDate(tfPubDate.getText());

                saveDataQuietly();
                refreshList();
                setStatus("Updated magazine: " + magazine.getTitle());
            } catch (NumberFormatException ex) {
                showError("Issue number must be a valid integer.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelectedItem() {
        LibraryItem selected = itemList.getSelectedValue();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete '" + selected.getTitle() + "' (" + selected.getItemId() + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            libraryManager.removeItem(selected.getItemId());
            saveDataQuietly();
            refreshList();
            setStatus("Deleted item: " + selected.getTitle());
        }
    }

    private void borrowSelectedItem() {
        LibraryItem selected = itemList.getSelectedValue();
        if (selected == null || selected.isBorrowed()) {
            return;
        }

        String borrower = JOptionPane.showInputDialog(this,
            "Enter borrower name for '" + selected.getTitle() + "':",
            "Borrow Item", JOptionPane.QUESTION_MESSAGE);

        if (borrower != null && !borrower.trim().isEmpty()) {
            if (libraryManager.borrowItem(selected.getItemId(), borrower)) {
                saveDataQuietly();
                refreshList();
                setStatus("Borrowed '" + selected.getTitle() + "' to " + borrower.trim());
            }
        }
    }

    private void returnSelectedItem() {
        LibraryItem selected = itemList.getSelectedValue();
        if (selected == null || !selected.isBorrowed()) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Return '" + selected.getTitle() + "' borrowed by " + selected.getBorrowedBy() + "?",
            "Confirm Return", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (libraryManager.returnItem(selected.getItemId())) {
                saveDataQuietly();
                refreshList();
                setStatus("Returned '" + selected.getTitle() + "'");
            }
        }
    }

    private void calculateLateFee() {
        LibraryItem selected = itemList.getSelectedValue();
        if (selected == null) {
            return;
        }

        String daysStr = JOptionPane.showInputDialog(this,
            "Enter days late for '" + selected.getTitle() + "':",
            "Calculate Late Fee", JOptionPane.QUESTION_MESSAGE);

        if (daysStr != null && !daysStr.trim().isEmpty()) {
            try {
                int daysLate = Integer.parseInt(daysStr.trim());
                if (daysLate < 0) {
                    showError("Days late cannot be negative.");
                    return;
                }

                double fee = selected.calculateLateFee(daysLate);
                String message = String.format(
                    "Item: %s (%s)\nDays Late: %d\nDaily Rate: %s/day\n\nTotal Late Fee: %s",
                    selected.getTitle(),
                    selected.getItemType(),
                    daysLate,
                    currencyFormat.format(selected.getDailyLateFee()),
                    currencyFormat.format(fee)
                );

                JOptionPane.showMessageDialog(this, message,
                    "Late Fee Calculation", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                showError("Please enter a valid number.");
            }
        }
    }

    private void resetSampleData() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Reset catalog to default sample items? Current changes will be overwritten.",
            "Reset Sample Data", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            loadSampleData();
            saveDataQuietly();
            refreshList();
            setStatus("Catalog reset to default sample data.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText("  " + message);
        }
    }

    /**
     * Custom card-style cell renderer for JList items.
     */
    private static class ItemListCellRenderer extends JPanel implements ListCellRenderer<LibraryItem> {
        private final JLabel titleLabel = new JLabel();
        private final JLabel subLabel = new JLabel();
        private final JLabel statusBadge = new JLabel();

        public ItemListCellRenderer() {
            setLayout(new BorderLayout(10, 4));
            setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                new EmptyBorder(8, 10, 8, 10)
            ));

            JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
            textPanel.setOpaque(false);

            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

            textPanel.add(titleLabel);
            textPanel.add(subLabel);

            statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
            statusBadge.setOpaque(true);
            statusBadge.setBorder(new EmptyBorder(3, 8, 3, 8));
            statusBadge.setHorizontalAlignment(SwingConstants.CENTER);

            JPanel badgeWrapper = new JPanel(new GridBagLayout());
            badgeWrapper.setOpaque(false);
            badgeWrapper.add(statusBadge);

            add(textPanel, BorderLayout.CENTER);
            add(badgeWrapper, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends LibraryItem> list, LibraryItem item,
                int index, boolean isSelected, boolean cellHasFocus) {
            titleLabel.setText(String.format("[%s] %s", item.getItemId(), item.getTitle()));
            subLabel.setText(String.format("%s  |  %s", item.getItemType(), item.getAuthor()));

            if (item.isBorrowed()) {
                statusBadge.setText("BORROWED");
                statusBadge.setBackground(new Color(254, 226, 226));
                statusBadge.setForeground(new Color(185, 28, 28));
            } else {
                statusBadge.setText("AVAILABLE");
                statusBadge.setBackground(new Color(220, 252, 231));
                statusBadge.setForeground(new Color(21, 128, 61));
            }

            if (isSelected) {
                setBackground(new Color(219, 234, 254));
                titleLabel.setForeground(new Color(30, 58, 138));
                subLabel.setForeground(new Color(51, 65, 85));
            } else {
                setBackground(index % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                titleLabel.setForeground(TEXT_PRIMARY);
                subLabel.setForeground(TEXT_MUTED);
            }
            return this;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryGUI gui = new LibraryGUI();
            gui.setVisible(true);
        });
    }
}