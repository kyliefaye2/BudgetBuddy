package edu.utsa.cs3443.budgetbuddydeals.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Shared navigation used by every BudgetBuddy page.
 * Pages that are not built yet still appear, but only wired pages navigate.
 */
public class Sidebar extends VBox {
    private Consumer<String> navigationHandler;

    public Sidebar(String activePage) {
        setSpacing(15);
        getStyleClass().add("sidebar");
        setPrefWidth(230);
        setPadding(new Insets(25, 15, 25, 15));

        Label logo = new Label("BudgetBuddy");
        logo.getStyleClass().add("logo");
        getChildren().add(logo);

        String[] pages = {
                "Dashboard",
                "Deals",
                "My Subscriptions",
                "Add Subscription",
                "Savings History"
        };

        for (String page : pages) {
            Button button = new Button(page);
            button.setMaxWidth(Double.MAX_VALUE);
            button.getStyleClass().add("nav-button");

            if (page.equals(activePage)) {
                button.getStyleClass().add("active-nav");
            }

            button.setOnAction(event -> {
                if (navigationHandler != null) {
                    navigationHandler.accept(page);
                }
            });

            getChildren().add(button);
        }
    }

    public void setOnNavigate(Consumer<String> navigationHandler) {
        this.navigationHandler = navigationHandler;
    }
}
