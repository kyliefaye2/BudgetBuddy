
package edu.utsa.cs3443.budgetbuddydeals;

import edu.utsa.cs3443.budgetbuddydeals.controller.DashboardController;
import edu.utsa.cs3443.budgetbuddydeals.controller.DealsController;
import edu.utsa.cs3443.budgetbuddydeals.view.DashboardView;
import edu.utsa.cs3443.budgetbuddydeals.view.DealsView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Temporary application used to test the Dashboard
 * and Discover Deals pages and their navigation.
 *
 * Kylie Wilson
 */
public class DashboardTestApplication extends Application {

    private Scene scene;

    /**
     * Starts the BudgetBuddy test application.
     *
     * @param stage the main application window
     */
    @Override
    public void start(Stage stage) {

        // Open the Dashboard first.
        showDashboard(stage);

        stage.setTitle("BudgetBuddy");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    /**
     * Displays the Dashboard page.
     *
     * @param stage the main application window
     */
    private void showDashboard(Stage stage) {

        DashboardView dashboard = new DashboardView();

        // Connect the Dashboard to its controller.
        DashboardController controller =
                new DashboardController(dashboard);

        // Set the action for opening the Deals page.
        dashboard.setOnDealsSelected(
                () -> showDeals(stage)
        );

        // Create the scene the first time the Dashboard opens.
        if (scene == null) {

            scene = new Scene(dashboard, 1100, 780);

            // Apply the project's stylesheet.
            scene.getStylesheets().add(
                    getClass().getResource("/deals.css").toExternalForm()
            );

        } else {

            // Switch the existing scene back to the Dashboard.
            scene.setRoot(dashboard);
        }

        stage.setScene(scene);
    }

    /**
     * Displays the Discover Deals page.
     *
     * @param stage the main application window
     */
    private void showDeals(Stage stage) {

        DealsView deals = new DealsView();

        // Connect the Deals page to its controller.
        DealsController controller =
                new DealsController(deals, getHostServices());

        // Set the action for returning to the Dashboard.
        deals.setOnDashboardSelected(
                () -> showDashboard(stage)
        );

        // Switch the existing scene to Discover Deals.
        scene.setRoot(deals);
    }

    /**
     * Launches the test application.
     *
     * @param args application launch arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
