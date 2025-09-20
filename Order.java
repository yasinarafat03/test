// import java.time.LocalDateTime;

// public class Order {
//     public enum Status { PLACED, DISPATCHED, IN_TRANSIT, DELIVERED }

//     private String username;
//     private String productName;
//     private int quantity;
//     private double totalPrice;
//     private Status status;
//     private LocalDateTime dateTimePlaced;

//     // 🔹 new field: product image 
//     private String imagePath;

//     // Constructor with imagePath
//     public Order(String username, String productName, int quantity, double totalPrice, String imagePath) {
//         this.username = username;
//         this.productName = productName;
//         this.quantity = quantity;
//         this.totalPrice = totalPrice;
//         this.imagePath = imagePath;
//         this.status = Status.PLACED;  // default when created
//         this.dateTimePlaced = LocalDateTime.now();
//     }

//     public String getUsername() { return username; }
//     public String getProductName() { return productName; }
//     public int getQuantity() { return quantity; }
//     public double getTotalPrice() { return totalPrice; }
//     public Status getStatus() { return status; }
//     public LocalDateTime getDateTimePlaced() { return dateTimePlaced; }
//     public String getImagePath() { return imagePath; }

//     public void setStatus(Status status) { this.status = status; }
//     public void setImagePath(String path) { this.imagePath = path; }

//     @Override
//     public String toString() {
//         return productName + " x" + quantity + " — ৳" + totalPrice + " [" + status + "]";
//     }
// }


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Order {
    public enum Status { PLACED, DISPATCHED, IN_TRANSIT, DELIVERED }

    private String username;
    private String productName;
    private int quantity;
    private double totalPrice;
    private String imagePath;
    private Status status;
    private LocalDateTime dateTimePlaced;

    public Order(String username, String productName, int quantity, double totalPrice, String imagePath) {
        this.username = username;
        this.productName = productName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.imagePath = imagePath;
        this.status = Status.PLACED;
        this.dateTimePlaced = LocalDateTime.now();
    }

    public String getUsername() { return username; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public String getImagePath() { return imagePath; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getDateTimePlaced() { return dateTimePlaced; }
}

