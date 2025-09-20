public class Product {
    private String name;
    private double price;
    private String gender; // "Girl", "Boy", "Unisex"
    private int stock;
    private String imagePath; // NEW for product images

    // Full constructor with image
    public Product(String name, double price, String gender, int stock, String imagePath) {
        this.name = name;
        this.price = price;
        this.gender = gender;
        this.stock = stock;
        this.imagePath = imagePath;
    }

    // Convenience constructor (no image)
    public Product(String name, double price, String gender, int stock) {
        this(name, price, gender, stock, null);
    }

    // --- Getters
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getGender() { return gender; }
    public int getStock() { return stock; }
    public String getImagePath() {
        if (imagePath == null) return null;
            return new java.io.File(imagePath).getName();
    }


    // --- Setters
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setGender(String gender) { this.gender = gender; }
    public void setStock(int stock) { this.stock = stock; }
    public void setImagePath(String path) { this.imagePath = path; }

    @Override
    public String toString() {
        return name + " — " + price + "৳ (" + gender + ", stock " + stock + ")";
    }

    // equality by product name
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product p = (Product) o;
        return name != null && name.equalsIgnoreCase(p.name);
    }

    @Override
    public int hashCode() {
        return name == null ? 0 : name.toLowerCase().hashCode();
    }
}
