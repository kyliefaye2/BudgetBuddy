package edu.utsa.cs3443.budgetbuddydeals;

import edu.utsa.cs3443.budgetbuddydeals.controller.AddSubscriptionController;
import edu.utsa.cs3443.budgetbuddydeals.controller.DealsController;
import edu.utsa.cs3443.budgetbuddydeals.view.AddSubscriptionView;
import edu.utsa.cs3443.budgetbuddydeals.view.DealsView;

import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.util.function.Consumer;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {

        // Initialize the view and controller
        DealsView dealsView = new DealsView();
        AddSubscriptionView addView = new AddSubscriptionView();
        new DealsController(dealsView, getHostServices());
        AddSubscriptionController addController = new AddSubscriptionController(addView);

        // Create the application scene
        Scene scene = new Scene(dealsView, 1100, 780);

        // Apply CSS styling
        scene.getStylesheets().add(
                getClass().getResource("/deals.css").toExternalForm()
        );
        scene.getStylesheets().add(
                getClass().getResource("/add-subscription.css").toExternalForm()
        );

        Consumer<String> navigate = page -> {
            if ("Add Subscription".equals(page) && scene.getRoot() != addView) {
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

        // Display the application
        stage.setTitle("BudgetBuddy - Discover Deals");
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