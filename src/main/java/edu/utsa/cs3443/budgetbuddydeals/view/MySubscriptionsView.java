package edu.utsa.cs3443.budgetbuddydeals.view;

import edu.utsa.cs3443.budgetbuddydeals.model.TrackedEntry;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/**
 * Displays the user's saved subscriptions with service name, cost,
 * expiration date, status badge, and edit/delete actions.
 */
public class MySubscriptionsView extends BorderPane {
    private final Sidebar sidebar;
    private final VBox rowsContainer = new VBox(10);
    private final Button addSubscriptionButton = new Button("+ Add Subscription");

    // Callbacks connected by the controller or application router.
    private Runnable onAddSubscription;
    private Consumer<TrackedEntry> onEditEntry;
    private Consumer<TrackedEntry> onDeleteEntry;

    public MySubscriptionsView() {
        getStyleClass().add("deals-page");

        // Attach the shared sidebar with "My Subscriptions" highlighted.
        sidebar = new Sidebar("My Subscriptions");
        setLeft(sidebar);
        setCenter(createMainContent());
    }

    public void setOnNavigate(Consumer<String> navigationHandler) {
        sidebar.setOnNavigate(navigationHandler);
    }

    public void setOnAddSubscription(Runnable onAddSubscription) {
        this.onAddSubscription = onAddSubscription;
    }

    public void setOnEditEntry(Consumer<TrackedEntry> onEditEntry) {
        this.onEditEntry = onEditEntry;
    }

    public void setOnDeleteEntry(Consumer<TrackedEntry> onDeleteEntry) {
        this.onDeleteEntry = onDeleteEntry;
    }

    private ScrollPane createMainContent() {
        // Page title and subtitle.
        Label heading = new Label("My Subscriptions");
        heading.getStyleClass().add("page-heading");

        Label subtitle = new Label("Track your subscriptions and student pricing");
        subtitle.getStyleClass().add("subtitle");

        VBox headingBox = new VBox(5, heading, subtitle);

        // User avatar and greeting in the top-right corner.
        Label initial = new Label("C");
        initial.getStyleClass().add("avatar-letter");
        StackPane avatar = new StackPane(initial);
        avatar.getStyleClass().add("avatar");

        Label greeting = new Label("Hi, Cavan");
        greeting.getStyleClass().add("greeting");

        HBox greetingBox = new HBox(10, avatar, greeting);
        greetingBox.setAlignment(Pos.CENTER_RIGHT);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox topRow = new HBox(headingBox, headerSpacer, greetingBox);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // Button to open the Add Subscription form.
        addSubscriptionButton.getStyleClass().add("save-entry-button");
        addSubscriptionButton.setOnAction(event -> {
            if (onAddSubscription != null) {
                onAddSubscription.run();
            }
        });

        HBox actionBar = new HBox(addSubscriptionButton);
        actionBar.setAlignment(Pos.CENTER_RIGHT);

        // Column header row above the subscription rows.
        GridPane tableHeader = createRowGrid();
        tableHeader.setStyle(
                "-fx-background-color: #F2F3F5;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 14 20;"
        );

        String[] headers = {"Service", "Cost", "Expires", "Status", "Actions"};
        for (int i = 0; i < headers.length; i++) {
            Label colLabel = new Label(headers[i]);
            colLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #111111;");
            tableHeader.add(colLabel, i, 0);
        }

        VBox listSection = new VBox(10, tableHeader, rowsContainer);

        VBox page = new VBox(18, topRow, actionBar, listSection);
        page.setPadding(new Insets(25, 32, 28, 32));
        page.getStyleClass().add("main-content");

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("deals-scroll");
        return scroll;
    }

    /** Replaces the displayed rows with the latest list of entries. */
    public void setEntries(List<TrackedEntry> entries) {
        rowsContainer.getChildren().clear();

        if (entries == null || entries.isEmpty()) {
            Label empty = new Label("No subscriptions saved yet. Click '+ Add Subscription' to add one.");
            empty.setStyle("-fx-text-fill: #777777; -fx-font-size: 14px; -fx-padding: 16 4;");
            rowsContainer.getChildren().add(empty);
            return;
        }

        for (TrackedEntry entry : entries) {
            rowsContainer.getChildren().add(createEntryRow(entry));
        }
    }

    /** Builds a single row card for one subscription entry. */
    private HBox createEntryRow(TrackedEntry entry) {
        GridPane grid = createRowGrid();
        grid.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #E5E7EB;" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 14 20;"
        );

        Label serviceLabel = new Label(entry.getBrand());
        serviceLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Label costLabel = new Label(entry.getCostLabel());
        costLabel.setStyle("-fx-font-size: 14px;");

        Label expiresLabel = new Label(entry.getExpirationLabel());
        expiresLabel.setStyle("-fx-font-size: 14px;");

        String statusText = entry.getStatus();
        Label statusBadge = new Label(statusText);
        statusBadge.setPadding(new Insets(6, 14, 6, 14));
        statusBadge.setStyle(getStatusStyle(statusText));

        // Action menu items for editing or deleting this entry.
        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(e -> {
            if (onEditEntry != null) {
                onEditEntry.accept(entry);
            }
        });

        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(e -> {
            if (onDeleteEntry != null) {
                onDeleteEntry.accept(entry);
            }
        });

        MenuButton actionsMenu = new MenuButton("•••", null, editItem, deleteItem);
        actionsMenu.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        grid.add(serviceLabel, 0, 0);
        grid.add(costLabel, 1, 0);
        grid.add(expiresLabel, 2, 0);
        grid.add(statusBadge, 3, 0);
        grid.add(actionsMenu, 4, 0);

        HBox wrapper = new HBox(grid);
        HBox.setHgrow(grid, Priority.ALWAYS);
        return wrapper;
    }

    /** Creates a 5-column grid aligned with the table columns. */
    private GridPane createRowGrid() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER_LEFT);
        grid.setHgap(12);

        double[] widths = {28, 18, 20, 20, 14};
        for (double w : widths) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(w);
            cc.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(cc);
        }
        return grid;
    }

    /** Returns badge colors based on expiration status. */
    private String getStatusStyle(String status) {
        if ("Expiring Soon".equalsIgnoreCase(status)) {
            return "-fx-background-color: #FDEAA8; -fx-text-fill: #8A5A00; -fx-background-radius: 8; -fx-font-weight: bold;";
        }
        if ("Expired".equalsIgnoreCase(status)) {
            return "-fx-background-color: #F8D7DA; -fx-text-fill: #842029; -fx-background-radius: 8; -fx-font-weight: bold;";
        }
        return "-fx-background-color: #CFEFD8; -fx-text-fill: #1E6B34; -fx-background-radius: 8; -fx-font-weight: bold;";
    }
}