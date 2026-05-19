package model;

public class MenuItem {
    private String id;
    private String name;
    private String category;
    private String description;
    private double price;
    private boolean isAvailable;
    private String imageUrl;

    public MenuItem() {
    }

    public MenuItem(String name, String category, String description, double price, boolean isAvailable) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.isAvailable = isAvailable;
    }

    public MenuItem(String name, String category, String description, double price, boolean isAvailable, String imageUrl) {
        this(name, category, description, price, isAvailable);
        this.imageUrl = imageUrl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
