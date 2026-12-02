package edu.utsa.cs3443.budgetbuddydeals;

import edu.utsa.cs3443.budgetbuddydeals.controller.AddSubscriptionController;
import edu.utsa.cs3443.budgetbuddydeals.controller.DealsController;
import edu.utsa.cs3443.budgetbuddydeals.model.EntryManager;
import edu.utsa.cs3443.budgetbuddydeals.model.TrackedEntry;
import edu.utsa.cs3443.budgetbuddydeals.view.AddSubscriptionView;
import edu.utsa.cs3443.budgetbuddydeals.view.DealsView;
import edu.utsa.cs3443.budgetbuddydeals.view.Toast;
import edu.utsa.cs3443.budgetbuddydeals.view.TrackedEntriesView;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.util.function.Consumer;

import edu.utsa.cs3443.budgetbuddydeals.controller.DashboardController;
import edu.utsa.cs3443.budgetbuddydeals.view.DashboardView;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {

        // Initialize the view and controller
        DealsView dealsView = new DealsView();
        AddSubscriptionView addView = new AddSubscriptionView();
        DashboardView dashboardView = new DashboardView();
        new DashboardController(dashboardView);

        new DealsController(dealsView, getHostServices());
        EntryManager entries = new EntryManager();
        AddSubscriptionController addController = new AddSubscriptionController(addView, entries);
        TrackedEntriesView subscriptionsView = new TrackedEntriesView(entries, false);
        TrackedEntriesView savingsView = new TrackedEntriesView(entries, true);

        // Create the application scene
        Scene scene = new Scene(dashboardView, 1100, 780);
        // Apply CSS styling
        scene.getStylesheets().add(
                getClass().getResource("/deals.css").toExternalForm()
        );
        scene.getStylesheets().add(
                getClass().getResource("/add-subscription.css").toExternalForm()
        );

        Consumer<String> navigate = page -> {
            if ("Dashboard".equals(page) && scene.getRoot() != dashboardView) {
                scene.setRoot(dashboardView);
                stage.setTitle("BudgetBuddy - Dashboard");

            } else if ("Add Subscription".equals(page) && scene.getRoot() != addView) {
                addController.startNewEntry();
                scene.setRoot(addView);
                stage.setTitle("BudgetBuddy - Add Subscription");

            } else if ("Deals".equals(page) && scene.getRoot() != dealsView) {
                scene.setRoot(dealsView);
                stage.setTitle("BudgetBuddy - Discover Deals");
            } else if ("My Subscriptions".equals(page) || "Savings History".equals(page)) {
                TrackedEntriesView view = "My Subscriptions".equals(page) ? subscriptionsView : savingsView;
                view.refresh();
                scene.setRoot(view);
                stage.setTitle("BudgetBuddy - " + page);
            }
        };
        wireSidebar(dealsView.getLeft(), navigate);
        addView.setOnNavigate(navigate);
        subscriptionsView.setOnNavigate(navigate);
        savingsView.setOnNavigate(navigate);
        dashboardView.setOnMySubscriptionsSelected(() -> navigate.accept("My Subscriptions"));
        dashboardView.setOnSavingsHistorySelected(() -> navigate.accept("Savings History"));

        // After the Add Subscription form is saved: open My Subscriptions,
        // highlight the new row, and show a "added" confirmation.
        addController.setOnSaved(saved -> {
            navigate.accept("My Subscriptions");
            highlightEntry(subscriptionsView, saved);

            String action = addController.wasLastSaveAnEdit() ? " updated" : " added";
            Toast.showSuccess(stage,
                    saved.getEntryType() + action,
                    saved.getBrand() + " · " + saved.getCostLabel()
                            + " · Expires " + saved.getExpirationLabel());
        });

        dashboardView.setOnDealsSelected(
                () -> navigate.accept("Deals")
        );
        dashboardView.setOnAddEntrySelected(
                () -> navigate.accept("Add Subscription")
        );

        // Display the application
        stage.setTitle("BudgetBuddy - Dashboard");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(640);
        stage.show();
    }

    // Connects the Deals page's sidebar buttons to navigation
    // without changing DealsView itself.
    private void wireSidebar(Node sidebar, Consumer<String> navigate) {
        if (!(sidebar instanceof Parent parent)) {
            return;
        }
        for (Node child : parent.getChildrenUnmodifiable()) {
            if (child instanceof Button button) {
                String page = button.getText();
                button.setOnAction(event -> navigate.accept(page));
            }
        }
    }

    // Selects and scrolls to the saved entry in a page's table
    // without changing that page's code.
    private void highlightEntry(Parent page, TrackedEntry saved) {
        if (!(page.lookup(".table-view") instanceof TableView<?> table)) {
            return;
        }
        for (Object item : table.getItems()) {
            if (item instanceof TrackedEntry entry && entry.getId().equals(saved.getId())) {
                int row = table.getItems().indexOf(item);
                table.getSelectionModel().select(row);
                table.scrollTo(row);
                Platform.runLater(table::requestFocus);
                return;
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
