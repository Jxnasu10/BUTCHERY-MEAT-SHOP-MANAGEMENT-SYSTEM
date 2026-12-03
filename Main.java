import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;

public class Main extends JFrame {

    private MeatShopManager manager = new MeatShopManager();

    private Color maroon = new Color(110, 20, 35);

    private DecimalFormat money = new DecimalFormat("#,##0.00");

    private JPanel content;

    public Main() {

        setTitle("Fresh Cut Meat Shop Management System");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel header = new JLabel(
                "  FRESH CUT MEAT SHOP MANAGEMENT SYSTEM"
        );

        header.setOpaque(true);
        header.setBackground(maroon);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 21));
        header.setPreferredSize(new Dimension(1000, 65));

        add(header, BorderLayout.NORTH);

        JPanel sidebar = new JPanel(new GridLayout(6, 1, 5, 8));
        sidebar.setBackground(new Color(245, 240, 240));
        sidebar.setPreferredSize(new Dimension(205, 0));

        String[] buttons = {
            "Dashboard",
            "New Purchase",
            "Product Management",
            "Customer Management",
            "Stock Records",
            "Sales Records"
        };

        for (String name : buttons) {

            JButton button = new JButton(name);
            button.setFocusPainted(false);
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.addActionListener(e -> showPage(name));

            sidebar.add(button);
        }

        add(sidebar, BorderLayout.WEST);

        content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);

        add(content, BorderLayout.CENTER);

        showPage("Dashboard");
    }

    private void showPage(String page) {

        content.removeAll();

        if (page.equals("Dashboard")) {
            showDashboard();

        } else if (page.equals("New Purchase")) {
            showPurchase();

        } else if (page.equals("Product Management")) {
            showProducts();

        } else if (page.equals("Customer Management")) {
            showCustomers();

        } else if (page.equals("Stock Records")) {
            showStock();

        } else if (page.equals("Sales Records")) {
            showSales();
        }

        content.revalidate();
        content.repaint();
    }

    private JLabel title(String text) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setFont(new Font("Arial", Font.BOLD, 24));

        label.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        return label;
    }

    private void showDashboard() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        JLabel welcome = new JLabel(
                "<html><center>"
                + "<h1>Welcome to Fresh Cut Meat Shop!</h1>"
                + "<p>Manage products, purchases, customers, and stock records.</p>"
                + "</center></html>"
        );

        welcome.setFont(new Font("Arial", Font.PLAIN, 19));

        panel.add(welcome);

        content.add(panel, BorderLayout.CENTER);
    }

    // NEW PURCHASE
    private void showPurchase() {

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);

        GridBagConstraints g = new GridBagConstraints();

        g.insets = new Insets(8, 10, 8, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JComboBox<Product> productBox = new JComboBox<>();

        for (Product p : manager.getProducts()) {
            productBox.addItem(p);
        }

        JTextField nameField = new JTextField(18);
        JTextField stockField = new JTextField(18);
        JTextField priceField = new JTextField(18);
        JTextField kilosField = new JTextField(18);
        JTextField totalField = new JTextField(18);
        JTextField cashField = new JTextField(18);
        JTextField changeField = new JTextField(18);

        nameField.setEditable(false);
        stockField.setEditable(false);
        priceField.setEditable(false);
        totalField.setEditable(false);
        changeField.setEditable(false);

        JCheckBox regularBox = new JCheckBox(
                "Regular customer (optional)"
        );

        JComboBox<Customer> customerBox = new JComboBox<>();

        customerBox.addItem(null);

        for (Customer c : manager.getCustomers()) {
            customerBox.addItem(c);
        }

        customerBox.setEnabled(false);

        regularBox.addActionListener(e -> {
            customerBox.setEnabled(regularBox.isSelected());
        });

        Runnable updateProduct = () -> {

            Product p = (Product) productBox.getSelectedItem();

            if (p != null) {

                nameField.setText(p.getProductName());

                stockField.setText(
                        money.format(p.getStock()) + " kg"
                );

                priceField.setText(
                        "₱" + money.format(p.getPrice()) + " per kg"
                );

                updateTotal(
                        kilosField,
                        priceField,
                        totalField,
                        cashField,
                        changeField
                );

            } else {

                nameField.setText("");
                stockField.setText("");
                priceField.setText("");
            }
        };

        productBox.addActionListener(e -> updateProduct.run());

        kilosField.addKeyListener(new java.awt.event.KeyAdapter() {

            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {

                updateTotal(
                        kilosField,
                        priceField,
                        totalField,
                        cashField,
                        changeField
                );
            }
        });

        cashField.addKeyListener(new java.awt.event.KeyAdapter() {

            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {

                updateTotal(
                        kilosField,
                        priceField,
                        totalField,
                        cashField,
                        changeField
                );
            }
        });

        JButton complete = new JButton("COMPLETE PURCHASE");

        complete.setBackground(maroon);
        complete.setForeground(Color.WHITE);
        complete.setFont(new Font("Arial", Font.BOLD, 14));

        complete.addActionListener(e -> {

            try {

                Product p = (Product) productBox.getSelectedItem();

                if (p == null) {
                    throw new IllegalArgumentException(
                            "Please add and select a product first."
                    );
                }

                double kilos = Double.parseDouble(
                        kilosField.getText().trim()
                );

                double cash = Double.parseDouble(
                        cashField.getText().trim()
                );

                String customerName = "Walk-in Customer";

                if (regularBox.isSelected()) {

                    Customer c = (Customer) customerBox.getSelectedItem();

                    if (c == null) {
                        throw new IllegalArgumentException(
                                "Select a regular customer."
                        );
                    }

                    customerName = c.getName();
                }

                Sale sale = manager.completePurchase(
                        p,
                        kilos,
                        cash,
                        customerName
                );

                JOptionPane.showMessageDialog(
                        this,

                        "PURCHASE SUCCESSFUL!\n\n"
                        + "Purchase ID: " + sale.getPurchaseId()
                        + "\nProduct: " + sale.getProductName()
                        + "\nQuantity: " + money.format(sale.getQuantity()) + " kg"
                        + "\nPrice per kilo: ₱" + money.format(sale.getPricePerKilo())
                        + "\nTotal payment: ₱" + money.format(sale.getTotal())
                        + "\nCash received: ₱" + money.format(sale.getCashReceived())
                        + "\nChange: ₱" + money.format(sale.getChange())
                        + "\nCustomer: " + sale.getCustomerName(),

                        "Purchase Receipt",

                        JOptionPane.INFORMATION_MESSAGE
                );

                showPurchase();

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter a valid quantity and cash amount."
                );

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage()
                );
            }
        });

        int row = 0;

        addRow(form, g, row++, "Product ID:", productBox);
        addRow(form, g, row++, "Product Name:", nameField);
        addRow(form, g, row++, "Available Stock:", stockField);
        addRow(form, g, row++, "Quantity (kg):", kilosField);
        addRow(form, g, row++, "Price per Kilo:", priceField);
        addRow(form, g, row++, "Total Payment:", totalField);
        addRow(form, g, row++, "Cash Received (₱):", cashField);
        addRow(form, g, row++, "Change:", changeField);
        addRow(form, g, row++, "", regularBox);
        addRow(form, g, row++, "Regular Customer:", customerBox);

        g.gridx = 1;
        g.gridy = row;

        form.add(complete, g);

        content.add(title("NEW PURCHASE"), BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);

        updateProduct.run();
    }

    // CALCULATE TOTAL AND CHANGE
    private void updateTotal(
            JTextField kilos,
            JTextField price,
            JTextField total,
            JTextField cash,
            JTextField change) {

        try {

            String priceText = price.getText()
                    .replace("₱", "")
                    .replace(" per kg", "")
                    .replace(",", "")
                    .trim();

            double quantity = Double.parseDouble(
                    kilos.getText().trim()
            );

            double pricePerKilo = Double.parseDouble(priceText);

            double amount = quantity * pricePerKilo;

            total.setText("₱" + money.format(amount));

            double received = Double.parseDouble(
                    cash.getText().trim()
            );

            if (received >= amount) {

                change.setText(
                        "₱" + money.format(received - amount)
                );

            } else {

                change.setText("Insufficient cash");
            }

        } catch (Exception e) {

            total.setText("");
            change.setText("");
        }
    }

    // ADD FORM ROW
    private void addRow(
            JPanel panel,
            GridBagConstraints g,
            int row,
            String label,
            Component field) {

        g.gridy = row;
        g.gridx = 0;
        g.weightx = 0.35;

        panel.add(new JLabel(label), g);

        g.gridx = 1;
        g.weightx = 0.65;

        panel.add(field, g);
    }

    // PRODUCT MANAGEMENT
    private void showProducts() {

        JPanel page = new JPanel(new BorderLayout());

        page.add(title("PRODUCT MANAGEMENT"), BorderLayout.NORTH);

        String[] columns = {
            "Product ID",
            "Category",
            "Product Name",
            "Price per kg",
            "Stock (kg)"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Product p : manager.getProducts()) {

            model.addRow(new Object[]{
                p.getProductId(),
                p.getCategory(),
                p.getProductName(),
                "₱" + money.format(p.getPrice()),
                money.format(p.getStock())
            });
        }

        JTable table = new JTable(model);

        page.add(new JScrollPane(table), BorderLayout.CENTER);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel();

        JButton add = new JButton("ADD PRODUCT");
        JButton delete = new JButton("DELETE PRODUCT");

        add.addActionListener(e -> {

            JTextField name = new JTextField();

            JComboBox<String> category = new JComboBox<>(
                    new String[]{"Meat", "Fish", "Seafood"}
            );

            JTextField price = new JTextField();
            JTextField stock = new JTextField();

            Object[] fields = {
                "Product Name:",
                name,
                "Category:",
                category,
                "Price per kilo (₱):",
                price,
                "Initial stock (kg):",
                stock
            };

            int result = JOptionPane.showConfirmDialog(
                    this,
                    fields,
                    "Add Product",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                try {

                    double productPrice = Double.parseDouble(
                            price.getText().trim()
                    );

                    double productStock = Double.parseDouble(
                            stock.getText().trim()
                    );

                    if (name.getText().trim().isEmpty()
                            || productPrice <= 0
                            || productStock < 0
                            || Double.isInfinite(productPrice)
                            || Double.isNaN(productPrice)
                            || Double.isInfinite(productStock)
                            || Double.isNaN(productStock)) {

                        throw new IllegalArgumentException();
                    }

                    manager.addProduct(
                            name.getText().trim(),
                            (String) category.getSelectedItem(),
                            productPrice,
                            productStock
                    );

                    JOptionPane.showMessageDialog(
                            this,
                            "Product successfully added!"
                    );

                    showProducts();

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Enter a valid product name, price, and stock."
                    );
                }
            }
        });

        // DELETE PRODUCT BUTTON
        delete.addActionListener(e -> {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select a product to delete."
                );

                return;
            }

            String productId = model.getValueAt(
                    selectedRow, 0
            ).toString();

            String productName = model.getValueAt(
                    selectedRow, 2
            ).toString();

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete "
                    + productName + " (" + productId + ")?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {

                try {

                    manager.deleteProduct(productId);

                    JOptionPane.showMessageDialog(
                            this,
                            "Product successfully deleted!"
                    );

                    showProducts();

                } catch (IllegalArgumentException ex) {

                    JOptionPane.showMessageDialog(
                            this,
                            ex.getMessage()
                    );
                }
            }
        });

        buttonPanel.add(add);
        buttonPanel.add(delete);

        page.add(buttonPanel, BorderLayout.SOUTH);

        content.add(page);
    }

    // CUSTOMER MANAGEMENT
    private void showCustomers() {

        JPanel page = new JPanel(new BorderLayout());

        page.add(
                title("REGULAR CUSTOMER MANAGEMENT"),
                BorderLayout.NORTH
        );

        String[] columns = {
            "Customer ID",
            "Customer Name",
            "Contact Number"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Customer c : manager.getCustomers()) {

            model.addRow(new Object[]{
                c.getCustomerId(),
                c.getName(),
                c.getContactNumber()
            });
        }

        JTable table = new JTable(model);

        page.add(new JScrollPane(table), BorderLayout.CENTER);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel();

        JButton add = new JButton("ADD REGULAR CUSTOMER");
        JButton delete = new JButton("DELETE CUSTOMER");

        add.addActionListener(e -> {

            JTextField name = new JTextField();
            JTextField contact = new JTextField();

            Object[] fields = {
                "Customer Name:",
                name,
                "Contact Number:",
                contact
            };

            int result = JOptionPane.showConfirmDialog(
                    this,
                    fields,
                    "Add Regular Customer",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                if (name.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Customer name is required to register."
                    );

                    return;
                }

                manager.addCustomer(
                        name.getText().trim(),
                        contact.getText().trim()
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Customer successfully added!"
                );

                showCustomers();
            }
        });

        // DELETE CUSTOMER BUTTON
        delete.addActionListener(e -> {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select a customer to delete."
                );

                return;
            }

            String customerId = model.getValueAt(
                    selectedRow, 0
            ).toString();

            String customerName = model.getValueAt(
                    selectedRow, 1
            ).toString();

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete "
                    + customerName + " (" + customerId + ")?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {

                try {

                    manager.deleteCustomer(customerId);

                    JOptionPane.showMessageDialog(
                            this,
                            "Customer successfully deleted!"
                    );

                    showCustomers();

                } catch (IllegalArgumentException ex) {

                    JOptionPane.showMessageDialog(
                            this,
                            ex.getMessage()
                    );
                }
            }
        });

        buttonPanel.add(add);
        buttonPanel.add(delete);

        page.add(buttonPanel, BorderLayout.SOUTH);

        content.add(page);
    }

    // STOCK RECORDS
    private void showStock() {

        JPanel page = new JPanel(new BorderLayout());

        page.add(
                title("STOCK RECORDS"),
                BorderLayout.NORTH
        );

        String[] columns = {
            "Date",
            "Product ID",
            "Product Name",
            "Stock Activity",
            "Quantity"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (String record : manager.getStockRecords()) {

            String[] data = record.split("\\|", -1);

            if (data.length >= 5) {

                model.addRow(new Object[]{
                    data[0].trim(),
                    data[1].trim(),
                    data[2].trim(),
                    data[3].trim(),
                    data[4].trim()
                });
            }
        }

        JTable table = new JTable(model);

        page.add(new JScrollPane(table), BorderLayout.CENTER);

        content.add(page);
    }

    // SALES RECORDS
    private void showSales() {

        JPanel page = new JPanel(new BorderLayout());

        page.add(
                title("SALES RECORDS"),
                BorderLayout.NORTH
        );

        String[] columns = {
            "Purchase ID",
            "Date",
            "Product",
            "Quantity (kg)",
            "Price/kg",
            "Total Payment",
            "Cash Received",
            "Change",
            "Customer"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Sale s : manager.getSales()) {

            model.addRow(new Object[]{
                s.getPurchaseId(),
                s.getDate(),
                s.getProductName(),
                money.format(s.getQuantity()),
                money.format(s.getPricePerKilo()),
                money.format(s.getTotal()),
                money.format(s.getCashReceived()),
                money.format(s.getChange()),
                s.getCustomerName()
            });
        }

        JTable table = new JTable(model);

        page.add(new JScrollPane(table), BorderLayout.CENTER);

        content.add(page);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            Main main = new Main();

            main.setVisible(true);
        });
    }
}
