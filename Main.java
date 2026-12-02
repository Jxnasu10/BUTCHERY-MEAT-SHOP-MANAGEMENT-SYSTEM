import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class Main extends JFrame {

private MeatShopManager manager = new MeatShopManager();
private JPanel contentPanel;

private final Color MAROON = new Color(139, 25, 28);
private final Color LIGHT = new Color(247, 246, 248);

public Main() {
    setTitle("Fresh Cut Meat Shop");
    setSize(1100, 700);
    setMinimumSize(new Dimension(900, 600));
    setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());
    getContentPane().setBackground(LIGHT);

    add(createHeader(), BorderLayout.NORTH);
    add(createSidebar(), BorderLayout.WEST);

    contentPanel = new JPanel(new BorderLayout());
    contentPanel.setBackground(LIGHT);
    contentPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

    add(contentPanel, BorderLayout.CENTER);
    add(createFooter(), BorderLayout.SOUTH);

    showWelcome();

    addWindowListener(new java.awt.event.WindowAdapter() {
        @Override
        public void windowClosing(java.awt.event.WindowEvent e) {
            exitProgram();
        }
    });
}

private JPanel createHeader() {

    JPanel panel = new JPanel(new BorderLayout());

    panel.setBackground(MAROON);
    panel.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

    JLabel title = new JLabel("FRESH CUT MEAT SHOP");
    title.setForeground(Color.WHITE);
    title.setFont(new Font("Arial", Font.BOLD, 30));

    JLabel subtitle = new JLabel("Management System");
    subtitle.setForeground(Color.WHITE);
    subtitle.setFont(new Font("Arial", Font.PLAIN, 18));

    JPanel text = new JPanel();
    text.setOpaque(false);
    text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

    text.add(title);
    text.add(subtitle);

    panel.add(text, BorderLayout.CENTER);

    return panel;
}

private JPanel createSidebar() {

    JPanel side = new JPanel();

    side.setPreferredSize(new Dimension(255, 0));
    side.setBackground(new Color(238, 237, 240));
    side.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));

    side.setLayout(new GridLayout(9, 1, 0, 9));

    addMenuButton(side, "Product Management", this::showProducts);
    addMenuButton(side, "Inventory Management", this::showInventory);
    addMenuButton(side, "Customer Management", this::showCustomers);
    addMenuButton(side, "New Purchase", this::newPurchase);
    addMenuButton(side, "Sales Records", this::showSales);
    addMenuButton(side, "Sales Reports", this::showReport);
    addMenuButton(side, "Low Stock Alerts", this::showLowStock);
    addMenuButton(side, "Search Products", this::searchProducts);
    addMenuButton(side, "Exit", this::exitProgram);

    return side;
}

private void addMenuButton(JPanel parent, String label, Runnable action) {

    JButton button = new JButton(label);

    button.setFont(new Font("Arial", Font.BOLD, 15));
    button.setFocusPainted(false);
    button.setBackground(Color.WHITE);
    button.setForeground(new Color(35, 35, 45));

    button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(195, 195, 205)),
            BorderFactory.createEmptyBorder(12, 10, 12, 10)));

    button.addActionListener(e -> action.run());

    parent.add(button);
}

private JPanel createFooter() {

    JPanel footer = new JPanel(new BorderLayout());

    footer.setBackground(new Color(238, 237, 240));
    footer.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

    footer.add(new JLabel("Today: " + LocalDate.now()), BorderLayout.WEST);

    JLabel slogan = new JLabel("Fresh Products. Better Service.");
    slogan.setFont(new Font("Arial", Font.ITALIC, 14));

    footer.add(slogan, BorderLayout.EAST);

    return footer;
}

private void setContent(JComponent component) {

    contentPanel.removeAll();

    contentPanel.add(component, BorderLayout.CENTER);

    contentPanel.revalidate();
    contentPanel.repaint();
}

private JPanel page(String title) {

    JPanel panel = new JPanel(new BorderLayout(10, 15));

    panel.setBackground(LIGHT);

    JLabel heading = new JLabel(title);

    heading.setFont(new Font("Arial", Font.BOLD, 25));
    heading.setForeground(MAROON);

    panel.add(heading, BorderLayout.NORTH);

    return panel;
}

private void showWelcome() {

    JPanel welcome = new JPanel(new GridBagLayout());

    welcome.setBackground(Color.WHITE);

    welcome.setBorder(BorderFactory.createLineBorder(
            new Color(200, 200, 210), 2));

    JPanel words = new JPanel();

    words.setOpaque(false);
    words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));

    JLabel line1 = new JLabel("Welcome to");

    line1.setFont(new Font("Arial", Font.BOLD, 38));
    line1.setForeground(MAROON);
    line1.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel line2 = new JLabel("Fresh Cut Meat Shop!");

    line2.setFont(new Font("Arial", Font.BOLD, 38));
    line2.setForeground(MAROON);
    line2.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel line3 = new JLabel(
            "Manage your products, customers, and sales with ease.");

    line3.setFont(new Font("Arial", Font.PLAIN, 20));
    line3.setAlignmentX(Component.CENTER_ALIGNMENT);

    words.add(line1);
    words.add(Box.createVerticalStrut(5));
    words.add(line2);
    words.add(Box.createVerticalStrut(20));
    words.add(line3);

    welcome.add(words);

    setContent(welcome);
}

private JTable makeTable(String[] columns) {

    DefaultTableModel model = new DefaultTableModel(columns, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    JTable table = new JTable(model);

    table.setFont(new Font("Arial", Font.PLAIN, 14));
    table.setRowHeight(27);

    table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14));

    return table;
}

// PRODUCT MANAGEMENT

private void showProducts() {

    JPanel panel = page("Product Management");

    JTable table = makeTable(new String[]{
        "Product ID", "Product Name", "Category",
        "Price / KG", "Stock / KG"
    });

    refreshProductTable(table);

    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

    buttons.setBackground(LIGHT);

    JButton add = new JButton("Add Product");
    JButton update = new JButton("Update Selected");
    JButton delete = new JButton("Delete Selected");

    add.addActionListener(e -> addProduct());
    update.addActionListener(e -> updateProduct(table));
    delete.addActionListener(e -> deleteProduct(table));

    buttons.add(add);
    buttons.add(update);
    buttons.add(delete);

    panel.add(buttons, BorderLayout.SOUTH);

    setContent(panel);
}

private void refreshProductTable(JTable table) {

    DefaultTableModel model =
            (DefaultTableModel) table.getModel();

    model.setRowCount(0);

    for (Product p : manager.getProducts()) {

        model.addRow(new Object[]{
            p.getProductId(),
            p.getProductName(),
            p.getCategory(),
            String.format("₱%.2f", p.getPrice()),
            String.format("%.2f", p.getStock())
        });
    }
}

private void addProduct() {

    JTextField id = new JTextField();
    JTextField name = new JTextField();

    JComboBox<String> category =
            new JComboBox<>(new String[]{"Meat", "Fish", "Seafood"});

    JTextField price = new JTextField();
    JTextField stock = new JTextField();

    Object[] fields = {
        "Product ID:", id,
        "Product Name:", name,
        "Category:", category,
        "Price per KG:", price,
        "Initial Stock (KG):", stock
    };

    if (JOptionPane.showConfirmDialog(
            this, fields, "Add Product",
            JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

        try {

            boolean ok = manager.addProduct(
                    id.getText().trim(),
                    name.getText().trim(),
                    (String) category.getSelectedItem(),
                    Double.parseDouble(price.getText()),
                    Double.parseDouble(stock.getText())
            );

            if (ok) {
                message("Product added successfully.");
                showProducts();
            } else {
                message("Please check the details. ID may already exist.");
            }

        } catch (NumberFormatException ex) {
            message("Enter a valid price and stock quantity.");
        }
    }
}

private void updateProduct(JTable table) {

    int row = table.getSelectedRow();

    if (row < 0) {
        message("Select a product first.");
        return;
    }

    String id = table.getValueAt(row, 0).toString();

    Product p = manager.findProduct(id);

    JTextField name = new JTextField(p.getProductName());
    JTextField price = new JTextField(String.valueOf(p.getPrice()));

    Object[] fields = {
        "New Product Name:", name,
        "New Price per KG:", price
    };

    if (JOptionPane.showConfirmDialog(
            this, fields, "Update Product",
            JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

        try {

            if (manager.updateProduct(
                    id,
                    name.getText().trim(),
                    Double.parseDouble(price.getText()))) {

                message("Product updated.");
                showProducts();

            } else {
                message("Invalid details.");
            }

        } catch (NumberFormatException ex) {
            message("Enter a valid price.");
        }
    }
}

private void deleteProduct(JTable table) {

    int row = table.getSelectedRow();

    if (row < 0) {
        message("Select a product first.");
        return;
    }

    String id = table.getValueAt(row, 0).toString();

    if (JOptionPane.showConfirmDialog(
            this, "Delete product " + id + "?",
            "Confirm", JOptionPane.YES_NO_OPTION)
            == JOptionPane.YES_OPTION) {

        if (manager.deleteProduct(id)) {
            message("Product deleted.");
            showProducts();
        } else {
            message("This product has sales history and cannot be deleted.");
        }
    }
}

// INVENTORY MANAGEMENT

private void showInventory() {

    JPanel panel = page("Inventory Management");

    JTable table = makeTable(new String[]{
        "Product ID", "Product", "Category",
        "Stock (KG)", "Status"
    });

    DefaultTableModel model =
            (DefaultTableModel) table.getModel();

    for (Product p : manager.getProducts()) {

        model.addRow(new Object[]{
            p.getProductId(),
            p.getProductName(),
            p.getCategory(),
            p.getStock(),
            p.getStock() <= 5 ? "LOW STOCK" : "Available"
        });
    }

    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    JButton restock = new JButton("Restock Selected Product");

    restock.addActionListener(e -> {

        int row = table.getSelectedRow();

        if (row < 0) {
            message("Select a product first.");
            return;
        }

        String id = table.getValueAt(row, 0).toString();

        String input = JOptionPane.showInputDialog(
                this, "Quantity to add (KG):");

        if (input != null) {

            try {

                if (manager.restock(id, Double.parseDouble(input))) {
                    message("Stock updated.");
                    showInventory();
                } else {
                    message("Enter a quantity greater than zero.");
                }

            } catch (NumberFormatException ex) {
                message("Enter a valid number.");
            }
        }
    });

    JButton history = new JButton("View Stock History");

    history.addActionListener(e ->
            showText("Stock History",
                    String.join("\n", manager.getStockHistory())));

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

    buttons.setBackground(LIGHT);

    buttons.add(restock);
    buttons.add(history);

    panel.add(buttons, BorderLayout.SOUTH);

    setContent(panel);
}

// CUSTOMER MANAGEMENT

private void showCustomers() {

    JPanel panel = page("Customer Management");

    JTable table = makeTable(new String[]{
        "Customer ID", "Name", "Contact Number"
    });

    refreshCustomerTable(table);

    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

    buttons.setBackground(LIGHT);

    JButton add = new JButton("Register Customer");
    JButton update = new JButton("Update Selected");
    JButton delete = new JButton("Delete Selected");

    add.addActionListener(e -> addCustomer());
    update.addActionListener(e -> updateCustomer(table));
    delete.addActionListener(e -> deleteCustomer(table));

    buttons.add(add);
    buttons.add(update);
    buttons.add(delete);

    panel.add(buttons, BorderLayout.SOUTH);

    setContent(panel);
}

private void refreshCustomerTable(JTable table) {

    DefaultTableModel model =
            (DefaultTableModel) table.getModel();

    model.setRowCount(0);

    for (Customer c : manager.getCustomers()) {

        model.addRow(new Object[]{
            c.getCustomerId(),
            c.getName(),
            c.getContactNumber()
        });
    }
}

private void addCustomer() {

    JTextField id = new JTextField();
    JTextField name = new JTextField();
    JTextField contact = new JTextField();

    Object[] fields = {
        "Customer ID:", id,
        "Customer Name:", name,
        "Contact Number:", contact
    };

    if (JOptionPane.showConfirmDialog(
            this, fields, "Register Customer",
            JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

        if (manager.addCustomer(
                id.getText().trim(),
                name.getText().trim(),
                contact.getText().trim())) {

            message("Customer registered.");
            showCustomers();

        } else {
            message("Please check the details. ID may already exist.");
        }
    }
}

private void updateCustomer(JTable table) {

    int row = table.getSelectedRow();

    if (row < 0) {
        message("Select a customer first.");
        return;
    }

    String id = table.getValueAt(row, 0).toString();

    Customer c = manager.findCustomer(id);

    JTextField name = new JTextField(c.getName());
    JTextField contact = new JTextField(c.getContactNumber());

    Object[] fields = {
        "New Name:", name,
        "New Contact Number:", contact
    };

    if (JOptionPane.showConfirmDialog(
            this, fields, "Update Customer",
            JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

        if (manager.updateCustomer(
                id,
                name.getText().trim(),
                contact.getText().trim())) {

            message("Customer updated.");
            showCustomers();

        } else {
            message("Invalid details.");
        }
    }
}

private void deleteCustomer(JTable table) {

    int row = table.getSelectedRow();

    if (row < 0) {
        message("Select a customer first.");
        return;
    }

    String id = table.getValueAt(row, 0).toString();

    if (JOptionPane.showConfirmDialog(
            this, "Delete customer " + id + "?",
            "Confirm", JOptionPane.YES_NO_OPTION)
            == JOptionPane.YES_OPTION) {

        if (manager.deleteCustomer(id)) {
            message("Customer deleted.");
            showCustomers();
        } else {
            message("This customer has sales history and cannot be deleted.");
        }
    }
}

// PURCHASE SYSTEM

private void newPurchase() {

    if (manager.getCustomers().isEmpty()
            || manager.getProducts().isEmpty()) {

        message("Register at least one customer and add at least one product first.");
        return;
    }

    JTextField customerId = new JTextField();
    JTextField productId = new JTextField();
    JTextField quantity = new JTextField();
    JTextField cash = new JTextField();

    Object[] fields = {
        "Customer ID:", customerId,
        "Product ID:", productId,
        "Quantity (KG):", quantity,
        "Cash Received (₱):", cash
    };

    if (JOptionPane.showConfirmDialog(
            this, fields, "New Purchase",
            JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

        try {

            showText("Purchase Receipt",
                    manager.createPurchase(
                            customerId.getText().trim(),
                            productId.getText().trim(),
                            Double.parseDouble(quantity.getText()),
                            Double.parseDouble(cash.getText())
                    ));

        } catch (NumberFormatException ex) {
            message("Enter valid numbers for quantity and cash.");
        }
    }
}

// SALES RECORDS

private void showSales() {

    JPanel panel = page("Sales Records");

    JTable table = makeTable(new String[]{
        "Transaction ID", "Customer", "Date",
        "Total", "Cash", "Change"
    });

    DefaultTableModel model =
            (DefaultTableModel) table.getModel();

    for (Sale s : manager.getSales()) {

        model.addRow(new Object[]{
            s.getTransactionId(),
            s.getCustomerName(),
            s.getDate(),
            String.format("₱%.2f", s.getTotal()),
            String.format("₱%.2f", s.getCashReceived()),
            String.format("₱%.2f", s.getChange())
        });
    }

    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    setContent(panel);
}

// SALES REPORT

private void showReport() {
    showText("Sales Report", manager.getDailyReport());
}

// LOW STOCK ALERT

private void showLowStock() {

    StringBuilder text = new StringBuilder(
            "LOW STOCK PRODUCTS (5 KG OR BELOW)\n\n");

    boolean found = false;

    for (Product p : manager.getProducts()) {

        if (p.getStock() <= 5) {

            text.append(p.getProductName())
                    .append(" - ")
                    .append(p.getStock())
                    .append(" KG\n");

            found = true;
        }
    }

    if (!found) {
        text.append("All products have sufficient stock.");
    }

    showText("Low Stock Alerts", text.toString());
}

// SEARCH PRODUCTS

private void searchProducts() {

    String id = JOptionPane.showInputDialog(
            this, "Enter Product ID or product name:");

    if (id == null || id.trim().isEmpty()) {
        return;
    }

    StringBuilder result = new StringBuilder();

    for (Product p : manager.getProducts()) {

        if (p.getProductId().equalsIgnoreCase(id.trim())
                || p.getProductName().toLowerCase()
                .contains(id.trim().toLowerCase())) {

            result.append("Product ID: ")
                    .append(p.getProductId())
                    .append("\nName: ")
                    .append(p.getProductName())
                    .append("\nCategory: ")
                    .append(p.getCategory())
                    .append(String.format(
                            "\nPrice: ₱%.2f per KG\nStock: %.2f KG\n\n",
                            p.getPrice(), p.getStock()));
        }
    }

    if (result.length() == 0) {
        result.append("No matching product found.");
    }

    showText("Search Results", result.toString());
}

// DISPLAY MESSAGES

private void showText(String title, String text) {

    JTextArea area = new JTextArea(text, 12, 35);

    area.setFont(new Font("Monospaced", Font.PLAIN, 14));
    area.setEditable(false);

    JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            title,
            JOptionPane.INFORMATION_MESSAGE
    );
}

private void message(String text) {
    JOptionPane.showMessageDialog(this, text);
}

// EXIT

private void exitProgram() {

    if (JOptionPane.showConfirmDialog(
            this, "Are you sure you want to exit?",
            "Exit", JOptionPane.YES_NO_OPTION)
            == JOptionPane.YES_OPTION) {

        manager.saveAll();

        dispose();

        System.exit(0);
    }
}

public static void main(String[] args) {

    SwingUtilities.invokeLater(() ->
            new Main().setVisible(true));
}
}
