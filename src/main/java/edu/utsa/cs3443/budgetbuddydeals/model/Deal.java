package edu.utsa.cs3443.budgetbuddydeals.model;

public class Deal {
    private String brandName;
    private String title;
    private String description;
    private String category;
    private String discount;
    private String url;

    // Constructor
    public Deal(String brandName, String title,
                String description, String category,
                String discount, String url) {
        this.brandName = brandName;
        this.title = title;
        this.description = description;
        this.category = category;
        this.discount = discount;
        this.url = url;
    }

    // Getters
    public String getBrandName() {
        return brandName;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getDiscount() {
        return discount;
    }

    public String getUrl() {
        return url;
    }
}
