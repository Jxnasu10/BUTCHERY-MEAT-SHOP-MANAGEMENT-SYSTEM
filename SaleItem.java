public class SaleItem {

    private String purchaseId;
    private String productId;
    private String productName;
    private double quantity;
    private double pricePerKilo;
    private double subtotal;

    public SaleItem(String purchaseId, String productId,
                    String productName, double quantity,
                    double pricePerKilo) {

        this.purchaseId = purchaseId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.pricePerKilo = pricePerKilo;
        this.subtotal = quantity * pricePerKilo;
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

    public double getSubtotal() {
        return subtotal;
    }
}
