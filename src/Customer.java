import java.util.ArrayList;
import java.util.List;

public class Customer {
    private String name;
    private String phone;
    private int points;
    private List<Order> pastOrders;

    public Customer(String name, String phone) {
        this.name = name;
        this.phone = phone;
        this.points = 0;
        this.pastOrders = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public int getPoints() {
        return points;
    }

    public List<Order> getPastOrders() {
        return pastOrders;
    }

    public void addOrder(Order order) {
        pastOrders.add(order);
        this.points += (int) (order.getTotal() / 10);
    }
}
