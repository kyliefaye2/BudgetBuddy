package edu.utsa.cs3443.budgetbuddydeals.view;

import edu.utsa.cs3443.budgetbuddydeals.model.Deal;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class DealCard extends HBox {
    private Button viewDealButton;

    public DealCard(Deal deal) {
        setSpacing(15);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("deal-card");

        // Category icon
        Label icon = new Label(getCategoryIcon(deal.getCategory()));
        icon.getStyleClass().add("deal-icon");

        // Deal information
        Label brand = new Label(deal.getBrandName());
        brand.getStyleClass().add("deal-brand");

        Label title = new Label(deal.getTitle());
        title.getStyleClass().add("deal-title");

        Label description = new Label(deal.getDescription());
        description.getStyleClass().add("deal-description");
        description.setWrapText(true);

        VBox information = new VBox(5, brand, title, description);
        HBox.setHgrow(information, Priority.ALWAYS);

        // Category label
        Label category = new Label(deal.getCategory());
        category.getStyleClass().add("category-label");
        category.getStyleClass().add(
                "category-" + deal.getCategory().toLowerCase()
        );

        // Discount label
        Label discount = new Label(deal.getDiscount());
        discount.getStyleClass().add("discount-label");
        discount.setMaxWidth(Double.MAX_VALUE);

        // View Deal button
        viewDealButton = new Button("View Deal →");
        viewDealButton.getStyleClass().add("view-deal-button");
        viewDealButton.setMaxWidth(Double.MAX_VALUE);

        VBox actions = new VBox(8, discount, viewDealButton);
        actions.setAlignment(Pos.CENTER);
        actions.setMinWidth(120);

        getChildren().addAll(
                icon, information, category, actions
        );
    }

    // Returns an icon based on the deal category
    private String getCategoryIcon(String category) {
        switch (category.toLowerCase()) {
            case "education":
                return "🎓";
            case "food":
                return "🍴";
            case "tech":
                return "💻";
            case "clothing":
                return "🛍";
            case "travel":
                return "✈";
            case "entertainment":
                return "🎬";
            case "wellness":
                return "♥";
            default:
                return "%";
        }
    }

    public Button getViewDealButton() {
        return viewDealButton;
    }
}
