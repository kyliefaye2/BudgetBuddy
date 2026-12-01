
package edu.utsa.cs3443.budgetbuddydeals.controller;

import edu.utsa.cs3443.budgetbuddydeals.model.DashboardModel;
import edu.utsa.cs3443.budgetbuddydeals.view.DashboardView;

/**
 * Connects the Dashboard model and view.
 * Handles Dashboard updates and user actions.
 *
 * Kylie Wilson
 */
public class DashboardController {

    // The model manages Dashboard information.
    private final DashboardModel model;

    // The view displays Dashboard information.
    private final DashboardView view;

    /**
     * Creates the Dashboard controller.
     *
     * @param view the Dashboard screen
     */
    public DashboardController(DashboardView view) {

        this.view = view;

        // Create the model and load saved information.
        model = new DashboardModel();

        // Display the current Dashboard information.
        updateDashboard();
    }

    /**
     * Updates the summary cards and expiration list.
     */
    public void updateDashboard() {

        // Update the three summary card values.
        view.updateSummary(
                model.getTotalSaved(),
                model.getActiveDiscountCount(),
                model.getUpcomingExpirationCount()
        );

        // Update the Expiring Soon section.
        view.showExpiringSoon(
                model.getExpiringSoon()
        );
    }

    /**
     * Returns the Dashboard view.
     */
    public DashboardView getView() {
        return view;
    }
}

