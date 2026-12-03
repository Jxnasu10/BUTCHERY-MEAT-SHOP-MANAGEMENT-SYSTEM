import java.io.*;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MeatShopManager {

    private ArrayList<Product> products = new ArrayList<>();
    private ArrayList<Customer> customers = new ArrayList<>();
    private ArrayList<Sale> sales = new ArrayList<>();
    private ArrayList<String> stockRecords = new ArrayList<>();

    private final String PRODUCT_FILE = "products.txt";
    private final String CUSTOMER_FILE = "customers.txt";
    private final String SALES_FILE = "sales.txt";
    private final String STOCK_FILE = "stock_history.txt";

    public MeatShopManager() {
        loadProducts();
        loadCustomers();
        loadSales();
        loadStockRecords();
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    public ArrayList<Sale> getSales() {
        return sales;
    }

    public ArrayList<String> getStockRecords() {
        return stockRecords;
    }

    // AUTOMATIC PRODUCT ID
    public String generateProductId() {

        int highest = 0;

        for (Product p : products) {
            try {
                int number = Integer.parseInt(
                        p.getProductId().replace("PR-", "")
                );

                if (number > highest) {
                    highest = number;
                }

            } catch (NumberFormatException e) {
                // Skip IDs that do not follow the expected format
            }
        }

        return String.format("PR-%04d", highest + 1);
    }

    // AUTOMATIC PURCHASE ID
    public String generatePurchaseId() {

        int highest = 0;

        for (Sale s : sales) {
            try {
                int number = Integer.parseInt(
                        s.getPurchaseId().replace("P-", "")
                );

                if (number > highest) {
                    highest = number;
                }

            } catch (NumberFormatException e) {
                // Skip invalid IDs
            }
        }

        return String.format("P-%04d", highest + 1);
    }

    // ADD PRODUCT
    public void addProduct(String name, String category,
                           double price, double stock) {

        String id = generateProductId();

        Product product;

        if (category.equals("Meat")) {
            product = new Meat(id, name, price, stock);
        } else if (category.equals("Fish")) {
            product = new Fish(id, name, price, stock);
        } else {
            product = new Seafood(id, name, price, stock);
        }

        products.add(product);

        addStockRecord(id, name, "INITIAL STOCK", stock);

        saveProducts();
    }

    // DELETE PRODUCT
    public void deleteProduct(String productId) {

        Product selectedProduct = null;

        // Find the product
        for (Product p : products) {

            if (p.getProductId().equals(productId)) {
                selectedProduct = p;
                break;
            }
        }

        if (selectedProduct == null) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }

        // Check if the product has sales history
        for (Sale s : sales) {

            if (s.getProductId().equals(productId)) {

                throw new IllegalArgumentException(
                        "This product cannot be deleted because it "
                        + "already has sales history."
                );
            }
        }

        // Delete product
        products.remove(selectedProduct);

        // Save updated product list
        saveProducts();
    }

    // ADD REGULAR CUSTOMER
    public void addCustomer(String name, String contact) {

        int highest = 0;

        for (Customer c : customers) {
            try {
                int number = Integer.parseInt(
                        c.getCustomerId().replace("C-", "")
                );

                if (number > highest) {
                    highest = number;
                }

            } catch (NumberFormatException e) {
                // Skip invalid customer IDs
            }
        }

        String id = String.format("C-%04d", highest + 1);

        Customer customer = new Customer(id, name, contact);

        customers.add(customer);

        saveCustomers();
    }

    // DELETE CUSTOMER
    public void deleteCustomer(String customerId) {

        Customer selectedCustomer = null;

        // Find the customer
        for (Customer c : customers) {

            if (c.getCustomerId().equals(customerId)) {
                selectedCustomer = c;
                break;
            }
        }

        if (selectedCustomer == null) {
            throw new IllegalArgumentException(
                    "Customer not found."
            );
        }

        // Check if the customer has sales history
        for (Sale s : sales) {

            if (s.getCustomerName().equalsIgnoreCase(
                    selectedCustomer.getName())) {

                throw new IllegalArgumentException(
                        "This customer cannot be deleted because "
                        + "they already have sales history."
                );
            }
        }

        // Delete customer
        customers.remove(selectedCustomer);

        // Save updated customer list
        saveCustomers();
    }

    // COMPLETE PURCHASE
    public Sale completePurchase(Product product, double kilos,
                                 double cash, String customerName) {

        if (product == null) {
            throw new IllegalArgumentException("Please select a product.");
        }

        if (kilos <= 0 || Double.isNaN(kilos)
                || Double.isInfinite(kilos)) {

            throw new IllegalArgumentException(
                    "Enter a valid quantity in kilograms."
            );
        }

        if (kilos > product.getStock()) {
            throw new IllegalArgumentException(
                    "Not enough stock available."
            );
        }

        double total = kilos * product.getPrice();

        if (cash < total || Double.isNaN(cash)
                || Double.isInfinite(cash)) {

            throw new IllegalArgumentException(
                    "Cash received is not enough."
            );
        }

        String purchaseId = generatePurchaseId();

        Sale sale = new Sale(
                purchaseId,
                product.getProductId(),
                product.getProductName(),
                kilos,
                product.getPrice(),
                cash,
                customerName
        );

        sales.add(sale);

        product.setStock(product.getStock() - kilos);

        addStockRecord(
                product.getProductId(),
                product.getProductName(),
                "SALE",
                -kilos
        );

        saveProducts();
        saveSales();
        saveStockRecords();

        return sale;
    }

    // ADD STOCK RECORD
    private void addStockRecord(String id, String name,
                                String type, double amount) {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String date = LocalDateTime.now().format(formatter);

        String record = date + " | "
                + id + " | "
                + name + " | "
                + type + " | "
                + String.format("%.2f kg", amount);

        stockRecords.add(record);

        saveStockRecords();
    }

    // SAVE PRODUCTS
    private void saveProducts() {

        try (PrintWriter writer =
                new PrintWriter(new FileWriter(PRODUCT_FILE))) {

            for (Product p : products) {

                writer.println(
                        p.getProductId() + "|"
                        + p.getCategory() + "|"
                        + p.getProductName() + "|"
                        + p.getPrice() + "|"
                        + p.getStock()
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving products: " + e.getMessage());
        }
    }

    // LOAD PRODUCTS
    private void loadProducts() {

        File file = new File(PRODUCT_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length >= 5) {

                    String id = data[0];
                    String category = data[1];
                    String name = data[2];

                    double price = Double.parseDouble(data[3]);
                    double stock = Double.parseDouble(data[4]);

                    Product product;

                    if (category.equals("Meat")) {
                        product = new Meat(id, name, price, stock);
                    } else if (category.equals("Fish")) {
                        product = new Fish(id, name, price, stock);
                    } else {
                        product = new Seafood(id, name, price, stock);
                    }

                    products.add(product);
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading products: " + e.getMessage());
        }
    }

    // SAVE CUSTOMERS
    private void saveCustomers() {

        try (PrintWriter writer =
                new PrintWriter(new FileWriter(CUSTOMER_FILE))) {

            for (Customer c : customers) {

                writer.println(
                        c.getCustomerId() + "|"
                        + c.getName() + "|"
                        + c.getContactNumber()
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        File file = new File(CUSTOMER_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length >= 3) {

                    Customer customer = new Customer(
                            data[0],
                            data[1],
                            data[2]
                    );

                    customers.add(customer);
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
    }

    // SAVE SALES
    private void saveSales() {

        try (PrintWriter writer =
                new PrintWriter(new FileWriter(SALES_FILE))) {

            for (Sale s : sales) {

                writer.println(
                        s.getPurchaseId() + "|"
                        + s.getProductId() + "|"
                        + s.getProductName() + "|"
                        + s.getQuantity() + "|"
                        + s.getPricePerKilo() + "|"
                        + s.getTotal() + "|"
                        + s.getCashReceived() + "|"
                        + s.getChange() + "|"
                        + s.getCustomerName() + "|"
                        + s.getDate()
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving sales: " + e.getMessage());
        }
    }

    // LOAD SALES
    private void loadSales() {

        File file = new File(SALES_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length >= 10) {

                    Sale sale = new Sale(
                            data[0],
                            data[1],
                            data[2],
                            Double.parseDouble(data[3]),
                            Double.parseDouble(data[4]),
                            Double.parseDouble(data[5]),
                            Double.parseDouble(data[6]),
                            Double.parseDouble(data[7]),
                            data[8],
                            data[9]
                    );

                    sales.add(sale);
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading sales: " + e.getMessage());
        }
    }

    // SAVE STOCK RECORDS
    private void saveStockRecords() {

        try (PrintWriter writer =
                new PrintWriter(new FileWriter(STOCK_FILE))) {

            for (String record : stockRecords) {
                writer.println(record);
            }

        } catch (IOException e) {
            System.out.println("Error saving stock records: " + e.getMessage());
        }
    }

    // LOAD STOCK RECORDS
    private void loadStockRecords() {

        File file = new File(STOCK_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                stockRecords.add(line);
            }

        } catch (IOException e) {
            System.out.println("Error loading stock records: " + e.getMessage());
        }
    }
}
