import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;




public class MeatShopManager {

private ArrayList<Product> products = new ArrayList<>();
private ArrayList<Customer> customers = new ArrayList<>();
private ArrayList<Sale> sales = new ArrayList<>();
private ArrayList<SaleItem> saleItems = new ArrayList<>();
private ArrayList<String> stockHistory = new ArrayList<>();

private final String PRODUCT_FILE = "products.txt";
private final String CUSTOMER_FILE = "customers.txt";
private final String SALES_FILE = "sales.txt";
private final String DETAILS_FILE = "sale_details.txt";
private final String STOCK_FILE = "stock_history.txt";

public MeatShopManager() {
    loadAll();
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

public ArrayList<SaleItem> getSaleItems() {
    return saleItems;
}

public ArrayList<String> getStockHistory() {
    return stockHistory;
}

public Product findProduct(String id) {

    for (Product p : products) {
        if (p.getProductId().equalsIgnoreCase(id))
            return p;
    }

    return null;
}

public Customer findCustomer(String id) {

    for (Customer c : customers) {
        if (c.getCustomerId().equalsIgnoreCase(id))
            return c;
    }

    return null;
}

// ADD PRODUCT

public boolean addProduct(String id, String name,
        String category, double price, double stock) {

    if (id.trim().isEmpty() || name.trim().isEmpty()
            || findProduct(id) != null || price <= 0 || stock < 0)
        return false;

    Product p;

    if (category.equals("Meat"))
        p = new Meat(id, name, price, stock);

    else if (category.equals("Fish"))
        p = new Fish(id, name, price, stock);

    else
        p = new Seafood(id, name, price, stock);

    products.add(p);

    stockHistory.add(LocalDate.now() + " | " + id
            + " | INITIAL STOCK | " + stock + " KG");

    saveAll();

    return true;
}

// UPDATE PRODUCT

public boolean updateProduct(String id, String name, double price) {

    Product p = findProduct(id);

    if (p == null || name.trim().isEmpty() || price <= 0)
        return false;

    p.setProductName(name);
    p.setPrice(price);

    saveAll();

    return true;
}

// DELETE PRODUCT

public boolean deleteProduct(String id) {

    Product p = findProduct(id);

    if (p == null)
        return false;

    for (SaleItem item : saleItems) {
        if (item.getProductId().equals(id))
            return false;
    }

    products.remove(p);

    saveAll();

    return true;
}

// RESTOCK

public boolean restock(String id, double quantity) {

    Product p = findProduct(id);

    if (p == null || quantity <= 0)
        return false;

    p.setStock(p.getStock() + quantity);

    stockHistory.add(LocalDate.now() + " | " + id
            + " | RESTOCK | " + quantity + " KG");

    saveAll();

    return true;
}

// ADD CUSTOMER

public boolean addCustomer(String id, String name, String contact) {

    if (id.trim().isEmpty() || name.trim().isEmpty()
            || contact.trim().isEmpty() || findCustomer(id) != null)
        return false;

    customers.add(new Customer(id, name, contact));

    saveAll();

    return true;
}

// UPDATE CUSTOMER

public boolean updateCustomer(String id, String name, String contact) {

    Customer c = findCustomer(id);

    if (c == null || name.trim().isEmpty()
            || contact.trim().isEmpty())
        return false;

    c.setName(name);
    c.setContactNumber(contact);

    saveAll();

    return true;
}

// DELETE CUSTOMER

public boolean deleteCustomer(String id) {

    Customer c = findCustomer(id);

    if (c == null)
        return false;

    for (Sale s : sales) {
        if (s.getCustomerId().equals(id))
            return false;
    }

    customers.remove(c);

    saveAll();

    return true;
}

// NEW PURCHASE

public String createPurchase(String customerId, String productId,
        double quantity, double cash) {

    Customer customer = findCustomer(customerId);
    Product product = findProduct(productId);

    if (customer == null || product == null
            || quantity <= 0 || quantity > product.getStock()) {

        return "Invalid customer, product, or quantity.";
    }

    double total = product.getPrice() * quantity;

    if (cash < total) {
        return "Cash received is less than the total amount.";
    }

    String transactionId = "T"
            + String.format("%03d", sales.size() + 1);

    Sale sale = new Sale(
            transactionId,
            customerId,
            customer.getName(),
            LocalDate.now().toString(),
            total,
            cash
    );

    SaleItem item = new SaleItem(
            transactionId,
            productId,
            product.getProductName(),
            quantity,
            product.getPrice()
    );

    product.setStock(product.getStock() - quantity);

    sales.add(sale);
    saleItems.add(item);

    stockHistory.add(LocalDate.now() + " | " + productId
            + " | SALE | " + quantity + " KG");

    saveAll();

    return "Purchase successful!\n\n"
            + "Transaction: " + transactionId
            + "\nCustomer: " + customer.getName()
            + "\nProduct: " + product.getProductName()
            + "\nQuantity: " + quantity + " KG"
            + String.format(
                    "\nTotal: ₱%.2f\nCash: ₱%.2f\nChange: ₱%.2f",
                    total, cash, cash - total);
}

// DAILY SALES REPORT

public String getDailyReport() {

    String today = LocalDate.now().toString();

    int count = 0;
    double total = 0;

    for (Sale s : sales) {

        if (s.getDate().equals(today)) {

            count++;
            total += s.getTotal();
        }
    }

    return "DAILY SALES REPORT\n"
            + "Date: " + today
            + "\nTransactions: " + count
            + String.format("\nTotal Sales: ₱%.2f", total);
}

// SAVE FILES

public void saveAll() {

    ArrayList<String> records = new ArrayList<>();

    for (Product p : products) {

        records.add(p.getProductId() + "|"
                + p.getProductName() + "|"
                + p.getCategory() + "|"
                + p.getPrice() + "|"
                + p.getStock());
    }

    saveFile(PRODUCT_FILE, records);

    records.clear();

    for (Customer c : customers) {

        records.add(c.getCustomerId() + "|"
                + c.getName() + "|"
                + c.getContactNumber());
    }

    saveFile(CUSTOMER_FILE, records);

    records.clear();

    for (Sale s : sales) {

        records.add(s.getTransactionId() + "|"
                + s.getCustomerId() + "|"
                + s.getCustomerName() + "|"
                + s.getDate() + "|"
                + s.getTotal() + "|"
                + s.getCashReceived());
    }

    saveFile(SALES_FILE, records);

    records.clear();

    for (SaleItem i : saleItems) {

        records.add(i.getTransactionId() + "|"
                + i.getProductId() + "|"
                + i.getProductName() + "|"
                + i.getQuantity() + "|"
                + i.getPrice());
    }

    saveFile(DETAILS_FILE, records);

    saveFile(STOCK_FILE, stockHistory);
}

private void saveFile(String file, ArrayList<String> records) {

    try (PrintWriter writer =
            new PrintWriter(new FileWriter(file))) {

        for (String record : records) {
            writer.println(record);
        }

    } catch (IOException e) {
        System.out.println("Could not save " + file);
    }
}

private ArrayList<String> readFile(String file) {

    ArrayList<String> records = new ArrayList<>();

    try (BufferedReader reader =
            new BufferedReader(new FileReader(file))) {

        String line;

        while ((line = reader.readLine()) != null) {
            records.add(line);
        }

    } catch (IOException e) {
        // File is created when data is first saved.
    }

    return records;
}

// LOAD SAVED DATA

private void loadAll() {

    for (String line : readFile(PRODUCT_FILE)) {

        try {

            String[] d = line.split("\\|", -1);

            if (d.length != 5)
                continue;

            double price = Double.parseDouble(d[3]);
            double stock = Double.parseDouble(d[4]);

            Product p = d[2].equals("Meat")
                    ? new Meat(d[0], d[1], price, stock)
                    : d[2].equals("Fish")
                    ? new Fish(d[0], d[1], price, stock)
                    : new Seafood(d[0], d[1], price, stock);

            products.add(p);

        } catch (Exception e) {
            System.out.println("Skipped invalid product record.");
        }
    }

    for (String line : readFile(CUSTOMER_FILE)) {

        String[] d = line.split("\\|", -1);

        if (d.length == 3) {
            customers.add(new Customer(d[0], d[1], d[2]));
        }
    }

    for (String line : readFile(SALES_FILE)) {

        try {

            String[] d = line.split("\\|", -1);

            if (d.length == 6) {

                sales.add(new Sale(
                        d[0], d[1], d[2], d[3],
                        Double.parseDouble(d[4]),
                        Double.parseDouble(d[5])
                ));
            }

        } catch (Exception e) {
            System.out.println("Skipped invalid sale record.");
        }
    }

    for (String line : readFile(DETAILS_FILE)) {

        try {

            String[] d = line.split("\\|", -1);

            if (d.length == 5) {

                saleItems.add(new SaleItem(
                        d[0], d[1], d[2],
                        Double.parseDouble(d[3]),
                        Double.parseDouble(d[4])
                ));
            }

        } catch (Exception e) {
            System.out.println("Skipped invalid sale item.");
        }
    }

    stockHistory.addAll(readFile(STOCK_FILE));
}
}
