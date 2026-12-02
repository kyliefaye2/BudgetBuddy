package edu.utsa.cs3443.budgetbuddydeals;

import edu.utsa.cs3443.budgetbuddydeals.controller.AddSubscriptionController;
import edu.utsa.cs3443.budgetbuddydeals.controller.DealsController;
import edu.utsa.cs3443.budgetbuddydeals.view.AddSubscriptionView;
import edu.utsa.cs3443.budgetbuddydeals.view.DealsView;
import edu.utsa.cs3443.budgetbuddydeals.controller.MySubscriptionsController;
import edu.utsa.cs3443.budgetbuddydeals.model.EntryManager;
import edu.utsa.cs3443.budgetbuddydeals.view.MySubscriptionsView;

import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.util.function.Consumer;

import edu.utsa.cs3443.budgetbuddydeals.controller.DashboardController;
import edu.utsa.cs3443.budgetbuddydeals.view.DashboardView;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {

        // Shared storage manager so Add and My Subscriptions read/write the same CSV.
        EntryManager entryManager = new EntryManager();

        // Initialize the view and controller
        DealsView dealsView = new DealsView();
        AddSubscriptionView addView = new AddSubscriptionView();
        DashboardView dashboardView = new DashboardView();
        MySubscriptionsView mySubscriptionsView = new MySubscriptionsView();
        new DashboardController(dashboardView);

        new DealsController(dealsView, getHostServices());
        AddSubscriptionController addController = new AddSubscriptionController(addView, entryManager);
        MySubscriptionsController mySubscriptionsController =
                new MySubscriptionsController(mySubscriptionsView, entryManager);

        // Create the application scene
        Scene scene = new Scene(mySubscriptionsView, 1100, 780);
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

            } else if ("My Subscriptions".equals(page)) {
                mySubscriptionsController.refresh();
                scene.setRoot(mySubscriptionsView);
                stage.setTitle("BudgetBuddy - My Subscriptions");

            } else if ("Add Subscription".equals(page)) {
                addController.startNewEntry();
                scene.setRoot(addView);
                stage.setTitle("BudgetBuddy - Add Subscription");

            } else if ("Deals".equals(page) && scene.getRoot() != dealsView) {
                scene.setRoot(dealsView);
                stage.setTitle("BudgetBuddy - Discover Deals");
            }
        };
        wireSidebar(dealsView.getLeft(), navigate);
        addView.setOnNavigate(navigate);

        mySubscriptionsView.setOnNavigate(navigate);

        // Wire Add, Edit, and Save flows for My Subscriptions.
        mySubscriptionsController.setOnAddSubscription(() -> navigate.accept("Add Subscription"));
        mySubscriptionsController.setOnEditEntry(entry -> {
            addController.editEntry(entry);
            scene.setRoot(addView);
            stage.setTitle("BudgetBuddy - Edit Subscription");
        });

        addController.setOnSaved(saved -> {
            mySubscriptionsController.refresh();
            navigate.accept("My Subscriptions");
        });

        dashboardView.setOnDealsSelected(() -> navigate.accept("Deals"));
        dashboardView.setOnAddEntrySelected(() -> navigate.accept("Add Subscription"));
        dashboardView.setOnMySubscriptionsSelected(() -> navigate.accept("My Subscriptions"));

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

    public static void main(String[] args) {
        launch(args);
    }
}