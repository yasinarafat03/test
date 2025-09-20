import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDatabase {
    private final List<Product> products = new ArrayList<>();

    public ProductDatabase() {
        // 🎁 Full catalog with images for all products
        add(new Product("Teddy Bear",    500.0,  "Unisex",  20, "src/teddy.jpg"));
        add(new Product("Football",      300.0,  "Boy",     18, "src/football.jpg"));
        add(new Product("Hair Clip",     120.0,  "Girl",    40, "src/hairclip.jpg"));
        add(new Product("Sunglasses",   2000.0,  "Unisex",  12, "src/sunglasses.jpg"));
        add(new Product("Doll",   1500.0,  "Girl",     5, "src/doll.jpg"));
        add(new Product("Toy Car",       250.0,  "Boy",     30, "src/toycar.jpg"));
        add(new Product("Backpack",      800.0,  "Unisex",  15, "src/backpack.jpg"));
        add(new Product("Bracelet",  1200.0,  "Unisex",  10, "src/Bracelet.jpg"));
        add(new Product("Necklace",      950.0,  "Girl",    14, "src/necklace.jpg"));
        add(new Product("Drone",        5500.0,  "Boy",      4, "src/drone.jpg"));
        add(new Product("Perfume",      1800.0,  "Unisex",  20, "src/perfume.jpg"));
        add(new Product("Shoes",        2200.0,  "Unisex",  25, "src/shoes.jpg"));
        add(new Product("Hat",           400.0,  "Unisex",  35, "src/hat.jpg"));
        add(new Product("Book Set",      650.0,  "Unisex",  22, "src/bookset.jpg"));
        add(new Product("Headphones",   1500.0,  "Unisex",  16, "src/headphones.jpg"));

        // ⌚ Premium/demo products
        add(new Product("Rolex Submariner Watch", 75000, "Men",   1, "src/rolex.jpg"));
        add(new Product("Casio Digital Watch",    3500,  "Unisex", 20, "src/casio.jpg"));
        add(new Product("Titan",     5500,  "Women",  12, "src/titan.jpg"));
        add(new Product("Smart Fitness Band",     2200,  "Unisex", 15, "src/fitnessband.jpg"));
        add(new Product("Luxury Gift Box",       12000,  "Unisex",  8, "src/giftbox.jpg"));
    }

    /** Add product or merge stock if same name exists */
    public synchronized void add(Product p) {
        Optional<Product> existing = findByName(p.getName());
        if (existing.isPresent()) {
            Product cur = existing.get();
            cur.setPrice(p.getPrice());
            cur.setGender(p.getGender());
            cur.setStock(cur.getStock() + p.getStock());
            if (p.getImagePath() != null) cur.setImagePath(p.getImagePath());
        } else {
            products.add(p);
        }
    }

    public synchronized boolean deleteByName(String name) {
        return products.removeIf(pr -> pr.getName().equalsIgnoreCase(name));
    }

    public synchronized Optional<Product> findByName(String name) {
        return products.stream()
                .filter(pr -> pr.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public synchronized List<Product> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        if (kw.isBlank()) return all();
        List<Product> out = new ArrayList<>();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(kw)) out.add(p);
        }
        return out;
    }

    public synchronized List<Product> all() {
        return new ArrayList<>(products);
    }

    public synchronized boolean setStock(String name, int newStock) {
        Optional<Product> p = findByName(name);
        if (p.isEmpty()) return false;
        p.get().setStock(newStock);
        return true;
    }
}
