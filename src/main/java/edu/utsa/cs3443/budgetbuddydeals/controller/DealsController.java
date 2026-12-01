package edu.utsa.cs3443.budgetbuddydeals.controller;

import edu.utsa.cs3443.budgetbuddydeals.model.Deal;
import edu.utsa.cs3443.budgetbuddydeals.model.DealManager;
import edu.utsa.cs3443.budgetbuddydeals.view.DealCard;
import edu.utsa.cs3443.budgetbuddydeals.view.DealsView;

import javafx.application.HostServices;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;

import java.io.IOException;
import java.util.ArrayList;

public class DealsController {
    private DealManager manager;
    private DealsView view;
    private HostServices hostServices;

    public DealsController(DealsView view, HostServices hostServices) {
        this.view = view;
        this.hostServices = hostServices;
        this.manager = new DealManager();

        initialize();
    }

    // Load deal data and initialize event listeners
    private void initialize() {
        try {
            manager.loadDeals();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Unable to load deals");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            return;
        }

        displayDeals(manager.getDeals());

        // Update results whenever the user types
        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> filterDeals()
        );

        // Update results whenever a category is selected
        view.getCategoryGroup().selectedToggleProperty().addListener(
                (observable, oldValue, newValue) -> filterDeals()
        );
    }

    // Filter deals using the search field and selected category
    private void filterDeals() {
        String keyword = view.getSearchField().getText();
        String category = "All";

        Toggle selected = view.getCategoryGroup().getSelectedToggle();

        if (selected != null) {
            category = selected.getUserData().toString();
        }

        ArrayList<Deal> results = manager.filterDeals(keyword, category);

        displayDeals(results);
    }

    // Display matching deal cards
    private void displayDeals(ArrayList<Deal> deals) {
        view.getDealsContainer().getChildren().clear();

        if (deals.isEmpty()) {
            Label message = new Label("No matching deals found.");
            message.getStyleClass().add("empty-message");
            view.getDealsContainer().getChildren().add(message);
            return;
        }

        for (Deal deal : deals) {
            DealCard card = new DealCard(deal);

            // Open the deal website in the user's browser
            card.getViewDealButton().setOnAction(event ->
                    hostServices.showDocument(deal.getUrl())
            );

            view.getDealsContainer().getChildren().add(card);
        }
    }
}
