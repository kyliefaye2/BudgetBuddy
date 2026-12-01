package edu.utsa.cs3443.budgetbuddydeals;

import edu.utsa.cs3443.budgetbuddydeals.view.DealsView;
import edu.utsa.cs3443.budgetbuddydeals.controller.DealsController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {

        // Initialize the view and controller
        DealsView view = new DealsView();
        DealsController controller =
                new DealsController(view, getHostServices());

        // Create the application scene
        Scene scene = new Scene(view, 1100, 780);

        // Apply CSS styling
        scene.getStylesheets().add(
                getClass().getResource("/deals.css").toExternalForm()
        );

        // Display the application
        stage.setTitle("BudgetBuddy - Discover Deals");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}