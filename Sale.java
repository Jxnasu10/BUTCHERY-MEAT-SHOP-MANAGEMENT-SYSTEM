import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Sale {

    private String purchaseId;
    private String productId;
    private String productName;
    private double quantity;
    private double pricePerKilo;
    private double total;
    private double cashReceived;
    private double change;
    private String customerName;
    private String date;

    public Sale(String purchaseId, String productId, String productName,
                double quantity, double pricePerKilo,
                double cashReceived, String customerName) {

        this.purchaseId = purchaseId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.pricePerKilo = pricePerKilo;
        this.total = quantity * pricePerKilo;
        this.cashReceived = cashReceived;
        this.change = cashReceived - total;
        this.customerName = customerName;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        this.date = LocalDateTime.now().format(formatter);
    }

    // Constructor used when loading saved sales
    public Sale(String purchaseId, String productId, String productName,
                double quantity, double pricePerKilo,
                double total, double cashReceived,
                double change, String customerName, String date) {

        this.purchaseId = purchaseId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.pricePerKilo = pricePerKilo;
        this.total = total;
        this.cashReceived = cashReceived;
        this.change = change;
        this.customerName = customerName;
        this.date = date;
    }

    public String getPurchaseId() {
        return purchaseId;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getQuantity() {
        return quantity;
    }

    public double getPricePerKilo() {
        return pricePerKilo;
    }

    public double getTotal() {
        return total;
    }

    public double getCashReceived() {
        return cashReceived;
    }

    public double getChange() {
        return change;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getDate() {
        return date;
    }
}
