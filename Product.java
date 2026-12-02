public abstract class Product {

    private String productId;
    private String productName;
    private double price;
    private double stock;

    public Product(String productId, String productName, double price, double stock) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.stock = stock;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public double getStock() {
        return stock;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setStock(double stock) {
        this.stock = stock;
    }

    public abstract String getCategory();

    @Override
    public String toString() {
        return productId + " - " + productName;
    }
}
