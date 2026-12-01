
package edu.utsa.cs3443.budgetbuddydeals.view;

import edu.utsa.cs3443.budgetbuddydeals.model.Subscription;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Displays the BudgetBuddy Dashboard.
 * Shows savings summaries and subscriptions that are expiring soon.
 *
 * Kylie Wilson
 */
public class DashboardView extends BorderPane {

    private Label totalSavedValue;
    private Label activeDiscountsValue;
    private Label upcomingExpirationsValue;
    private VBox subscriptionList;

    // Stores navigation button actions.
    private Runnable onDealsSelected;
    private Runnable onAddEntrySelected;
    private Runnable onMySubscriptionsSelected;
    private Runnable onSavingsHistorySelected;

    /**
     * Creates the Dashboard page.
     */
    public DashboardView() {

        setStyle("-fx-background-color: white;");

        // Add the navigation sidebar.
        setLeft(createSidebar());

        // Main dashboard content.
        VBox mainContent = new VBox(25);
        mainContent.setPadding(new Insets(30, 32, 30, 32));

        // Dashboard heading and subtitle.
        VBox heading = new VBox(5);

        Label title = new Label("Dashboard");
        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "A more affordable student life is possible"
        );
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #888888;"
        );

        heading.getChildren().addAll(title, subtitle);

        // Greeting on the right side of the heading.
        Label greeting = new Label("Hi, Kylie");
        greeting.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #28763C;"
        );

        HBox greetingBox = new HBox(greeting);
        greetingBox.setAlignment(Pos.CENTER);

        HBox headerSpacer = new HBox();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(
                heading,
                headerSpacer,
                greetingBox
        );
        header.setAlignment(Pos.CENTER_LEFT);

        // Create the four summary cards.
        GridPane summaryCards = new GridPane();
        summaryCards.setHgap(70);
        summaryCards.setVgap(32);

        ColumnConstraints firstColumn = new ColumnConstraints();
        firstColumn.setPercentWidth(50);

        ColumnConstraints secondColumn = new ColumnConstraints();
        secondColumn.setPercentWidth(50);

        summaryCards.getColumnConstraints().addAll(
                firstColumn,
                secondColumn
        );

        // Total Saved card.
        summaryCards.add(
                createSummaryCard(
                        "Total Saved",
                        "$0.00",
                        "▤",
                        "#C9EED2",
                        "total"
                ),
                0, 0
        );

        // Active Discounts card.
        summaryCards.add(
                createSummaryCard(
                        "Active Discounts",
                        "0",
                        "◇",
                        "#EFCBEA",
                        "discounts"
                ),
                1, 0
        );

        // Upcoming Expirations card.
        summaryCards.add(
                createSummaryCard(
                        "Upcoming Expirations",
                        "0",
                        "◷",
                        "#C9DFEF",
                        "expirations"
                ),
                0, 1
        );

        // Add Entry card.
        summaryCards.add(
                createSummaryCard(
                        "Add Entry",
                        "Discount or Subscription",
                        "+",
                        "#F0EFCB",
                        "add"
                ),
                1, 1
        );

        // Expiring Soon section.
        VBox expiringSection = new VBox(15);

        HBox expiringHeading = new HBox();
        expiringHeading.setAlignment(Pos.CENTER_LEFT);

        Label expiringTitle = new Label("Expiring Soon");
        expiringTitle.setStyle(
                "-fx-font-size: 21px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #28763C;"
        );

        Button seeAllButton = new Button("See All →");
        seeAllButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #007BEB;" +
                        "-fx-font-size: 14px;"
        );

        // Open My Subscriptions when See All is clicked.
        seeAllButton.setOnAction(event -> {
            if (onMySubscriptionsSelected != null) {
                onMySubscriptionsSelected.run();
            } else {
                showComingSoon("My Subscriptions");
            }
        });

        HBox.setHgrow(expiringTitle, Priority.ALWAYS);

        expiringHeading.getChildren().addAll(
                expiringTitle,
                seeAllButton
        );

        // Holds the subscriptions that are expiring soon.
        subscriptionList = new VBox(8);

        expiringSection.getChildren().addAll(
                expiringHeading,
                subscriptionList
        );

        mainContent.getChildren().addAll(
                header,
                summaryCards,
                expiringSection
        );

        setCenter(mainContent);
    }

    /**
     * Creates the navigation sidebar.
     * Uses the same CSS classes and layout as DealsView.
     *
     * @return the sidebar containing navigation buttons
     */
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

            // Highlight Dashboard because it is the current page.
            if (page.equals("Dashboard")) {
                button.getStyleClass().add("active-nav");
            }

            // Open Discover Deals.
            if (page.equals("Deals")) {
                button.setOnAction(event -> {
                    if (onDealsSelected != null) {
                        onDealsSelected.run();
                    } else {
                        showComingSoon("Discover Deals");
                    }
                });
            }

            // Open My Subscriptions.
            if (page.equals("My Subscriptions")) {
                button.setOnAction(event -> {
                    if (onMySubscriptionsSelected != null) {
                        onMySubscriptionsSelected.run();
                    } else {
                        showComingSoon("My Subscriptions");
                    }
                });
            }

            // Open Add Subscription.
            if (page.equals("Add Subscription")) {
                button.setOnAction(event -> {
                    if (onAddEntrySelected != null) {
                        onAddEntrySelected.run();
                    } else {
                        showComingSoon("Add Subscription");
                    }
                });
            }

            // Open Savings History.
            if (page.equals("Savings History")) {
                button.setOnAction(event -> {
                    if (onSavingsHistorySelected != null) {
                        onSavingsHistorySelected.run();
                    } else {
                        showComingSoon("Savings History");
                    }
                });
            }

            sidebar.getChildren().add(button);
        }

        return sidebar;
    }

    /**
     * Creates one of the Dashboard summary cards.
     *
     * @param heading the card heading
     * @param value the value displayed on the card
     * @param icon the card icon
     * @param backgroundColor the card background color
     * @param cardType identifies which summary card is being created
     * @return the completed summary card
     */
    private VBox createSummaryCard(
            String heading,
            String value,
            String icon,
            String backgroundColor,
            String cardType
    ) {

        HBox cardContent = new HBox(20);
        cardContent.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox();
        card.setPadding(new Insets(15, 20, 15, 20));
        card.setMinHeight(82);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: " + backgroundColor + ";" +
                        "-fx-background-radius: 9;"
        );

        // Card icon.
        Label iconLabel = new Label(icon);
        iconLabel.setMinWidth(70);
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setStyle(
                "-fx-font-size: 34px;" +
                        "-fx-text-fill: #111111;"
        );

        // Card heading and value.
        VBox information = new VBox(5);

        Label headingLabel = new Label(heading);
        headingLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;"
        );

        Label valueLabel = new Label(value);

        // Allow longer text to wrap instead of getting cut off.
        valueLabel.setWrapText(true);
        valueLabel.setMaxWidth(250);

        if (cardType.equals("add")) {
            valueLabel.setStyle(
                    "-fx-font-size: 16px;" +
                            "-fx-font-weight: bold;"
            );
        } else {
            valueLabel.setStyle(
                    "-fx-font-size: 23px;" +
                            "-fx-font-weight: bold;"
            );
        }

        // Save references so the controller can update the values.
        if (cardType.equals("total")) {
            totalSavedValue = valueLabel;
        } else if (cardType.equals("discounts")) {
            activeDiscountsValue = valueLabel;
        } else if (cardType.equals("expirations")) {
            upcomingExpirationsValue = valueLabel;
        }

        information.getChildren().addAll(
                headingLabel,
                valueLabel
        );

        cardContent.getChildren().addAll(
                iconLabel,
                information
        );

        card.getChildren().add(cardContent);

        // Make the Add Entry card clickable.
        if (cardType.equals("add")) {

            card.setOnMouseClicked(event -> {
                if (onAddEntrySelected != null) {
                    onAddEntrySelected.run();
                } else {
                    showComingSoon("Add Subscription");
                }
            });

            // Show that the card can be clicked.
            card.setStyle(
                    "-fx-background-color: " + backgroundColor + ";" +
                            "-fx-background-radius: 9;" +
                            "-fx-cursor: hand;"
            );
        }

        return card;
    }

    /**
     * Updates the three Dashboard summary values.
     *
     * @param totalSaved the total amount saved
     * @param activeDiscounts the number of active discounts
     * @param upcomingExpirations the number of upcoming expirations
     */
    public void updateSummary(
            double totalSaved,
            int activeDiscounts,
            int upcomingExpirations
    ) {

        totalSavedValue.setText(
                String.format("$%.2f", totalSaved)
        );

        activeDiscountsValue.setText(
                String.valueOf(activeDiscounts)
        );

        upcomingExpirationsValue.setText(
                String.valueOf(upcomingExpirations)
        );
    }

    /**
     * Displays subscriptions that are expiring soon.
     *
     * @param subscriptions the list of subscriptions to display
     */
    public void showExpiringSoon(
            ArrayList<Subscription> subscriptions
    ) {

        subscriptionList.getChildren().clear();

        // Display a message if there are no upcoming expirations.
        if (subscriptions.isEmpty()) {

            Label emptyMessage = new Label(
                    "No upcoming expirations."
            );

            emptyMessage.setStyle(
                    "-fx-text-fill: #888888;" +
                            "-fx-font-size: 14px;"
            );

            subscriptionList.getChildren().add(emptyMessage);
            return;
        }

        // Create a row for each subscription.
        for (Subscription subscription : subscriptions) {

            HBox row = new HBox(15);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(13, 25, 13, 25));
            row.setMinHeight(65);

            row.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-background-radius: 9;" +
                            "-fx-border-color: #E5E5E5;" +
                            "-fx-border-radius: 9;"
            );

            // Subscription name and type.
            VBox information = new VBox(4);

            Label name = new Label(subscription.getName());
            name.setStyle(
                    "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;"
            );

            Label details = new Label(subscription.getDetails());
            details.setStyle(
                    "-fx-font-size: 13px;" +
                            "-fx-text-fill: #888888;"
            );

            information.getChildren().addAll(name, details);

            // Monthly savings.
            Label savings = new Label(
                    String.format(
                            "$%.2f/month",
                            subscription.getMonthlySavings()
                    )
            );

            savings.setStyle(
                    "-fx-text-fill: #28763C;" +
                            "-fx-font-size: 14px;"
            );

            // Calculate the remaining days until expiration.
            LocalDate expirationDate =
                    subscription.getExpirationDate();

            long daysLeft = ChronoUnit.DAYS.between(
                    LocalDate.now(),
                    expirationDate
            );

            String expirationMessage;

            if (daysLeft == 0) {
                expirationMessage = "Expires today";
            } else if (daysLeft < 0) {
                expirationMessage = "Expired";
            } else {
                expirationMessage = "Expires in " + daysLeft + " days";
            }

            Label expiration = new Label(expirationMessage);
            expiration.setStyle(
                    "-fx-text-fill: red;" +
                            "-fx-font-size: 14px;"
            );

            // Distribute information across the row.
            HBox.setHgrow(information, Priority.ALWAYS);
            HBox.setHgrow(savings, Priority.ALWAYS);

            row.getChildren().addAll(
                    information,
                    savings,
                    expiration
            );

            subscriptionList.getChildren().add(row);
        }
    }

    /**
     * Displays a message for a page that has not been connected yet.
     *
     * @param pageName the name of the page being opened
     */
    private void showComingSoon(String pageName) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Coming Soon");
        alert.setHeaderText(pageName);
        alert.setContentText(
                "This page is still being developed. Please check back soon!"
        );

        alert.showAndWait();
    }

    /**
     * Sets the action for opening the Discover Deals page.
     *
     * @param action the navigation action
     */
    public void setOnDealsSelected(Runnable action) {
        this.onDealsSelected = action;
    }

    /**
     * Sets the action for opening the Add Subscription page.
     *
     * @param action the navigation action
     */
    public void setOnAddEntrySelected(Runnable action) {
        this.onAddEntrySelected = action;
    }

    /**
     * Sets the action for opening My Subscriptions.
     *
     * @param action the navigation action
     */
    public void setOnMySubscriptionsSelected(Runnable action) {
        this.onMySubscriptionsSelected = action;
    }

    /**
     * Sets the action for opening Savings History.
     *
     * @param action the navigation action
     */
    public void setOnSavingsHistorySelected(Runnable action) {
        this.onSavingsHistorySelected = action;
    }
}
