public class Dish {
    private String code;
    private String name;
    private double price;
    private String category;

    public Dish(String code, String name, double price, String category) {
        this.code = code.toUpperCase();
        this.name = name;
        setPrice(price);
        this.category = category;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public boolean setPrice(double price) {
        if (price <= 0) {
            return false;
        }
        this.price = price;
        return true;
    }

    public String getCategory() {
        return category;
    }
}
