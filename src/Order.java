import java.util.ArrayList;
import java.util.List;

public class Order {
    private static int nextId = 1001;
    private int id;
    private int tableNumber;
    private List<Dish> items;

    public Order(int tableNumber) {
        this.id = nextId++;
        this.tableNumber = tableNumber;
        this.items = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public List<Dish> getItems() {
        return items;
    }

    public void addDish(Dish dish) {
        items.add(dish);
    }

    public boolean removeDish(Dish dish) {
        return items.remove(dish);
    }

    public double getTotal() {
        double total = 0;
        for (Dish d : items) {
            total += d.getPrice();
        }
        return total;
    }
}
