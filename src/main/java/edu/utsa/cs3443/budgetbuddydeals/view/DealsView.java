package edu.utsa.cs3443.budgetbuddydeals.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DealsView extends BorderPane {
    private TextField searchField;
    private ToggleGroup categoryGroup;
    private VBox dealsContainer;
    private Runnable onDashboardSelected;

    public DealsView() {
        getStyleClass().add("deals-page");

        setLeft(createSidebar());
        setCenter(createMainContent());

    }

    // Creates the navigation sidebar
    private VBox createSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(230);
        sidebar.setPadding(new Insets(25, 15, 25, 15));

        Label logo = new Label("BudgetBuddy");
        logo.getStyleClass().add("logo");

        sidebar.getChildren().add(logo);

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

            if (page.equals("Deals")) {
                button.getStyleClass().add("active-nav");
            }
            if (page.equals("Dashboard")) {
                button.setOnAction(event -> {
                    if (onDashboardSelected != null) {
                        onDashboardSelected.run();
                    }
                });
            }

            sidebar.getChildren().add(button);
        }

        return sidebar;
    }

    // Creates the main Deals page
    private VBox createMainContent() {
        VBox content = new VBox(18);
        content.setPadding(new Insets(25));
        content.getStyleClass().add("main-content");

        Label heading = new Label("Discover Deals");
        heading.getStyleClass().add("page-heading");

        Label subtitle = new Label(
                "Find student discounts from your favorite brands"
        );
        subtitle.getStyleClass().add("subtitle");

        VBox headingBox = new VBox(5, heading, subtitle);

        Label greeting = new Label("Hi, Abeebat");
        greeting.getStyleClass().add("greeting");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(headingBox, spacer, greeting);
        header.setAlignment(Pos.CENTER_LEFT);

        // Search bar
        searchField = new TextField();
        searchField.setPromptText(
                "Search for brands, categories, or keywords..."
        );
        searchField.getStyleClass().add("search-field");

        // Category filters
        FlowPane categories = createCategoryFilters();

        Label featured = new Label("Featured Deals");
        featured.getStyleClass().add("section-heading");

        // Container for dynamically generated deal cards
        dealsContainer = new VBox(8);

        ScrollPane scrollPane = new ScrollPane(dealsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("deals-scroll");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        content.getChildren().addAll(
                header,
                searchField,
                categories,
                featured,
                scrollPane
        );

        return content;
    }

    // Creates the category filter buttons
    private FlowPane createCategoryFilters() {
        FlowPane filters = new FlowPane(10, 8);

        categoryGroup = new ToggleGroup();

        String[] categories = {
                "All", "Tech", "Food", "Clothing",
                "Travel", "Entertainment", "Wellness"
        };

        for (String category : categories) {
            ToggleButton button = new ToggleButton(category);
            button.setToggleGroup(categoryGroup);
            button.setUserData(category);
            button.getStyleClass().add("category-button");

            if (category.equals("All")) {
                button.setSelected(true);
            }

            filters.getChildren().add(button);
        }

        return filters;
    }

    // Getters used by the controller
    public TextField getSearchField() {
        return searchField;
    }

    public ToggleGroup getCategoryGroup() {
        return categoryGroup;
    }

    public VBox getDealsContainer() {
        return dealsContainer;
    }

    public void setOnDashboardSelected(Runnable action) {
        this.onDashboardSelected = action;
    }
}
