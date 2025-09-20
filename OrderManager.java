import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrderManager {
    private final List<Order> orders = new ArrayList<>();

    public void addOrder(Order order) {
        orders.add(order);
    }

    public List<Order> all() {
        return new ArrayList<>(orders);
    }

    public List<Order> byUser(String username) {
        return orders.stream()
                .filter(o -> o.getUsername().equals(username))
                .collect(Collectors.toList());
    }

    /** Update delivery status by user + index */
    public boolean updateStatus(String username, int index, Order.Status newStatus) {
        List<Order> userOrders = byUser(username);
        if (index >= 0 && index < userOrders.size()) {
            userOrders.get(index).setStatus(newStatus);
            return true;
        }
        return false;
    }
}
