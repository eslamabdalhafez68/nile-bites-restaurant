import java.util.*;

public class Main {

    private static Map<String, Dish> menu = new LinkedHashMap<>();
    private static Map<Integer, Order> activeTables = new HashMap<>();
    private static Map<String, Customer> customers = new HashMap<>();
    private static List<Order> paidOrders = new ArrayList<>();

    private static LinkedHashSet<Dish> recentDishes = new LinkedHashSet<>();
    private static Map<Dish, Integer> liveDishCounts = new HashMap<>();

    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadStartingMenu();

        while (true) {
            printMainMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1: addDish(); break;
                case 2: showMenu(); break;
                case 3: updatePrice(); break;
                case 4: removeDish(); break;
                case 5: openTable(); break;
                case 6: addDishToTable(); break;
                case 7: removeDishFromTable(); break;
                case 8: viewTable(); break;
                case 9: closeAndPay(); break;
                case 10: registerCustomer(); break;
                case 11: customerLookup(); break;
                case 12: bestSellers(); break;
                case 13: menuByCategory(); break;
                case 14: todaysOrders(); break;
                case 15: showRecentlyOrdered(); break;
                case 16: budgetSearch(); break;
                case 17: showLiveTop3(); break;
                case 0:
                    System.out.println("Goodbye! Thank you for using Nile Bites system.");
                    return;
                default:
                    System.out.println("Error: invalid option.");
            }
            System.out.println();
        }
    }

    private static void loadStartingMenu() {
        addDishInternal("K01", "Koshary (Large)", 75, "Main");
        addDishInternal("H01", "Hawawshi", 90, "Main");
        addDishInternal("F01", "Fatta with Meat", 140, "Main");
        addDishInternal("M01", "Molokhia with Rice", 110, "Main");
        addDishInternal("D01", "Roz bel Laban", 45, "Dessert");
        addDishInternal("D02", "Om Ali", 60, "Dessert");
        addDishInternal("B01", "Sugarcane Juice", 30, "Drinks");
        addDishInternal("B02", "Mint Tea", 15, "Drinks");
    }

    private static void addDishInternal(String code, String name, double price, String category) {
        String upperCode = code.toUpperCase();
        menu.put(upperCode, new Dish(upperCode, name, price, category));
    }

    private static void printMainMenu() {
        System.out.println("=== Nile Bites Restaurant ===");
        System.out.println("1. Add dish | 2. Show menu | 3. Update price | 4. Remove dish");
        System.out.println("5. Open table | 6. Add dish to table | 7. Remove dish from table | 8. View table | 9. Close & pay");
        System.out.println("10. Register customer | 11. Customer lookup | 12. Best sellers | 13. Menu by category | 14. Today's orders");
        System.out.println("15. [Bonus] Recently ordered | 16. [Bonus] Budget search | 17. [Bonus] Live Top 3");
        System.out.println("0. Exit");
    }

    private static void addDish() {
        System.out.print("Dish code: ");
        String code = scanner.nextLine().trim().toUpperCase();

        if (menu.containsKey(code)) {
            System.out.println("Error: dish " + code + " already exists.");
            return;
        }

        System.out.print("Dish name: ");
        String name = scanner.nextLine().trim();

        double price = readDouble("Price (EGP): ");
        if (price <= 0) {
            System.out.println("Error: price must be greater than 0.");
            return;
        }

        System.out.print("Category: ");
        String category = scanner.nextLine().trim();

        addDishInternal(code, name, price, category);
        System.out.println("Added " + name + " (" + code + ").");
    }

    private static void showMenu() {
        if (menu.isEmpty()) {
            System.out.println("Menu is empty.");
            return;
        }
        for (Dish d : menu.values()) {
            System.out.printf("%s - %s (%.0f EGP) [%s]\n", d.getCode(), d.getName(), d.getPrice(), d.getCategory());
        }
    }

    private static void updatePrice() {
        System.out.print("Dish code: ");
        String code = scanner.nextLine().trim().toUpperCase();

        Dish dish = menu.get(code);
        if (dish == null) {
            System.out.println("Error: dish not found.");
            return;
        }

        double newPrice = readDouble("New price: ");
        if (!dish.setPrice(newPrice)) {
            System.out.println("Error: price must be greater than 0.");
        } else {
            System.out.println("Price updated for " + dish.getName() + ".");
        }
    }

    private static void removeDish() {
        System.out.print("Dish code: ");
        String code = scanner.nextLine().trim().toUpperCase();

        if (menu.remove(code) == null) {
            System.out.println("Error: dish not found.");
        } else {
            System.out.println("Dish " + code + " removed.");
        }
    }

    private static void openTable() {
        int tableNum = readInt("Table number: ");
        if (tableNum < 1 || tableNum > 20) {
            System.out.println("Error: table must be from 1 to 20.");
            return;
        }
        if (activeTables.containsKey(tableNum)) {
            System.out.println("Error: table " + tableNum + " already has an open order.");
            return;
        }

        Order newOrder = new Order(tableNum);
        activeTables.put(tableNum, newOrder);
        System.out.println("Order #" + newOrder.getId() + " opened for table " + tableNum + ".");
    }

    private static void addDishToTable() {
        int tableNum = readInt("Table number: ");
        Order order = getValidOpenOrder(tableNum);
        if (order == null) return;

        while (true) {
            System.out.print("Dish code (0 to finish): ");
            String code = scanner.nextLine().trim().toUpperCase();
            if (code.equals("0")) break;

            Dish dish = menu.get(code);
            if (dish == null) {
                System.out.println("Error: dish not found.");
                continue;
            }

            order.addDish(dish);
            updateBonusTrackersOnAdd(dish);
            System.out.println("Added " + dish.getName() + ".");
        }
    }

    private static void removeDishFromTable() {
        int tableNum = readInt("Table number: ");
        Order order = getValidOpenOrder(tableNum);
        if (order == null) return;

        System.out.print("Dish code: ");
        String code = scanner.nextLine().trim().toUpperCase();
        Dish dish = menu.get(code);

        if (dish == null || !order.removeDish(dish)) {
            System.out.println("Error: dish not in this order.");
            return;
        }

        updateBonusTrackersOnRemove(dish);
        System.out.printf("Removed one %s.\nNew total: %.0f EGP\n", dish.getName(), order.getTotal());
    }

    private static void viewTable() {
        int tableNum = readInt("Table number: ");
        Order order = getValidOpenOrder(tableNum);
        if (order == null) return;

        System.out.println("Order #" + order.getId() + ", table " + tableNum);
        List<Dish> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            Dish d = items.get(i);
            System.out.printf("%d. %-20s %.0f EGP\n", (i + 1), d.getName(), d.getPrice());
        }
        System.out.printf("Total: %.0f EGP\n", order.getTotal());
    }

    private static void closeAndPay() {
        int tableNum = readInt("Table number: ");
        Order order = getValidOpenOrder(tableNum);
        if (order == null) return;

        if (order.getItems().isEmpty()) {
            System.out.println("Error: cannot pay an empty order.");
            return;
        }

        System.out.print("Customer phone (or press Enter to skip): ");
        String phone = scanner.nextLine().trim();
        if (!phone.isEmpty()) {
            Customer c = customers.get(phone);
            if (c != null) {
                c.addOrder(order);
                System.out.println("Points added to " + c.getName() + ".");
            } else {
                System.out.println("Customer not found, proceeding without loyalty points.");
            }
        }

        double total = order.getTotal();
        paidOrders.add(order);
        activeTables.remove(tableNum);
        System.out.printf("Paid %.0f EGP. Table %d is now free.\n", total, tableNum);
    }

    private static Order getValidOpenOrder(int tableNum) {
        if (tableNum < 1 || tableNum > 20) {
            System.out.println("Error: table must be from 1 to 20.");
            return null;
        }
        Order order = activeTables.get(tableNum);
        if (order == null) {
            System.out.println("Error: table " + tableNum + " has no open order.");
            return null;
        }
        return order;
    }

    private static void registerCustomer() {
        System.out.print("Phone number: ");
        String phone = scanner.nextLine().trim();

        if (!phone.matches("^01\\d{9}$")) {
            System.out.println("Error: phone must be 11 digits starting with 01.");
            return;
        }
        if (customers.containsKey(phone)) {
            System.out.println("Error: phone already registered.");
            return;
        }

        System.out.print("Customer name: ");
        String name = scanner.nextLine().trim();

        customers.put(phone, new Customer(name, phone));
        System.out.println("Customer " + name + " registered.");
    }

    private static void customerLookup() {
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();

        Customer c = customers.get(phone);
        if (c == null) {
            System.out.println("Error: customer not found.");
            return;
        }

        System.out.println("Name: " + c.getName() + " | Points: " + c.getPoints());
        System.out.println("Past orders: " + c.getPastOrders().size());
        for (Order o : c.getPastOrders()) {
            System.out.printf("  Order #%d - %.0f EGP\n", o.getId(), o.getTotal());
        }
    }

    private static void bestSellers() {
        if (paidOrders.isEmpty()) {
            System.out.println("No paid orders yet.");
            return;
        }

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Order o : paidOrders) {
            for (Dish d : o.getItems()) {
                counts.put(d.getName(), counts.getOrDefault(d.getName(), 0) + 1);
            }
        }

        String topDish = "";
        int maxSold = 0;

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            System.out.printf("%-20s %d sold\n", entry.getKey(), entry.getValue());
            if (entry.getValue() > maxSold) {
                maxSold = entry.getValue();
                topDish = entry.getKey();
            }
        }
        System.out.println("Top dish: " + topDish);
    }

    private static void menuByCategory() {
        Map<String, List<Dish>> grouped = new TreeMap<>();

        for (Dish d : menu.values()) {
            grouped.putIfAbsent(d.getCategory(), new ArrayList<>());
            grouped.get(d.getCategory()).add(d);
        }

        for (Map.Entry<String, List<Dish>> entry : grouped.entrySet()) {
            System.out.println(entry.getKey());
            List<String> names = new ArrayList<>();
            for (Dish d : entry.getValue()) {
                names.add(d.getName());
            }
            System.out.println("  " + String.join(", ", names));
        }
    }

    private static void todaysOrders() {
        double totalRevenue = 0;
        for (Order o : paidOrders) {
            System.out.printf("#%d Table %-5d %.0f EGP\n", o.getId(), o.getTableNumber(), o.getTotal());
            totalRevenue += o.getTotal();
        }
        System.out.printf("Total revenue: %.0f EGP\n", totalRevenue);
    }

    private static void updateBonusTrackersOnAdd(Dish dish) {
        recentDishes.remove(dish);
        recentDishes.add(dish);
        if (recentDishes.size() > 5) {
            Dish oldest = recentDishes.iterator().next();
            recentDishes.remove(oldest);
        }

        liveDishCounts.put(dish, liveDishCounts.getOrDefault(dish, 0) + 1);
    }

    private static void updateBonusTrackersOnRemove(Dish dish) {
        int current = liveDishCounts.getOrDefault(dish, 0);
        if (current <= 1) {
            liveDishCounts.remove(dish);
        } else {
            liveDishCounts.put(dish, current - 1);
        }
    }

    private static void showRecentlyOrdered() {
        if (recentDishes.isEmpty()) {
            System.out.println("No dishes ordered yet.");
            return;
        }
        List<String> codes = new ArrayList<>();
        for (Dish d : recentDishes) {
            codes.add(d.getCode());
        }
        System.out.println("Recently ordered: " + String.join(", ", codes));
    }

    private static void budgetSearch() {
        TreeMap<Double, List<Dish>> priceMap = new TreeMap<>();
        for (Dish d : menu.values()) {
            priceMap.putIfAbsent(d.getPrice(), new ArrayList<>());
            priceMap.get(d.getPrice()).add(d);
        }

        System.out.println("1. Best dish for budget | 2. Price range");
        int sub = readInt("Choose: ");

        if (sub == 1) {
            double budget = readDouble("Enter budget: ");
            Map.Entry<Double, List<Dish>> entry = priceMap.floorEntry(budget);
            if (entry == null) {
                System.out.println("No dishes within this budget.");
            } else {
                for (Dish d : entry.getValue()) {
                    System.out.printf("%s (%.0f EGP)\n", d.getName(), d.getPrice());
                }
            }
        } else if (sub == 2) {
            double min = readDouble("Min price: ");
            double max = readDouble("Max price: ");
            NavigableMap<Double, List<Dish>> range = priceMap.subMap(min, true, max, true);
            for (List<Dish> list : range.values()) {
                for (Dish d : list) {
                    System.out.printf("%s (%.0f EGP)\n", d.getName(), d.getPrice());
                }
            }
        }
    }

    private static void showLiveTop3() {
        if (liveDishCounts.isEmpty()) {
            System.out.println("No active or completed orders yet.");
            return;
        }
        List<Map.Entry<Dish, Integer>> list = new ArrayList<>(liveDishCounts.entrySet());
        list.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        int limit = Math.min(3, list.size());
        for (int i = 0; i < limit; i++) {
            Map.Entry<Dish, Integer> entry = list.get(i);
            System.out.printf("%s (%d)\n", entry.getKey().getCode(), entry.getValue());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a valid number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a valid amount.");
            }
        }
    }
}
